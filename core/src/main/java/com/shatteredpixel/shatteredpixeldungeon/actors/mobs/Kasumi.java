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

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.HotSpringBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.KasumiSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * 15층 2차 보스: 게헨나 온천개발부 부장 카스미. 메구가 쓰러지면 드릴을 타고 출구 쪽 벽을 뚫고 나타난다.
 *
 * 근접 공격형. 매 턴 주변 3x3의 단단한 지형을 부수므로, 벽을 무시하고 영웅에게 일직선으로 다가온다.
 * 주기적으로 영웅을 밀쳐내고(붙어 있을 때) 영웅의 자리에 폭탄을 던진다. 폭탄은 3턴 뒤부터,
 * 영웅이 폭탄 주변 5x5 안에 있고 카스미의 시야에 있으면 기폭된다.
 * 체력 75%/50%/25%: 무적이 되어 세로 띠 / 가로 띠 / 맵 전체의 단단한 지형에 2턴 뒤 발파.
 * 체력 25% 미만: 이동 속도 2배. 1칸 움직일 때마다 주변 4칸 안의 빈 칸에 1턴 뒤 낙석.
 *                단단한 지형을 부수며 움직인 턴에는 속도가 1배로 떨어진다.
 */
public class Kasumi extends Mob {

	{
		//임시 스프라이트
		spriteClass = KasumiSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 240 : 180;
		EXP = 15;
		defenseSkill = 15;

		properties.add(Property.BOSS);

		state = HUNTING;
	}

	private static final int BOMB_PERIOD = 6;
	private static final int BOMB_RANGE = 7;
	private static final int PUSH_POWER = 3;

	private int bombCd = 3;
	private int thresholdsPassed = 0;
	private int bandTurns = 0;
	private boolean frenzyAnnounced = false;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 12, 20 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 26;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 6);
	}

	private HotSpringBossLevel level(){
		return Dungeon.level instanceof HotSpringBossLevel ? (HotSpringBossLevel) Dungeon.level : null;
	}

	public boolean inFrenzy(){
		return thresholdsPassed >= 3 && bandTurns <= 0;
	}

	@Override
	protected boolean act() {
		if (!BossHealthBar.isAssigned()){
			BossHealthBar.assignBoss(this);
		}

		if (paralysed > 0){
			return super.act();
		}

		HotSpringBossLevel level = level();
		Char hero = Dungeon.hero;
		if (level == null || hero == null) return super.act();

		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}

		//띠 발파를 준비하는 동안에는 무적인 채로 기다린다
		if (bandTurns > 0){
			bandTurns--;
			Dungeon.level.updateFieldOfView(this, fieldOfView);
			spend(TICK);
			return true;
		}

		if (thresholdsPassed >= 3 && !frenzyAnnounced){
			frenzyAnnounced = true;
			HotSpringBossLevel.yellAs("kasumi", "frenzy");
			HotSpringBossLevel.yellAs("kasumi", "prefect_hint_2");
		}

		//주변 3x3의 단단한 지형을 즉시 부순다
		boolean broke = level.kasumiBreakAround(pos);
		Dungeon.level.updateFieldOfView(this, fieldOfView);

		if (bombCd > 0) bombCd--;

		if (hero.invisible > 0 || !hero.isAlive()){
			spend(TICK);
			return true;
		}

		int d = Dungeon.level.distance(pos, hero.pos);

		if (d <= 1){
			if (bombCd <= 0){
				pushAndBomb(level, hero);
				bombCd = BOMB_PERIOD;
				spend(TICK);
				return true;
			}
			return super.act();
		}

		if (bombCd <= 0 && fieldOfView[hero.pos] && d <= BOMB_RANGE){
			throwCluster(level, hero.pos);
			HotSpringBossLevel.yellAs("kasumi", "bomb");
			bombCd = BOMB_PERIOD;
			spend(TICK);
			return true;
		}

		int step = straightStep(hero.pos);
		if (step == -1){
			spend(TICK);
			return true;
		}
		int from = pos;
		move(step, false);
		if (sprite != null) moveSprite(from, step);

		if (inFrenzy()){
			level.kasumiRockfall(pos);
			//단단한 지형을 부수며 움직인 턴에는 속도가 1배로 떨어진다
			spend(broke ? TICK : TICK/2f);
		} else {
			spend(1 / speed());
		}
		return true;
	}

	//벽을 고려하지 않고 영웅 쪽으로 곧장 한 칸
	private int straightStep(int target){
		int w = Dungeon.level.width();
		int dx = Integer.signum(target % w - pos % w);
		int dy = Integer.signum(target / w - pos / w);
		int[] options = {dx + dy*w, dx, dy*w};
		for (int o : options){
			if (o == 0) continue;
			int c = pos + o;
			if (Dungeon.level.passable[c] && Actor.findChar(c) == null) return c;
		}
		//막혔다면 거리를 줄이는 아무 칸
		int best = -1;
		for (int n : PathFinder.NEIGHBOURS8){
			int c = pos + n;
			if (!Dungeon.level.passable[c] || Actor.findChar(c) != null) continue;
			if (Dungeon.level.trueDistance(c, target) < Dungeon.level.trueDistance(pos, target)
					&& (best == -1 || Dungeon.level.trueDistance(c, target) < Dungeon.level.trueDistance(best, target))){
				best = c;
			}
		}
		return best;
	}

	//집속 폭탄: 목표 지점에 1개, 그 반경 3 안의 빈 바닥에 2개를 더 흩뿌린다
	private void throwCluster(HotSpringBossLevel level, int target){
		level.throwBomb(this, target);
		java.util.ArrayList<Integer> spots = new java.util.ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (c == target || Dungeon.level.distance(c, target) > 3) continue;
			if (!Dungeon.level.passable[c] || Dungeon.level.solid[c] || Dungeon.level.pit[c]) continue;
			if (Dungeon.level.heaps.get(c) != null || Actor.findChar(c) != null) continue;
			spots.add(c);
		}
		com.watabou.utils.Random.shuffle(spots);
		for (int i = 0; i < 2 && i < spots.size(); i++){
			level.throwBomb(this, spots.get(i));
		}
	}

	private void pushAndBomb(HotSpringBossLevel level, Char hero){
		if (sprite != null) swingAt(hero.pos);
		Ballistica dir = new Ballistica(pos, hero.pos, Ballistica.STOP_TARGET);
		Ballistica traj = new Ballistica(hero.pos, dir.path.get(dir.path.size() - 1), Ballistica.PROJECTILE);
		if (traj.path.size() < 2 || traj.path.get(1) == hero.pos){
			traj = new Ballistica(hero.pos, hero.pos + (hero.pos - pos), Ballistica.PROJECTILE);
		}

		//밀려날 자리를 미리 계산해 폭탄을 그곳에 던진다
		int dist = Math.min(traj.dist, PUSH_POWER);
		while (dist > 0 && Actor.findChar(traj.path.get(dist)) != null) dist--;
		int landing = traj.path.get(Math.max(0, dist));

		//밀려난 영웅은 하던 행동(이동, 휴식 등)을 멈춘다
		if (hero instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero){
			((com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) hero).interrupt();
		}
		WandOfBlastWave.throwChar(hero, traj, PUSH_POWER, false, true, this);
		throwCluster(level, landing);
		HotSpringBossLevel.yellAs("kasumi", "push");
	}

	//메구가 쓰러진 뒤 나타났다
	public void arrive(){
		BossHealthBar.assignBoss(this);
		HotSpringBossLevel.yellAs("kasumi", "arrive_kasumi");
		HotSpringBossLevel.yellAs("kasumi", "prefect_hint");
		notice();
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		return bandTurns > 0 || super.isInvulnerable(effect);
	}

	//한 번에 큰 피해를 입어도 다음 체력 구간에서 멈추도록, 피해 처리 중의 쓰러짐은 미룬다
	private boolean inDamage = false;

	@Override
	public void damage(int dmg, Object src) {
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

		//체력 75%, 50%, 25%: 띠 발파
		if (thresholdsPassed < 3){
			int threshold = HT * (3 - thresholdsPassed) / 4;
			if (HP <= threshold){
				HP = Math.max(HP, threshold);
				thresholdsPassed++;
				HotSpringBossLevel level = level();
				if (level != null){
					level.startBand(thresholdsPassed);
					bandTurns = HotSpringBossLevel.BAND_TURNS;
					if (sprite != null){
						sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "invulnerable"));
					}
				}
			}
		}
	}

	@Override
	public void die( Object cause ) {
		if (inDamage && thresholdsPassed < 3){
			HP = 0; //damage()에서 구간 체력으로 되돌린다
			return;
		}
		super.die( cause );
		HotSpringBossLevel.yellAs("kasumi", "defeated_kasumi");
		HotSpringBossLevel level = level();
		if (level != null) level.kasumiDown(this);
	}

	@Override
	public String description() {
		String desc = super.description();
		if (bandTurns > 0) {
			desc += "\n\n" + Messages.get(this, "desc_band");
		}
		return desc;
	}

	{
		immunities.add(Sleep.class);

		resistances.add(Terror.class);
		resistances.add(Charm.class);
		resistances.add(Vertigo.class);
	}

	private static final String BOMB_CD = "bomb_cd";
	private static final String THRESHOLDS = "thresholds";
	private static final String BAND_TURNS = "band_turns";
	private static final String FRENZY = "frenzy";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(BOMB_CD, bombCd);
		bundle.put(THRESHOLDS, thresholdsPassed);
		bundle.put(BAND_TURNS, bandTurns);
		bundle.put(FRENZY, frenzyAnnounced);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		bombCd = bundle.getInt(BOMB_CD);
		thresholdsPassed = bundle.getInt(THRESHOLDS);
		bandTurns = bundle.getInt(BAND_TURNS);
		frenzyAnnounced = bundle.getBoolean(FRENZY);
		BossHealthBar.assignBoss(this);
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
