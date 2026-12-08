/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Blue Archive Pixel Dungeon
 * Copyright (C) 2023-2026 Hoto-Mocha
 * Created By Claude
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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.sprites.TrainLuggageSprite;
import com.watabou.noosa.audio.Sample;

//10층 3호차의 미끄러지는 짐. 스스로 행동하지 않으며, 공격해서 부술 수 있다.
//급가속 때 TrainBossLevel이 직접 왼쪽으로 미끄러뜨린다.
public class TrainLuggage extends Mob {

	{
		spriteClass = TrainLuggageSprite.class;

		HP = HT = 12;
		defenseSkill = 0;

		EXP = 0;
		maxLvl = -2;

		state = PASSIVE;

		properties.add(Property.INORGANIC);
		properties.add(Property.IMMOVABLE);
		properties.add(Property.STATIC);
	}

	@Override
	protected boolean act() {
		//스스로는 아무것도 하지 않는다
		alerted = false;
		enemySeen = false;
		spend(TICK);
		return true;
	}

	@Override
	public void beckon(int cell) {
		//소리에 반응하지 않는다
	}

	@Override
	public void aggro(Char ch) {
		//누구도 노리지 않는다
	}

	@Override
	public int drRoll() {
		return 0;
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		if (Dungeon.level.heroFOV[pos]) {
			CellEmitter.get(pos).burst(Speck.factory(Speck.WOOL), 6);
			Sample.INSTANCE.play(Assets.Sounds.HIT_CRUSH, 0.8f, 1.2f);
		}
	}

	//경로 끝 벽에 부딪혀 부서질 때: 경험치나 처치 기록 없이 사라진다
	public void crash() {
		if (Dungeon.level.heroFOV[pos]) {
			CellEmitter.get(pos).burst(Speck.factory(Speck.WOOL), 6);
		}
		destroy();
		if (sprite != null) sprite.killAndErase();
	}
}
