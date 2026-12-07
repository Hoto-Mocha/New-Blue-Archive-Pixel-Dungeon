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
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.noosa.TextureFilm;

//TODO 임시 스프라이트: DM-300 텍스처를 쓴다. 히카리와 노조미가 올라탄 포탑 스프라이트가 준비되면
// texture()와 프레임만 바꾸면 된다.
public class TrainTurretSprite extends MobSprite {

	public TrainTurretSprite() {
		super();

		texture( Assets.Sprites.DM300 );

		TextureFilm frames = new TextureFilm( texture, 25, 22 );

		idle = new Animation( 10, true );
		idle.frames( frames, 0, 1 );

		run = new Animation( 10, true );
		run.frames( frames, 0, 2 );

		attack = new Animation( 15, false );
		attack.frames( frames, 3, 4, 5 );

		zap = attack.clone();

		die = new Animation( 20, false );
		die.frames( frames, 0, 10, 0, 10, 0, 10, 0, 10, 0, 10, 0, 10, 0, 10, 0, 10 );

		play( idle );
	}

	//포탑 기관총 탄환 (MissileSprite용)
	public static class TurretShot extends Item {
		{
			image = ItemSpriteSheet.SINGLE_BULLET;
		}
	}
}
