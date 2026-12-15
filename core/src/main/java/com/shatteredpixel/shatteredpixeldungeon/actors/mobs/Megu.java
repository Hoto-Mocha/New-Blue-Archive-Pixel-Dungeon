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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.levels.HotSpringBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ConeAOE;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MeguSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * 15층 1차 보스: 게헨나 온천개발부 부원 메구.
 *
 * 거리 1: 근접 공격.
 * 거리 2~6: 3턴마다 영웅 쪽으로 1턴 예고 뒤 화염방사 (반경 6, 90도 부채꼴). 쿨타임 중에는 움직이지 않는다.
 *           3번 쏘면 3턴 동안 재장전.
 * 거리 7 이상: 6턴마다 영웅 위치 반경 2칸 원형에 1턴 예고 뒤 화염. 쿨타임 중에는 다가온다.
 * 최대 체력의 20%를 잃을 때마다 무적이 되어 무작위 간헐천 바위를 캐러 간다 (가는 길의 벽은 1턴에 하나씩 판다).
 * 바위 옆에 닿으면 다음 턴에 채굴해 간헐천을 터뜨리고, 무적이 풀리며 최대 체력의 10%(강화 15%)를 회복한다.
 * 물 위에 올라서면 물을 증발시키고 '잃은 체력 2%당 1'의 방어막을 그만큼까지 얻는다.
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
	}

	public static final int FLAME_RANGE = 6;
	private static final int FLAME_PERIOD = 3;
	private static final int FLAMES_PER_OVERHEAT = 3;
	private static final int OVERHEAT_TURNS = 3;
	private static final int RING_PERIOD = 6;

	private int flameCd = 1;
	private int flameCasts = 0;
	//과열: 움직이지도 공격하지도 못하고 받는 피해가 50% 늘어난다
	private int overheat = 0;
	private int ringCd = 2;
	//이 체력 이하로 떨어지면 무적이 되어 바위를 캐러 간다. 채굴이 끝나면 그때 체력에서 20% 아래로 다시 잡는다
	private int nextThreshold = -1;

	private int nextThreshold(){
		if (nextThreshold == -1) nextThreshold = HT * 4 / 5;
		return nextThreshold;
	}

	private boolean canStillMine(){
		return nextThreshold() > 0 && level() != null && level().nearestRock(pos) != null;
	}
	private int miningTarget = -1;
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

	public boolean isMining(){
		return miningTarget != -1;
	}

	@Override
	protected boolean canAttack(Char enemy) {
		return !isMining() && super.canAttack(enemy);
	}

	@Override
	protected boolean act() {
		if (!BossHealthBar.isAssigned()){
			BossHealthBar.assignBoss(this);
		}

		if (paralysed > 0){
			return super.act();
		}

		if (!introDone) {
			introDone = true;
			BossHealthBar.assignBoss(this);
			HotSpringBossLevel.yellAs("megu", "intro_megu");
			for (Char ch : Actor.chars()){
				if (ch instanceof DriedRose.GhostHero){
					((DriedRose.GhostHero) ch).sayBoss();
				}
			}
		}

		HotSpringBossLevel level = level();
		Char hero = Dungeon.hero;
		if (level == null || hero == null) return super.act();

		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView(this, fieldOfView);

		//제자리에 서 있어도 발밑에 물이 생겼다면 증기 방어막을 얻는다
		level.meguOnWater(this);

		if (isMining()){
			return miningTurn(level);
		}

		if (flameCd > 0) flameCd--;
		if (ringCd > 0) ringCd--;

		if (overheat > 0){
			overheat--;
			if (sprite != null){
				sprite.emitter().burst(Speck.factory(Speck.STEAM), 4);
				if (overheat == 0) sprite.resetColor();
			}
			spend(TICK);
			return true;
		}

		if (hero.invisible > 0 || !hero.isAlive()){
			return super.act();
		}

		int d = Dungeon.level.distance(pos, hero.pos);

		//근접: 화염 거리를 지키려고 1~2칸 뒤로 물러난다
		//물러날 곳이 없을 때만 때린다. 5번 때렸으면 밀쳐내고 화염을 뿜는다
		if (d <= 1){
			int back = retreatCell(hero.pos);
			if (back != -1){
				int from = pos;
				move(back, false);
				if (sprite != null) moveSprite(from, back);
				spend(TICK);
				return true;
			}
			if (meleeCount >= MELEE_BEFORE_PUSH && !isMining()){
				meleeCount = 0;
				pushAndFlame(level, hero);
				spend(TICK);
				return true;
			}
			return super.act();
		}

		//영웅을 놓쳤다: 영웅이 있는 곳으로 벽을 파며 쫓아간다
		if (!fieldOfView[hero.pos]){
			return chaseTurn(level, hero.pos);
		}

		//중거리: 화염방사. 쿨타임 중에는 제자리를 지킨다
		//단, 벽 모서리 등에 가려 불길이 영웅에게 닿지 않는 자리라면 닿는 곳까지 다가간다
		if (d <= FLAME_RANGE && !flameReaches(hero.pos)){
			return chaseTurn(level, hero.pos);
		}
		if (d <= FLAME_RANGE){
			if (flameCd <= 0){
				flamethrower(level, hero.pos);
				flameCd = FLAME_PERIOD;
				flameCasts++;
				if (flameCasts >= FLAMES_PER_OVERHEAT){
					overheat();
				}
			} else if (sprite != null){
				sprite.turnTo(pos, hero.pos);
			}
			spend(TICK);
			return true;
		}

		//원거리: 원형 화염. 쿨타임 중이거나 영웅이 보이지 않으면 다가온다
		if (ringCd <= 0){
			ringFlame(level, hero.pos);
			ringCd = RING_PERIOD;
			spend(TICK);
			return true;
		}
		return chaseTurn(level, hero.pos);
	}

	//영웅에게서 2칸 이상 떨어진, 1~2걸음 안에 갈 수 있는 빈 칸. 없으면 -1
	//영웅과 멀수록(최대 3칸), 그 자리에서 화염이 영웅에게 닿을수록 좋다
	private int retreatCell(int target){
		Level lv = Dungeon.level;
		ArrayList<Integer> cands = new ArrayList<>();
		for (int n1 : PathFinder.NEIGHBOURS8){
			int c1 = pos + n1;
			if (!freeCell(lv, c1)) continue;
			if (!cands.contains(c1)) cands.add(c1);
			for (int n2 : PathFinder.NEIGHBOURS8){
				int c2 = c1 + n2;
				if (c2 != pos && freeCell(lv, c2) && !cands.contains(c2)) cands.add(c2);
			}
		}
		int best = -1;
		float bestScore = 0;
		for (int c : cands){
			int dist = lv.distance(c, target);
			if (dist < 2) continue;
			float score = Math.min(dist, 3) * 10;
			ConeAOE cone = new ConeAOE(new Ballistica(c, target, Ballistica.WONT_STOP), FLAME_RANGE, 90,
					Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
			if (cone.cells.contains(target)) score += 5;
			score += Random.Float();
			if (best == -1 || score > bestScore){
				best = c;
				bestScore = score;
			}
		}
		return best;
	}

	private static boolean freeCell(Level lv, int c){
		return c >= 0 && c < lv.length() && lv.passable[c] && !lv.solid[c] && Actor.findChar(c) == null;
	}

	public boolean isOverheated(){
		return overheat > 0;
	}

	//화염을 3번 뿜었거나 간헐천 물을 뒤집어썼다: 과열된다
	public void overheat(){
		if (!isAlive() || isMining()) return;
		boolean already = overheat > 0;
		overheat = OVERHEAT_TURNS;
		flameCasts = 0;
		if (sprite != null){
			sprite.emitter().burst(Speck.factory(Speck.STEAM), 10);
			sprite.resetColor();
			if (!already) sprite.showStatus(CharSprite.WARNING, Messages.get(this, "overheat"));
		}
	}

	private static final int MELEE_BEFORE_PUSH = 5;
	private static final int PUSH_POWER = 3;
	private int meleeCount = 0;

	@Override
	public void onAttackComplete() {
		meleeCount++;
		super.onAttackComplete();
	}

	//영웅을 밀쳐내고, 밀려난 자리를 향해 화염방사를 예고한다
	private void pushAndFlame(HotSpringBossLevel level, Char hero){
		if (sprite != null) swingAt(hero.pos);
		Ballistica dir = new Ballistica(pos, hero.pos, Ballistica.STOP_TARGET);
		Ballistica traj = new Ballistica(hero.pos, dir.path.get(dir.path.size() - 1), Ballistica.PROJECTILE);
		if (traj.path.size() < 2 || traj.path.get(1) == hero.pos){
			traj = new Ballistica(hero.pos, hero.pos + (hero.pos - pos), Ballistica.PROJECTILE);
		}
		int dist = Math.min(traj.dist, PUSH_POWER);
		while (dist > 0 && Actor.findChar(traj.path.get(dist)) != null) dist--;
		int landing = traj.path.get(Math.max(0, dist));

		if (hero instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero){
			((com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) hero).interrupt();
		}
		com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave.throwChar(hero, traj, PUSH_POWER, false, true, this);

		flamethrower(level, landing);
		flameCd = FLAME_PERIOD;
	}

	private ConeAOE flameCone(int target){
		return new ConeAOE(new Ballistica(pos, target, Ballistica.WONT_STOP), FLAME_RANGE, 90,
				Ballistica.STOP_TARGET | Ballistica.STOP_SOLID);
	}

	//지금 자리에서 target 쪽으로 화염을 뿜으면 target 칸에 닿는가
	private boolean flameReaches(int target){
		return flameCone(target).cells.contains(target);
	}

	private void flamethrower(HotSpringBossLevel level, int target){
		ConeAOE cone = flameCone(target);
		for (int c : cone.cells){
			if (c != pos) level.addStrike(c, 1, HotSpringBossLevel.FLAME, HotSpringBossLevel.OWNER_MEGU);
		}
		if (sprite != null){
			sprite.turnTo(pos, target);
			sprite.emitter().burst(FlameParticle.FACTORY, 10);
		}
		Sample.INSTANCE.play(Assets.Sounds.BURNING, 0.6f, 1.3f);
		if (Random.Int(3) == 0) HotSpringBossLevel.yellAs("megu", "flame_" + Random.IntRange(1, 3));
	}

	//원형 화염은 2턴 뒤에 불길이 인다
	private static final int RING_DELAY = 2;

	private void ringFlame(HotSpringBossLevel level, int center){
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (Dungeon.level.trueDistance(c, center) <= 2.5f){
				level.addStrike(c, RING_DELAY, HotSpringBossLevel.FLAME, HotSpringBossLevel.OWNER_MEGU);
			}
		}
		level.lobFlame(this, center);
		HotSpringBossLevel.yellAs("megu", "ring");
	}

	// ===================== 바위 채굴 =====================

	//target 쪽으로 한 걸음. 막힌 벽은 1턴에 하나씩 판다
	private boolean chaseTurn(HotSpringBossLevel level, int target){
		int step = level.meguStep(pos, target);
		if (step == -1 || step == target){
			spend(TICK);
			return true;
		}
		if (Dungeon.level.solid[step]){
			if (sprite != null) swingAt(step);
			level.meguDig(step);
			spend(TICK);
			return true;
		}
		if (Actor.findChar(step) == null){
			int from = pos;
			move(step, false);
			if (sprite != null) moveSprite(from, step);
			spend(1 / speed());
		} else {
			spend(TICK);
		}
		return true;
	}

	private boolean miningTurn(HotSpringBossLevel level){
		Char t = (Char) Actor.findById(miningTarget);
		if (!(t instanceof GeyserRock) || !t.isAlive()){
			//영웅이 먼저 바위를 부쉈다: 회복하지 못하고 무적만 풀린다
			stopMining();
			HotSpringBossLevel.yellAs("megu", "rock_lost");
			spend(TICK);
			return true;
		}
		GeyserRock rock = (GeyserRock) t;

		if (Dungeon.level.adjacent(pos, rock.pos)){
			if (sprite != null) swingAt(rock.pos);
			level.meguMined(this, rock);
			int heal = Math.round(HT * (Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 0.15f : 0.10f));
			heal = Math.min(heal, HT - HP);
			HP += heal;
			if (sprite != null && heal > 0){
				sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText.HEALING);
			}
			stopMining();
			HotSpringBossLevel.yellAs("megu", "mined");
			//캐낸 뒤에는 1턴 쉰다
			spend(TICK * 2);
			return true;
		}

		int step = level.meguStep(pos, rock.pos);
		if (step == -1){
			spend(TICK);
			return true;
		}
		if (Dungeon.level.solid[step]){
			//벽을 파는 데 1턴
			if (sprite != null) swingAt(step);
			level.meguDig(step);
			spend(TICK);
			return true;
		}
		if (Actor.findChar(step) == null){
			int from = pos;
			move(step, false);
			if (sprite != null) moveSprite(from, step);
			spend(1 / speed());
		} else {
			spend(TICK);
		}
		return true;
	}

	private void startMining(){
		HotSpringBossLevel level = level();
		if (level == null) return;
		GeyserRock rock = level.randomRock();
		if (rock == null) return;
		miningTarget = rock.id();
		rock.activate();
		//채굴하러 가는 동안은 공격하지 않는다: 예고해 둔 화염도 거둔다
		level.clearStrikesOf(HotSpringBossLevel.OWNER_MEGU);
		if (sprite != null){
			sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "invulnerable"));
			sprite.resetColor(); //MeguSprite가 채굴 중이면 주황빛을 입힌다
		}
		HotSpringBossLevel.yellAs("megu", "mine_go");
	}

	private void stopMining(){
		if (miningTarget != -1) nextThreshold = Math.max(0, HP - HT / 5);
		miningTarget = -1;
		if (sprite != null) sprite.resetColor();
	}

	public int miningTargetId(){
		return miningTarget;
	}

	//물 위에 올라섰다: 잃은 체력 2%당 1만큼의 방어막을 그 양까지 얻는다
	public void steamShield(){
		int amount = (int)(((HT - HP) * 100f / HT) / 2f);
		if (amount <= 0) return;
		SteamShield s = Buff.affect(this, SteamShield.class);
		if (s.shielding() < amount){
			s.setShield(amount);
			if (sprite != null){
				sprite.emitter().burst(Speck.factory(Speck.STEAM), 6);
				sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(amount), com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText.SHIELDING);
			}
		}
	}

	public static class SteamShield extends ShieldBuff {
		{
			type = buffType.POSITIVE;
		}
	}

	private boolean invulnWarned = false;

	@Override
	public boolean isInvulnerable(Class effect) {
		if (isMining() && !invulnWarned){
			invulnWarned = true;
			GLog.w(Messages.get(this, "mining_hint"));
		}
		return isMining() || super.isInvulnerable(effect);
	}

	//한 번에 큰 피해를 입어도 다음 체력 구간에서 멈추도록, 피해 처리 중의 쓰러짐은 미룬다
	private boolean inDamage = false;

	@Override
	public void damage(int dmg, Object src) {
		//과열 중에는 받는 피해가 50% 늘어난다
		if (overheat > 0 && !isMining() && dmg > 0){
			dmg = Math.round(dmg * 1.5f);
		}
		int preHP = HP;
		inDamage = true;
		try {
			super.damage(dmg, src);
		} finally {
			inDamage = false;
		}
		if (isInvulnerable(src.getClass())){
			return;
		}

		int dmgTaken = preHP - HP;
		if (dmgTaken > 0) {
			LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
			if (lock != null && !isImmune(src.getClass())){
				if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES))   lock.addTime(dmgTaken/2f);
				else                                                    lock.addTime(dmgTaken);
			}
		}

		//체력이 20% 깎일 때마다 바위를 캐러 간다 (회복한 뒤에도 그때부터 다시 20%)
		if (!isMining() && nextThreshold() > 0 && HP <= nextThreshold()){
			int threshold = nextThreshold();
			if (canStillMine()){
				HP = Math.max(HP, threshold);
				startMining();
			} else {
				nextThreshold = 0;
			}
		}
	}

	@Override
	public void die( Object cause ) {
		if (inDamage && !isMining() && canStillMine()){
			HP = 0; //damage()에서 구간 체력으로 되돌린다
			return;
		}
		stopMining();
		super.die( cause );
		HotSpringBossLevel.yellAs("megu", "defeated_megu");
		HotSpringBossLevel level = level();
		if (level != null) level.meguDown(this);
	}

	@Override
	public CharSprite sprite() {
		CharSprite s = super.sprite();
		s.resetColor();
		return s;
	}

	@Override
	public String description() {
		String desc = super.description();
		if (isMining()) {
			desc += "\n\n" + Messages.get(this, "desc_mining");
		} else if (isOverheated()) {
			desc += "\n\n" + Messages.get(this, "desc_overheat");
		}
		return desc;
	}

	{
		immunities.add(Sleep.class);
		immunities.add(Burning.class);
		immunities.add(Fire.class);

		resistances.add(Terror.class);
		resistances.add(Charm.class);
		resistances.add(Vertigo.class);
	}

	private static final String FLAME_CD = "flame_cd";
	private static final String FLAME_CASTS = "flame_casts";
	private static final String MELEE_COUNT = "melee_count";
	private static final String OVERHEAT = "overheat";
	private static final String RING_CD = "ring_cd";
	private static final String THRESHOLDS = "thresholds";
	private static final String NEXT_THRESHOLD = "next_threshold";
	private static final String MINING = "mining";
	private static final String INTRO = "intro";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(FLAME_CD, flameCd);
		bundle.put(FLAME_CASTS, flameCasts);
		bundle.put(MELEE_COUNT, meleeCount);
		bundle.put(OVERHEAT, overheat);
		bundle.put(RING_CD, ringCd);
		bundle.put(NEXT_THRESHOLD, nextThreshold());
		bundle.put(MINING, miningTarget);
		bundle.put(INTRO, introDone);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		flameCd = bundle.getInt(FLAME_CD);
		flameCasts = bundle.getInt(FLAME_CASTS);
		meleeCount = bundle.getInt(MELEE_COUNT);
		overheat = bundle.getInt(OVERHEAT);
		ringCd = bundle.getInt(RING_CD);
		if (bundle.contains(NEXT_THRESHOLD)) nextThreshold = bundle.getInt(NEXT_THRESHOLD);
		else nextThreshold = HT * (4 - bundle.getInt(THRESHOLDS)) / 5;
		miningTarget = bundle.getInt(MINING);
		introDone = bundle.getBoolean(INTRO);
		if (introDone) BossHealthBar.assignBoss(this);
	}

	//공격 동작만 보여 준다 (기본 공격 처리를 부르지 않는다)
	private void swingAt(int cell){
		final com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite s = sprite;
		s.attack(cell, new com.watabou.utils.Callback() {
			@Override
			public void call() {
				s.idle();
			}
		});
	}
}
