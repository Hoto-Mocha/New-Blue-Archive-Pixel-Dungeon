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

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;

public class TrainTurretSprite extends MobSprite {

	public TrainTurretSprite() {
		super();

		texture( Assets.Sprites.HIGHLANDER_TURRET );

		shadowWidth = 1f;
		shadowHeight = 1.2f;
		shadowOffset = 0.25f;
		perspectiveRaise = -14/16f;

		TextureFilm frames = new TextureFilm( texture, 49, 59 );

		//0 기본, 1 몸체 내려감, 2 램프 깜빡임, 3·4 이동, 5~7 공격, 8~11 사망
		idle = new Animation( 4, true );
		idle.frames( frames, 0, 0, 1, 1, 0, 0, 1, 1, 2, 0, 1, 1 );

		run = new Animation( 8, true );
		run.frames( frames, 0, 3, 0, 4 );

		attack = new Animation( 12, false );
		attack.frames( frames, 5, 6, 7, 0 );

		zap = attack.clone();

		die = new Animation( 8, false );
		die.frames( frames, 8, 9, 10, 11 );

		play( idle );
	}
}
