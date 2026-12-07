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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.NozomiSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * 노조미: 가까운 거리에서 리볼버(데들리 스위치)로 공격한다.
 * 특수 공격 "부스터 대시": 영웅 쪽으로 최대 8칸 직선을 예고한 뒤, 2턴 뒤 그 선을 따라 돌진하며 선 위의 모두에게 피해를 준다.
 */
public class Nozomi extends HighlanderBoss {

	{
		spriteClass = NozomiSprite.class;

		HP = HT = Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.STRONGER_BOSSES) ? 150 : 120;
		EXP = 10;
		defenseSkill = 12;
	}

	private static final int DASH_RANGE = 8;

	private int[] dashPath = new int[0];
	private int dashTurns = 0;

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 6, 12 );
	}

	@Override
	public int attackSkill( Char target ) {
		return 18;
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 4);
	}

	@Override
	protected boolean canAttack( Char enemy ) {
		//리볼버는 3칸 이내에서만
		return Dungeon.level.distance(pos, enemy.pos) <= 3
				&& new Ballistica( pos, enemy.pos, Ballistica.PROJECTILE).collisionPos == enemy.pos;
	}

	@Override
	protected int abilityCooldownMax() {
		return enraged ? 5 : 7;
	}

	@Override
	protected Boolean actBeforeHunting() {
		if (dashTurns > 0){
			dashTurns--;
			if (dashTurns == 0){
				return doDash();
			}
			//예고 표시를 유지하며 기다린다
			for (int c : dashPath){
				GameScene.targetedCell(c, dashTurns);
			}
			spend(TICK);
			return true;
		}
		return null;
	}

	@Override
	protected boolean useAbility() {
		int dist = Dungeon.level.distance(pos, enemy.pos);
		if (dist < 2 || dist > DASH_RANGE || !fieldOfView[enemy.pos]){
			return false;
		}

		Ballistica line = new Ballistica(pos, enemy.pos, Ballistica.STOP_SOLID);
		int count = 0;
		int[] cells = new int[DASH_RANGE];
		for (int i = 1; i <= Math.min(line.dist, DASH_RANGE); i++){
			int c = line.path.get(i);
			if (Dungeon.level.solid[c] || !Dungeon.level.passable[c]) break;
			cells[count++] = c;
		}
		if (count < 2){
			return false;
		}

		dashPath = new int[count];
		System.arraycopy(cells, 0, dashPath, 0, count);
		dashTurns = 2;

		for (int c : dashPath){
			GameScene.targetedCell(c, dashTurns);
		}

		yell(Messages.get(this, "booster"));
		if (enemy == Dungeon.hero){
			GLog.w(Messages.get(this, "booster_hint"));
		}
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		CellEmitter.get(pos).burst(FlameParticle.FACTORY, 6);

		spend(TICK);
		return true;
	}

	private boolean doDash(){
		int[] path = dashPath;
		dashPath = new int[0];

		//도착 지점: 경로에서 아무도 없는 가장 먼 칸
		int end = pos;
		for (int i = path.length-1; i >= 0; i--){
			if (Actor.findChar(path[i]) == null && Dungeon.level.passable[path[i]]){
				end = path[i];
				break;
			}
		}

		boolean multi = strongerBosses();
		for (int c : path){
			if (Dungeon.level.heroFOV[c]){
				CellEmitter.get(c).burst(FlameParticle.FACTORY, 4);
			}
			Char ch = Actor.findChar(c);
			if (ch != null && ch != this && ch.isAlive()){
				int dmg = Random.NormalIntRange(10, 16);
				if (multi) dmg = Math.round(dmg * 1.25f);
				dmg -= ch.drRoll();
				if (dmg > 0) ch.damage(dmg, new BoosterDash());
				if (ch == Dungeon.hero){
					Statistics.qualifiedForBossChallengeBadge = false;
					Dungeon.hero.interrupt();
				}
			}
		}

		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		Camera.main.shake(2, 0.3f);

		spend(TICK);

		if (end != pos){
			int oldPos = pos;
			move(end, false);
			sprite.interruptMotion();
			Actor.add(new Pushing(this, oldPos, end));
		}
		return true;
	}

	public static class BoosterDash implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail(this);
			GLog.n(Messages.get(Nozomi.class, "dash_death"));
		}
	}

	private static final String DASH_PATH  = "dash_path";
	private static final String DASH_TURNS = "dash_turns";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put( DASH_PATH, dashPath );
		bundle.put( DASH_TURNS, dashTurns );
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(DASH_PATH)) dashPath = bundle.getIntArray( DASH_PATH );
		dashTurns = bundle.getInt( DASH_TURNS );
	}
}
