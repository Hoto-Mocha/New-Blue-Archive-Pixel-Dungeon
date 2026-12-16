/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Blue Archive Pixel Dungeon
 * Copyright (C) 2023-2026 Hoto-Mocha
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.levels.HotSpringBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MeguSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * 15층 보스: 게헨나 온천개발부 부원 메구.
 *
 * 전투 구역 HOME_COL번째 세로줄에 있으려고 하고, 벗어나 있으면 제자리로 돌아가는 것이 먼저다.
 * MINE_REACH칸 안에 바위가 있으면 HOME_COL번째 줄 안에서 바위 옆으로 가서 캐낸다.
 * 캐낸 자리에서 간헐천이 터져 주위 3x3을 물로 뒤덮고, 체력 구간에 따라 방어막을 얻는다.
 * 바위가 없으면 FLAME_PERIOD턴마다 영웅 쪽으로 화염방사 (거리 FLAME_RANGE, flameAngle()도 부채꼴, 1턴 예고).
 * 맞으면 피해와 3턴의 불을 입지만, 물 위에 있으면 피해를 입지 않는다.
 * 영웅이 바로 옆에 있으면 때린다.
 */
public class Megu extends Mob {

	{
		//임시 스프라이트
		spriteClass = MeguSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 400 : 300;
		EXP = 15;
		defenseSkill = 12;

		properties.add(Property.BOSS);

		state = HUNTING;

		immunities.add(Paralysis.class);
		immunities.add(Sleep.class);
		immunities.add(Burning.class);
		immunities.add(Fire.class);
		resistances.add(Terror.class);
		resistances.add(Charm.class);
		resistances.add(Vertigo.class);
	}

	//머무르는 세로줄 (전투 구역 왼쪽부터), 화염방사 거리/부채꼴 각도/주기, 캘 수 있는 바위까지의 거리
	public static final int HOME_COL = 10;
	public static final int FLAME_RANGE = 8;
	//보스 강화 도전에서는 25도
	public static int flameAngle(){ return HotSpringBossLevel.strong() ? 25 : 15; }
	private static final int FLAME_PERIOD = 4;
	private static final int MINE_REACH = 2;

	private int flameCd = 6;
	private int[] pendingFlame = new int[0];
	//예고한 화염방사의 조준 지점 (연출용)
	private int pendingTarget = -1;
	//지형 이동 직전에 화염방사를 이미 쏘았다: 다음 행동은 그 턴을 쓴 것으로 친다
	private boolean firedEarly = false;
	private boolean introDone = false;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, HotSpringBossLevel.strong() ? 20 : 16 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 6);
	}

	private HotSpringBossLevel level(){
		return Dungeon.level instanceof HotSpringBossLevel ? (HotSpringBossLevel) Dungeon.level : null;
	}

	@Override
	protected boolean act() {
		if (!BossHealthBar.isAssigned()){
			BossHealthBar.assignBoss(this);
		}

		HotSpringBossLevel level = level();
		Char hero = Dungeon.hero;
		if (level == null || hero == null) return super.act();

		if (!introDone) {
			introDone = true;
			for (Char ch : Actor.chars()){
				if (ch instanceof DriedRose.GhostHero){
					((DriedRose.GhostHero) ch).sayBoss();
				}
			}
		}

		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView(this, fieldOfView);
		//영웅을 보고 있으면 기습당하지 않는다
		enemySeen = hero.isAlive() && hero.invisible <= 0 && fieldOfView[hero.pos];
		if (enemySeen) enemy = hero;

		if (flameCd > 0) flameCd--;

		//지형 이동 직전에 이미 화염방사를 쏘았다
		if (firedEarly){
			firedEarly = false;
			spend(TICK);
			return true;
		}

		//예고해 둔 화염방사
		if (pendingFlame.length > 0){
			fireFlame(level);
			spend(TICK);
			return true;
		}

		int w = Dungeon.level.width();
		int homeX = HotSpringBossLevel.colX(HOME_COL);

		//HOME_COL번째 줄을 벗어나 있으면 채굴보다 제자리로 돌아가는 것이 먼저다
		if (pos % w != homeX && stepToward(homeSpots(hero.pos / w))) return true;

		//MINE_REACH칸 안의 바위를 캔다. HOME_COL번째 줄 안에서 바위 옆으로 갈 수 있을 때만 다가간다
		int rock = nearbyRock(level);
		if (rock != -1){
			if (Dungeon.level.adjacent(pos, rock)){
				swingAt(rock);
				level.meguMined(rock);
				gainMiningShield();
				if (Random.Int(3) == 0) HotSpringBossLevel.yellAs("megu", "mined_" + Random.IntRange(1, 2));
				spend(TICK);
				return true;
			}
			ArrayList<Integer> spots = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8){
				int c = rock + n;
				if (c % w == homeX) spots.add(c);
			}
			if (!spots.isEmpty() && stepToward(spots)) return true;
		}

		boolean seesHero = hero.isAlive() && hero.invisible <= 0 && fieldOfView[hero.pos];

		//바위가 없으면 FLAME_PERIOD턴마다 화염방사 (1턴 전에 예고)
		if (seesHero && flameCd <= 0 && flameCone(hero.pos).cells.contains(hero.pos)){
			telegraphFlame(hero.pos);
			spend(TICK);
			return true;
		}

		if (seesHero && Dungeon.level.adjacent(pos, hero.pos)){
			enemy = hero;
			return doAttack(hero);
		}

		//HOME_COL번째 줄 안에서 영웅과 같은 높이로 맞춘다
		int wantY = seesHero ? hero.pos / w : pos / w;
		if (wantY != pos / w){
			ArrayList<Integer> spots = homeSpots(wantY);
			if (!spots.contains(pos) && stepToward(spots)) return true;
		}

		spend(TICK);
		return true;
	}

	//HOME_COL번째 줄에서 wantY 높이에 가장 가까운 빈 칸들
	private ArrayList<Integer> homeSpots(int wantY){
		int w = Dungeon.level.width();
		int homeX = HotSpringBossLevel.colX(HOME_COL);
		ArrayList<Integer> spots = new ArrayList<>();
		int bestD = Integer.MAX_VALUE;
		for (int y = HotSpringBossLevel.ARENA_TOP; y <= HotSpringBossLevel.ARENA_BOTTOM; y++){
			int c = homeX + y*w;
			if (!Dungeon.level.passable[c] || (Actor.findChar(c) != null && c != pos)) continue;
			int d = Math.abs(y - wantY);
			if (d < bestD){
				bestD = d;
				spots.clear();
			}
			if (d == bestD) spots.add(c);
		}
		return spots;
	}

	//바위를 캐면 방어막(Barrier, 시간이 지나면 줄어든다)을 얻는다. 양은 체력 구간에 따라 다르다
	//(100~68%: 5, 67~34%: 10, 33% 이하: 15. 보스 강화 도전에서는 두 배). 중첩되지 않고, 남은 방어막이 그보다 적을 때만 그 양으로 채운다
	private int miningShieldAmount(){
		int pct = HP * 100 / HT;
		int base = HotSpringBossLevel.strong() ? 10 : 5;
		if (pct >= 68) return base;
		if (pct >= 34) return base * 2;
		return base * 3;
	}

	private void gainMiningShield(){
		int amount = miningShieldAmount();
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier b =
				Buff.affect(this, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier.class);
		if (b.shielding() >= amount) return;
		int gained = amount - b.shielding();
		b.setShield(amount);
		if (sprite != null){
			sprite.emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.factory(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.STEAM), 8);
			sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(gained), com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText.SHIELDING);
		}
	}

	//가장 가까운 MINE_REACH칸 안의 바위 지형
	private int nearbyRock(HotSpringBossLevel level){
		int best = -1, bestD = Integer.MAX_VALUE;
		for (int c = 0; c < level.length(); c++){
			if (level.map[c] != Terrain.MINE_BOULDER || !level.inArena(c)) continue;
			int d = level.distance(pos, c);
			if (d <= MINE_REACH && d < bestD){
				bestD = d;
				best = c;
			}
		}
		return best;
	}

	//targets 중 가장 가까운 곳 쪽으로 한 걸음. 움직였으면 true
	private boolean stepToward(ArrayList<Integer> targets){
		int cur = Integer.MAX_VALUE;
		for (int t : targets) cur = Math.min(cur, Dungeon.level.distance(pos, t));
		int best = -1, bestD = cur;
		for (int n : PathFinder.NEIGHBOURS8){
			int c = pos + n;
			if (c < 0 || c >= Dungeon.level.length() || !Dungeon.level.passable[c] || Actor.findChar(c) != null) continue;
			if (Dungeon.level.map[c] == Terrain.WATER && best != -1) continue;
			int d = Integer.MAX_VALUE;
			for (int t : targets) d = Math.min(d, Dungeon.level.distance(c, t));
			//같은 거리라면 HOME_COL번째 줄 안의 칸을 고른다
			boolean home = c % Dungeon.level.width() == HotSpringBossLevel.colX(HOME_COL);
			if (d < bestD || (d == bestD && best != -1 && home
					&& best % Dungeon.level.width() != HotSpringBossLevel.colX(HOME_COL))){
				bestD = d;
				best = c;
			}
		}
		if (best == -1) return false;
		int from = pos;
		move(best, false);
		if (sprite != null) moveSprite(from, best);
		spend(1 / speed());
		return true;
	}

	private ConeAOE flameCone(int target){
		return new ConeAOE(new Ballistica(pos, target, Ballistica.WONT_STOP), FLAME_RANGE, flameAngle(),
				Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
	}

	private void telegraphFlame(int target){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c : flameCone(target).cells){
			if (c != pos && !Dungeon.level.solid[c]) cells.add(c);
		}
		pendingFlame = new int[cells.size()];
		for (int i = 0; i < cells.size(); i++){
			pendingFlame[i] = cells.get(i);
			GameScene.targetedCell(cells.get(i), HotSpringBossLevel.FLAME_COLOR, 1);
		}
		pendingTarget = target;
		flameCd = FLAME_PERIOD;
		if (sprite != null){
			sprite.turnTo(pos, target);
			sprite.emitter().burst(FlameParticle.FACTORY, 4);
		}
		if (Random.Int(3) == 0) HotSpringBossLevel.yellAs("megu", "flame_" + Random.IntRange(1, 3));
	}

	//지형이 왼쪽으로 밀리기 직전에 부른다. 예고 뒤 영웅이 한 번이라도 움직였다면(이전 턴에 예고했다면)
	//밀리기 전에 화염방사를 먼저 쏴서, 영웅이 예고를 보고 선 자리를 기준으로 피해를 준다
	//(순서: 영웅 이동 -> 메구 화염방사 -> 왼쪽으로 밀림)
	public void fireBeforeScroll(HotSpringBossLevel level){
		if (!isAlive() || pendingFlame.length == 0) return;
		//방금(같은 턴에) 예고했다면 영웅이 아직 피할 기회가 없었으므로 미리 쏘지 않는다
		if (cooldown() >= TICK) return;
		fireFlame(level);
		firedEarly = true;
	}

	private void fireFlame(HotSpringBossLevel level){
		if (sprite != null && pendingFlame.length > 0){
			swingAt(pendingTarget != -1 ? pendingTarget : pendingFlame[pendingFlame.length / 2]);
			sprite.emitter().burst(FlameParticle.FACTORY, 10);
			//화염 폭발 마법봉처럼 부채꼴 끝을 향해 불줄기를 뿜는다
			if (pendingTarget != -1 && sprite.parent != null){
				for (Ballistica ray : flameCone(pendingTarget).outerRays){
					if (ray.dist <= 0) continue;
					((com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile) sprite.parent.recycle(
							com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile.class)).reset(
							com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile.FIRE_CONE,
							sprite, ray.path.get(ray.dist), null);
				}
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.BURNING, 0.8f, 1.2f);
		synchronized (TargetedCell.cells){
			for (int c : pendingFlame){
				TargetedCell tc = TargetedCell.cells.get(c);
				if (tc != null) tc.time = 0;
			}
		}
		for (int c : pendingFlame){
			if (Dungeon.level.solid[c]) continue;
			if (Dungeon.level.heroFOV[c]) CellEmitter.get(c).burst(FlameParticle.FACTORY, 5);
			//보스 강화 도전에서는 물이 아닌 곳에 불이 1턴 남는다
			if (HotSpringBossLevel.strong() && Dungeon.level.map[c] != Terrain.WATER){
				com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.add(
						com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob.seed(c, 1, Fire.class));
			}
			Char ch = Actor.findChar(c);
			if (ch == null || !ch.isAlive() || HotSpringBossLevel.isBoss(ch)) continue;
			//물 위에 있으면 불길에 피해를 입지 않는다
			if (Dungeon.level.map[c] == Terrain.WATER && !ch.flying){
				if (Dungeon.level.heroFOV[c]) CellEmitter.get(c).burst(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.factory(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.STEAM), 4);
				continue;
			}
			int dmg = Math.round(Random.NormalIntRange(8, 14) * HotSpringBossLevel.damageMulti()) - ch.drRoll();
			if (dmg > 0) ch.damage(dmg, new HotSpringBossLevel.Flame());
			if (ch.isAlive()) Buff.affect(ch, Burning.class).reignite(ch, 3f);
			if (ch == Dungeon.hero) Dungeon.hero.interrupt();
		}
		pendingFlame = new int[0];
		pendingTarget = -1;
	}

	@Override
	protected boolean getCloser(int target) {
		return false;
	}

	//보스는 기습당하지 않는다
	@Override
	public boolean surprisedBy(Char enemy, boolean attacking) {
		return false;
	}

	@Override
	public void damage(int dmg, Object src) {
		int preHP = HP;
		super.damage(dmg, src);
		int dmgTaken = preHP - HP;
		if (dmgTaken > 0) {
			LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
			if (lock != null && !isImmune(src.getClass())){
				if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES))   lock.addTime(dmgTaken/2f);
				else                                                    lock.addTime(dmgTaken);
			}
		}
	}

	@Override
	public void die( Object cause ) {
		pendingFlame = new int[0];
		pendingTarget = -1;
		super.die( cause );
		HotSpringBossLevel.yellAs("megu", "defeated_megu");
		HotSpringBossLevel level = level();
		if (level != null) level.meguDown();
	}

	//공격 동작만 보여 준다 (기본 공격 처리를 부르지 않는다)
	private void swingAt(int cell){
		final CharSprite s = sprite;
		if (s == null) return;
		s.attack(cell, new Callback() {
			@Override
			public void call() {
				s.idle();
			}
		});
	}

	private static final String FLAME_CD = "flame_cd";
	private static final String PENDING = "pending_flame";
	private static final String INTRO = "intro";
	private static final String PENDING_TARGET = "pending_target";
	private static final String FIRED_EARLY = "fired_early";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(FLAME_CD, flameCd);
		bundle.put(PENDING, pendingFlame);
		bundle.put(PENDING_TARGET, pendingTarget);
		bundle.put(FIRED_EARLY, firedEarly);
		bundle.put(INTRO, introDone);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		flameCd = bundle.getInt(FLAME_CD);
		if (bundle.contains(PENDING)) pendingFlame = bundle.getIntArray(PENDING);
		pendingTarget = bundle.contains(PENDING_TARGET) ? bundle.getInt(PENDING_TARGET) : -1;
		firedEarly = bundle.getBoolean(FIRED_EARLY);
		introDone = bundle.getBoolean(INTRO);
		BossHealthBar.assignBoss(this);
	}
}
