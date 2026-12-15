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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.levels.HotSpringBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GeyserRockSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

/**
 * 15층 보스전의 간헐천 바위 (DM-300 보스전의 전력탑 자리).
 * 평소에는 무적인 패시브 몹이고, 벽 속에 있을 수도 있다.
 * 메구의 채굴 목표가 되면 '흔들리는 간헐천 바위'로 활성화되어 무적이 풀리고, 영웅에게 위치가 드러난다.
 * 어떤 공격으로든 부술 수 있고(전력탑과 같은 체력과 피해 상한), 곡괭이가 있으면 언제든 한 번에 캐낼 수 있다.
 */
public class GeyserRock extends Mob {

	{
		spriteClass = GeyserRockSprite.class;

		HP = HT = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 80 : 50;

		maxLvl = -2;

		properties.add(Property.MINIBOSS);
		properties.add(Property.BOSS_MINION);
		properties.add(Property.INORGANIC);
		properties.add(Property.IMMOVABLE);
		properties.add(Property.STATIC);

		state = PASSIVE;
		alignment = Alignment.NEUTRAL;
	}

	public boolean isShaking(){
		return alignment != Alignment.NEUTRAL;
	}

	@Override
	protected boolean act() {
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );
		sprite.hideAlert();
		sprite.hideLost();
		spend(TICK);
		return true;
	}

	//메구가 채굴 목표로 삼았다
	public void activate(){
		if (isShaking()) return;
		alignment = Alignment.ENEMY;
		state = HUNTING; //아군이 공격 대상으로 알 수 있도록
		if (sprite != null) ((GeyserRockSprite) sprite).activate();

		//어디선가 바위가 떨리는 소리가 들려오고, 위치가 드러난다
		GLog.w(Messages.get(this, "shake"));
		Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.7f, 0.6f);
		Buff.append(Dungeon.hero, TalismanOfForesight.CharAwareness.class, 9999f).charID = id();
		if (Dungeon.level instanceof HotSpringBossLevel){
			((HotSpringBossLevel) Dungeon.level).reveal(pos);
		}
		Dungeon.observe();
	}

	//메구의 채굴 목표에서 풀렸다 (메구가 쓰러지는 등)
	public void deactivate(){
		alignment = Alignment.NEUTRAL;
		state = PASSIVE;
	}

	//곡괭이로 캐냈다: 무적이어도 한 번에 부서진다
	public void mineOut(Object src){
		if (sprite != null && Dungeon.level.heroFOV[pos]) {
			CellEmitter.get(pos).burst(Speck.factory(Speck.ROCK), 8);
		}
		die(src);
	}

	@Override
	public String name() {
		return isShaking() ? Messages.get(this, "name_active") : super.name();
	}

	@Override
	public CharSprite sprite() {
		GeyserRockSprite s = (GeyserRockSprite) super.sprite();
		if (isShaking()) s.activate();
		return s;
	}

	@Override
	public void beckon(int cell) {
		//do nothing
	}

	@Override
	public String description() {
		return Messages.get(this, isShaking() ? "desc_active" : "desc_inactive");
	}

	@Override
	public boolean interact(Char c) {
		return true;
	}

	@Override
	public boolean add(Buff buff) {
		if (isShaking()) {
			return super.add(buff);
		}
		return false;
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		return !isShaking() || super.isInvulnerable(effect);
	}

	@Override
	public void damage(int dmg, Object src) {
		if (dmg >= 15){
			//전력탑과 같은 피해 감소: 15/16/17/18/19/20 dmg at 15/17/20/24/29/36 incoming dmg
			dmg = 14 + (int)(Math.sqrt(8*(dmg - 14) + 1) - 1)/2;
		}

		LockedFloor lock = Dungeon.hero.buff(LockedFloor.class);
		if (lock != null && !isImmune(src.getClass()) && !isInvulnerable(src.getClass())){
			if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES))   lock.addTime(dmg/2f);
			else                                                    lock.addTime(dmg);
		}
		super.damage(dmg, src);
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		if (Dungeon.level instanceof HotSpringBossLevel){
			((HotSpringBossLevel) Dungeon.level).rockDestroyed(this, cause);
		}
	}

	private static final String ALIGNMENT = "alignment";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ALIGNMENT, alignment);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		alignment = bundle.getEnum(ALIGNMENT, Alignment.class);
		super.restoreFromBundle(bundle);
	}
}
