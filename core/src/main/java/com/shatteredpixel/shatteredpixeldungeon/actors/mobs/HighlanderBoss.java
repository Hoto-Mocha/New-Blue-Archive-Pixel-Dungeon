/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.items.TengusMask;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.DriedRose;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.levels.TrainBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Bundle;

/**
 * 10층 보스 히카리, 노조미의 공통 로직.
 * 두 보스를 모두 쓰러뜨려야 전투가 끝나며, 마지막으로 쓰러진 보스가 보상을 떨어뜨린다.
 */
public abstract class HighlanderBoss extends Mob {

	{
		HUNTING = new Hunting();
		state = HUNTING;

		properties.add(Property.BOSS);

		viewDistance = 12;

		immunities.add( Blindness.class );
		immunities.add( Dread.class );
		immunities.add( Terror.class );
	}

	//특수 공격 대기 시간
	protected int abilityCooldown = 3;
	//짝이 쓰러지면 분노해서 특수 공격을 더 자주 쓴다
	protected boolean enraged = false;

	protected abstract int abilityCooldownMax();

	//특수 공격을 시도한다. 사용했다면 턴을 소모하고 true를 반환
	protected abstract boolean useAbility();

	//이 보스가 턴 시작 시 따로 처리할 일이 있다면 (돌진 준비 등) 처리하고 act()의 결과를 반환. 없으면 null
	protected Boolean actBeforeHunting(){
		return null;
	}

	protected boolean strongerBosses(){
		return Dungeon.isChallenged(Challenges.STRONGER_BOSSES);
	}

	public HighlanderBoss partner(){
		if (Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs){
			if (m != this && m instanceof HighlanderBoss && m.isAlive()){
				return (HighlanderBoss) m;
			}
		}
		return null;
	}

	@Override
	protected boolean act() {
		if (!BossHealthBar.isAssigned()){
			BossHealthBar.assignBoss(this);
			if (HP <= HT/2) BossHealthBar.bleed(true);
		}
		return super.act();
	}

	@Override
	public void damage(int dmg, Object src) {
		if (!Dungeon.level.mobs.contains(this)){
			return;
		}

		int beforeHitHP = HP;
		super.damage(dmg, src);
		dmg = beforeHitHP - HP;

		LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
		if (lock != null && !isImmune(src.getClass()) && !isInvulnerable(src.getClass())){
			if (strongerBosses())   lock.addTime(2*dmg/3f);
			else                    lock.addTime(dmg);
		}

		if (HP <= HT/2 && beforeHitHP > HT/2 && BossHealthBar.isAssigned()){
			BossHealthBar.bleed(true);
		}
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) {
			BossHealthBar.assignBoss(this);
		}
		yell(Messages.get(this, "notice"));
		for (Char ch : com.shatteredpixel.shatteredpixeldungeon.actors.Actor.chars()){
			if (ch instanceof DriedRose.GhostHero){
				((DriedRose.GhostHero) ch).sayBoss();
				break;
			}
		}
	}

	protected void enrage(){
		enraged = true;
		abilityCooldown = Math.min(abilityCooldown, 1);
		yell(Messages.get(this, "enraged"));
	}

	@Override
	public void die( Object cause ) {
		HighlanderBoss partner = partner();

		if (partner == null && Dungeon.hero.subClass == HeroSubClass.NONE) {
			Dungeon.level.drop( new TengusMask(), pos ).sprite.drop();
		}

		super.die( cause );
		yell( Messages.get(this, "defeated") );

		if (partner != null){
			partner.enrage();
			BossHealthBar.assignBoss(partner);
			if (partner.HP <= partner.HT/2) BossHealthBar.bleed(true);
			return;
		}

		//마지막 보스가 쓰러졌다
		GameScene.bossSlain();

		Badges.validateBossSlain();
		if (Statistics.qualifiedForBossChallengeBadge){
			Badges.validateBossChallengeCompleted();
		}
		Statistics.scoreAlert(2000, "boss");
		Statistics.bossScores[1] += 2000;

		LloydsBeacon beacon = Dungeon.hero.belongings.getItem(LloydsBeacon.class);
		if (beacon != null) {
			beacon.upgrade();
		}

		if (Dungeon.level instanceof TrainBossLevel){
			((TrainBossLevel) Dungeon.level).queueProgress();
		}
	}

	protected class Hunting extends Mob.Hunting {
		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			Boolean handled = actBeforeHunting();
			if (handled != null){
				return handled;
			}

			if (abilityCooldown > 0) abilityCooldown--;

			enemySeen = enemyInFOV;
			if (enemyInFOV && enemy != null && enemy.isAlive() && !isCharmedBy(enemy)
					&& abilityCooldown <= 0 && useAbility()){
				abilityCooldown = abilityCooldownMax();
				return true;
			}

			return super.act(enemyInFOV, justAlerted);
		}
	}

	private static final String ABILITY_COOLDOWN = "ability_cooldown";
	private static final String ENRAGED          = "enraged";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put( ABILITY_COOLDOWN, abilityCooldown );
		bundle.put( ENRAGED, enraged );
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		abilityCooldown = bundle.getInt( ABILITY_COOLDOWN );
		enraged = bundle.getBoolean( ENRAGED );
	}
}
