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
 * 전투 구역 10번째 세로줄에 있으려고 한다.
 * 2칸 안에 바위가 있으면 바위 옆으로 가서 캐낸다. 캐낸 자리에서 간헐천이 터져 주위를 물로 뒤덮는다.
 * 바위가 없으면 영웅 쪽으로 화염방사 (거리 5, 30도 부채꼴, 1턴 예고). 맞으면 피해와 3턴의 불.
 * 영웅을 때리지 않는다. 영웅이 붙어 오면 피해서 바위 쪽으로 움직인다. 물 위의 캐릭터는 불길에 피해를 입지 않는다.
 */
public class Megu extends Mob {

	{
		//임시 스프라이트
		spriteClass = MeguSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 260 : 200;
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

	public static final int HOME_COL = 10;
	public static final int FLAME_RANGE = 5;
	public static final int FLAME_ANGLE = 30;
	private static final int FLAME_PERIOD = 3;
	private static final int MINE_REACH = 2;

	private int flameCd = 2;
	private int[] pendingFlame = new int[0];
	private boolean introDone = false;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 10, 16 );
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

		//예고해 둔 화염방사
		if (pendingFlame.length > 0){
			fireFlame(level);
			spend(TICK);
			return true;
		}

		int w = Dungeon.level.width();
		int homeX = HotSpringBossLevel.colX(HOME_COL);

		//10번째 줄을 벗어나 있으면 채굴보다 제자리로 돌아가는 것이 먼저다
		if (pos % w != homeX && stepToward(homeSpots(hero.pos / w))) return true;

		//2칸 안의 바위를 캔다. 10번째 줄 안에서 바위 옆으로 갈 수 있을 때만 다가간다
		int rock = nearbyRock(level);
		if (rock != -1){
			if (Dungeon.level.adjacent(pos, rock)){
				swingAt(rock);
				level.meguMined(rock);
				if (Random.Int(3) == 0) HotSpringBossLevel.yellAs("megu", "mined_" + Random.IntRange(1, 2));
				spend(TICK);
				return true;
			}
			if (heroAdjacent(hero) && evade(level, hero)) return true;
			ArrayList<Integer> spots = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8){
				int c = rock + n;
				if (c % w == homeX) spots.add(c);
			}
			if (!spots.isEmpty() && stepToward(spots)) return true;
		}

		//영웅이 붙어 오면 때리지 않고, 영웅을 피해 바위 쪽으로 움직인다
		if (heroAdjacent(hero) && evade(level, hero)) return true;

		boolean seesHero = hero.isAlive() && hero.invisible <= 0 && fieldOfView[hero.pos];

		//바위가 없으면 화염방사
		if (seesHero && flameCd <= 0 && flameCone(hero.pos).cells.contains(hero.pos)){
			telegraphFlame(hero.pos);
			spend(TICK);
			return true;
		}

		//10번째 줄 안에서 영웅과 같은 높이로 맞춘다
		int wantY = seesHero ? hero.pos / w : pos / w;
		if (wantY != pos / w && Dungeon.level.distance(pos, hero.pos) > 2){
			ArrayList<Integer> spots = homeSpots(wantY);
			if (!spots.contains(pos) && stepToward(spots)) return true;
		}

		spend(TICK);
		return true;
	}

	private boolean heroAdjacent(Char hero){
		return hero.isAlive() && Dungeon.level.adjacent(pos, hero.pos);
	}

	//영웅과 붙지 않는 옆 칸으로 피한다. 10번째 줄 안의 칸, 바위에 가까운 칸, 영웅에게서 먼 칸 순으로 고른다
	private boolean evade(HotSpringBossLevel level, Char hero){
		int w = level.width();
		int homeX = HotSpringBossLevel.colX(HOME_COL);
		ArrayList<Integer> rocks = new ArrayList<>();
		for (int c = 0; c < level.length(); c++){
			if (level.map[c] == Terrain.MINE_BOULDER && level.inArena(c)) rocks.add(c);
		}
		int best = -1;
		float bestScore = 0;
		for (int n : PathFinder.NEIGHBOURS8){
			int c = pos + n;
			if (!level.inArena(c) || !level.passable[c] || Actor.findChar(c) != null) continue;
			if (level.adjacent(c, hero.pos)) continue;
			float score = 0;
			if (c % w == homeX) score += 100;
			int rd = 99;
			for (int r : rocks) rd = Math.min(rd, level.distance(c, r));
			score -= rd * 5;
			score += level.distance(c, hero.pos);
			score += Random.Float();
			if (best == -1 || score > bestScore){
				best = c;
				bestScore = score;
			}
		}
		if (best == -1) return false;
		int from = pos;
		move(best, false);
		if (sprite != null) moveSprite(from, best);
		spend(1 / speed());
		return true;
	}

	//10번째 줄에서 wantY 높이에 가장 가까운 빈 칸들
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

	//가장 가까운 2칸 안의 바위 지형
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
			//같은 거리라면 10번째 줄 안의 칸을 고른다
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
		return new ConeAOE(new Ballistica(pos, target, Ballistica.WONT_STOP), FLAME_RANGE, FLAME_ANGLE,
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
		flameCd = FLAME_PERIOD;
		if (sprite != null){
			sprite.turnTo(pos, target);
			sprite.emitter().burst(FlameParticle.FACTORY, 4);
		}
		if (Random.Int(3) == 0) HotSpringBossLevel.yellAs("megu", "flame_" + Random.IntRange(1, 3));
	}

	private void fireFlame(HotSpringBossLevel level){
		if (sprite != null && pendingFlame.length > 0){
			swingAt(pendingFlame[pendingFlame.length / 2]);
			sprite.emitter().burst(FlameParticle.FACTORY, 10);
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

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(FLAME_CD, flameCd);
		bundle.put(PENDING, pendingFlame);
		bundle.put(INTRO, introDone);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		flameCd = bundle.getInt(FLAME_CD);
		if (bundle.contains(PENDING)) pendingFlame = bundle.getIntArray(PENDING);
		introDone = bundle.getBoolean(INTRO);
		BossHealthBar.assignBoss(this);
	}
}
