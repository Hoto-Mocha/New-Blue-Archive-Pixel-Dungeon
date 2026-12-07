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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HikariSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * 히카리: 원거리에서 권총(티켓 펀치)으로 공격한다.
 * 특수 공격 "벌금 딱지": 대상에게 시한폭탄 딱지를 붙인다. 몇 턴 뒤 대상 주변 3x3에서 폭발한다.
 * 대상의 체력이 70% 이상이면 폭발 피해가 절반이 되고, 주변에 있는 다른 캐릭터(노조미 포함)도 휘말린다.
 */
public class Hikari extends HighlanderBoss {

	{
		spriteClass = HikariSprite.class;

		HP = HT = Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.STRONGER_BOSSES) ? 125 : 100;
		EXP = 10;
		defenseSkill = 15;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 4, 9 );
	}

	@Override
	public int attackSkill( Char target ) {
		//가까이 붙으면 명중률이 떨어진다
		return Dungeon.level.adjacent(pos, target.pos) ? 10 : 20;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 4);
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		return new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
	}

	@Override
	protected int abilityCooldownMax() {
		return enraged ? 6 : 9;
	}

	@Override
	protected Boolean actBeforeHunting() {
		//붙어 있으면 절반 확률로 거리를 벌린다
		if (enemy != null && enemy.isAlive() && Dungeon.level.adjacent(pos, enemy.pos) && Random.Int(2) == 0){
			int oldPos = pos;
			if (getFurther(enemy.pos)){
				spend( 1 / speed() );
				return moveSprite( oldPos, pos );
			}
		}
		return null;
	}

	@Override
	protected boolean useAbility() {
		if (enemy.buff(TicketBomb.class) != null || !fieldOfView[enemy.pos]){
			return false;
		}
		if (Dungeon.level.distance(pos, enemy.pos) > 8){
			return false;
		}

		TicketBomb bomb = Buff.affect(enemy, TicketBomb.class);
		bomb.set(strongerBosses() ? 4 : 5);

		yell(Messages.get(this, "ticket"));
		if (enemy == Dungeon.hero){
			GLog.w(Messages.get(this, "ticket_hint"));
		}
		sprite.zap(enemy.pos);
		sprite.idle();
		Sample.INSTANCE.play(Assets.Sounds.DEBUFF);

		spend(TICK);
		return true;
	}

	/**
	 * 벌금 딱지: 시간이 다 되면 폭발한다.
	 */
	public static class TicketBomb extends Buff implements Hero.Doom {

		{
			type = buffType.NEGATIVE;
			announced = true;
		}

		private static final int MAX = 5;
		private int left = MAX;

		public void set(int turns){
			left = turns;
		}

		@Override
		public boolean act() {
			left--;
			if (left <= 0){
				explode();
				detach();
			}
			spend(TICK);
			return true;
		}

		private void explode(){
			int center = target.pos;
			boolean multi = Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.STRONGER_BOSSES);

			for (int i : PathFinder.NEIGHBOURS9){
				int cell = center + i;
				if (cell < 0 || cell >= Dungeon.level.length()) continue;

				if (Dungeon.level.heroFOV[cell]){
					CellEmitter.center(cell).burst(BlastParticle.FACTORY, 6);
					CellEmitter.get(cell).burst(SmokeParticle.FACTORY, 3);
				}

				Char ch = Actor.findChar(cell);
				if (ch == null || !ch.isAlive()) continue;

				int dmg;
				if (ch == target){
					dmg = Math.round(ch.HT * 0.3f);
					//체력을 충분히 유지하고 있으면 피해가 절반
					if (ch.HP >= ch.HT * 0.7f) dmg /= 2;
				} else {
					dmg = Random.NormalIntRange(10, 16);
				}
				if (multi) dmg = Math.round(dmg * 1.25f);

				ch.damage(dmg, this);
				if (ch == Dungeon.hero){
					Statistics.qualifiedForBossChallengeBadge = false;
					Dungeon.hero.interrupt();
				}
			}

			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			Camera.main.shake(3, 0.4f);
		}

		@Override
		public int icon() {
			return BuffIndicator.TARGETED;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(1f, 0.6f, 0.2f);
		}

		@Override
		public float iconFadePercent() {
			return Math.max(0, (MAX - left) / (float)MAX);
		}

		@Override
		public String iconTextDisplay() {
			return Integer.toString(left);
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", left);
		}

		@Override
		public void onDeath() {
			Dungeon.fail(this);
			GLog.n(Messages.get(this, "ondeath"));
		}

		private static final String LEFT = "left";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(LEFT, left);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			left = bundle.getInt(LEFT);
		}
	}
}
