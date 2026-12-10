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
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.HotSpringBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PylonSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * 15층 보스전의 온천 굴착기 (DM-300 보스전의 파일런 자리).
 * 메구의 체력이 구간에 닿으면 카스미가 하나씩 가동하고, 가동 중에는 메구가 "굴착 열중" 상태가 되어 피해를 받지 않는다.
 * 가동 중인 굴착기는 매 턴 주변 두 칸(돌아가며)에 뜨거운 증기를 뿜는다.
 * 부서지면 그 자리에 온천 웅덩이가 생긴다. 보스들의 공격(메구의 화염, 카스미의 발파)에도 피해를 받는다.
 */
public class DrillRig extends Mob {

	{
		//임시 스프라이트: 파일런
		spriteClass = PylonSprite.class;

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

	private int targetNeighbor = Random.Int(8);

	@Override
	protected boolean act() {
		if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()){
			fieldOfView = new boolean[Dungeon.level.length()];
		}
		Dungeon.level.updateFieldOfView( this, fieldOfView );

		throwItems();

		sprite.hideAlert();
		sprite.hideLost();

		enemy = chooseEnemy();
		enemySeen = enemy != null && enemy.isAlive() && fieldOfView[enemy.pos] && enemy.invisible <= 0;

		if (alignment == Alignment.NEUTRAL){
			spend(TICK);
			return true;
		}

		//증기 분출: 서로 반대편 두 칸 (강화된 보스: 세 칸)
		ArrayList<Integer> steamCells = new ArrayList<>();
		steamCells.add(pos + PathFinder.CIRCLE8[targetNeighbor]);
		if (Dungeon.isChallenged(Challenges.STRONGER_BOSSES)){
			steamCells.add(pos + PathFinder.CIRCLE8[(targetNeighbor+3)%8]);
			steamCells.add(pos + PathFinder.CIRCLE8[(targetNeighbor+5)%8]);
		} else {
			steamCells.add(pos + PathFinder.CIRCLE8[(targetNeighbor+4)%8]);
		}

		boolean visible = Dungeon.level.heroFOV[pos];
		for (int cell : steamCells){
			if (Dungeon.level.heroFOV[cell]){
				visible = true;
				CellEmitter.get(cell).burst(Speck.factory(Speck.STEAM), 6);
			}
		}
		if (visible) {
			sprite.flash();
			Sample.INSTANCE.play( Assets.Sounds.GAS, 0.6f, 1.4f );
		}

		for (int cell : steamCells) {
			scald(Actor.findChar(cell));
		}

		targetNeighbor = (targetNeighbor+1)%8;

		spend(TICK);
		return true;
	}

	private void scald( Char ch ){
		if (ch == null || ch instanceof Megu || ch instanceof Kasumi || ch instanceof DrillRig) return;
		ch.sprite.flash();
		ch.damage(Random.NormalIntRange(8, 14), new Steam());
		if (ch == Dungeon.hero) {
			Statistics.scoreAlert(-100, "boss");
			Statistics.bossScores[2] -= 100;
		}
	}

	public static class Steam implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail(this);
			GLog.n(Messages.get(DrillRig.class, "steam_death"));
		}
	}

	public void activate(){
		alignment = Alignment.ENEMY;
		state = HUNTING; //so allies know to attack it
		((PylonSprite) sprite).activate();
	}

	@Override
	public CharSprite sprite() {
		PylonSprite p = (PylonSprite) super.sprite();
		if (alignment != Alignment.NEUTRAL) p.activate();
		return p;
	}

	@Override
	public void beckon(int cell) {
		//do nothing
	}

	@Override
	public String description() {
		if (alignment == Alignment.NEUTRAL){
			return Messages.get(this, "desc_inactive");
		} else {
			return Messages.get(this, "desc_active");
		}
	}

	@Override
	public boolean interact(Char c) {
		return true;
	}

	@Override
	public boolean add(Buff buff) {
		if (alignment != Alignment.NEUTRAL) {
			return super.add(buff);
		}
		return false;
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		return alignment == Alignment.NEUTRAL || super.isInvulnerable(effect);
	}

	@Override
	public void damage(int dmg, Object src) {
		if (dmg >= 15 && !(src instanceof HotSpringBossLevel.FriendlyFire)){
			//파일런과 같은 피해 감소: 15/16/17/18/19/20 dmg at 15/17/20/24/29/36 incoming dmg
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
			((HotSpringBossLevel) Dungeon.level).rigDestroyed(this);
		}
	}

	private static final String ALIGNMENT = "alignment";
	private static final String TARGET_NEIGHBOUR = "target_neighbour";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(ALIGNMENT, alignment);
		bundle.put(TARGET_NEIGHBOUR, targetNeighbor);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		alignment = bundle.getEnum(ALIGNMENT, Alignment.class);
		super.restoreFromBundle(bundle);
		targetNeighbor = bundle.getInt(TARGET_NEIGHBOUR);
	}
}
