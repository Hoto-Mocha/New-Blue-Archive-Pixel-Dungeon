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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Sleep;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.levels.HotSpringBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.KasumiSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

/**
 * 15층 보스: 게헨나 온천개발부 부장 카스미.
 *
 * 전투 구역 13번째 세로줄 가운데에 서서 움직이지 않는다. 메구가 살아 있는 동안은 무적이다.
 * BLAST_PERIOD턴마다 맨 오른쪽 암벽을 발파해 지형 전체를 왼쪽으로 한 칸 밀고 (캐릭터도 함께 밀린다), 왼쪽에 낙석을 떨어뜨린다.
 * 연속 발파과 가로줄 발파도 쓴다. (주기 처리는 HotSpringBossLevel.kasumiTurn)
 * 영웅이 바로 옆에 있으면 때린다.
 */
public class Kasumi extends Mob {

	{
		//임시 스프라이트
		spriteClass = KasumiSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 640 : 480;
		EXP = 15;
		defenseSkill = 15;

		properties.add(Property.BOSS);
		properties.add(Property.IMMOVABLE);

		state = HUNTING;

		immunities.add(Paralysis.class);
		immunities.add(Sleep.class);
		immunities.add(Burning.class);
		immunities.add(Fire.class);
		resistances.add(Terror.class);
		resistances.add(Charm.class);
		resistances.add(Vertigo.class);
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 12, com.shatteredpixel.shatteredpixeldungeon.levels.HotSpringBossLevel.strong() ? 24 : 20 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 25;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 6);
	}

	private HotSpringBossLevel level(){
		return Dungeon.level instanceof HotSpringBossLevel ? (HotSpringBossLevel) Dungeon.level : null;
	}

	private boolean meguAlive(){
		HotSpringBossLevel l = level();
		return l != null && l.megu() != null;
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		return meguAlive() || super.isInvulnerable(effect);
	}

	@Override
	protected boolean act() {
		HotSpringBossLevel level = level();
		Char hero = Dungeon.hero;
		if (level == null || hero == null) return super.act();

		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView(this, fieldOfView);
		//영웅을 보고 있으면 기습당하지 않는다
		enemySeen = hero.isAlive() && hero.invisible <= 0 && fieldOfView[hero.pos];
		if (enemySeen) enemy = hero;

		updateGuardVisual();

		//발파 주기는 무슨 일이 있어도 돌아간다
		level.kasumiTurn(this);

		if (!isAlive()) return true;

		if (hero.isAlive() && hero.invisible <= 0 && Dungeon.level.adjacent(pos, hero.pos)){
			enemy = hero;
			return doAttack(hero);
		}

		if (sprite != null) sprite.turnTo(pos, pos + 1);
		spend(TICK);
		return true;
	}

	//메구가 살아 있는 동안 무적임을 방어막 효과로 보여 준다
	//상태가 바뀔 때만 켜고 끈다 (매 턴 끄기를 다시 요청하면 사라지는 연출이 처음부터 다시 시작되어 계속 남는다)
	private CharSprite guardSprite = null;
	private boolean guardShown = false;

	public void updateGuardVisual(){
		if (sprite == null) return;
		if (guardSprite != sprite){
			guardSprite = sprite;
			guardShown = false;
		}
		boolean want = meguAlive();
		if (want && !guardShown) sprite.add(CharSprite.State.SHIELDED);
		else if (!want && guardShown) sprite.remove(CharSprite.State.SHIELDED);
		guardShown = want;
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
	protected boolean getFurther(int target) {
		return false;
	}

	@Override
	public void damage(int dmg, Object src) {
		if (isInvulnerable(src.getClass())){
			if (sprite != null) sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "invulnerable"));
			return;
		}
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
		//즉사 효과 등으로 피해 처리를 건너뛰어도, 메구가 살아 있는 동안에는 쓰러지지 않는다
		if (meguAlive()){
			HP = Math.max(HP, 1);
			if (sprite != null) sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "invulnerable"));
			return;
		}
		super.die( cause );
		HotSpringBossLevel.yellAs("kasumi", "defeated_kasumi");
		HotSpringBossLevel level = level();
		if (level != null) level.kasumiDown(pos);
	}

	@Override
	public String description() {
		String desc = super.description();
		if (meguAlive()) desc += "\n\n" + Messages.get(this, "desc_guarded");
		return desc;
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) BossHealthBar.assignBoss(this);
	}

	//공격 동작만 보여 준다 (기본 공격 처리를 부르지 않는다)
	public void swingAt(int cell){
		final CharSprite s = sprite;
		if (s == null) return;
		s.attack(cell, new Callback() {
			@Override
			public void call() {
				s.idle();
			}
		});
	}
}
