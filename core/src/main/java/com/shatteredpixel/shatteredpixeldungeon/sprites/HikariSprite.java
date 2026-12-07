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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

//TODO 임시 스프라이트: 텐구 텍스처를 사용한다. 전용 스프라이트가 준비되면 texture()와 프레임만 바꾸면 된다.
public class HikariSprite extends MobSprite {

	private int cellToAttack;

	public HikariSprite() {
		super();

		texture( Assets.Sprites.TENGU );

		TextureFilm frames = new TextureFilm( texture, 14, 16 );

		idle = new Animation( 2, true );
		idle.frames( frames, 0, 0, 0, 1 );

		run = new Animation( 15, true );
		run.frames( frames, 2, 3, 4, 5 );

		attack = new Animation( 15, false );
		attack.frames( frames, 6, 7, 7, 0 );

		zap = attack.clone();

		die = new Animation( 8, false );
		die.frames( frames, 8, 9, 10, 10, 10, 10, 10, 10 );

		play( idle );
	}

	@Override
	public void attack( int cell ) {
		if (!Dungeon.level.adjacent( cell, ch.pos )) {
			cellToAttack = cell;
			turnTo( ch.pos, cell );
			play( zap );
		} else {
			super.attack( cell );
		}
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == zap) {
			idle();
			Sample.INSTANCE.play( Assets.Sounds.HIT_CRUSH, 1, Random.Float(1.2f, 1.5f) );
			((MissileSprite)parent.recycle( MissileSprite.class )).
					reset( this, cellToAttack, new Shot(), new Callback() {
						@Override
						public void call() {
							ch.onAttackComplete();
						}
					} );
		} else {
			super.onComplete( anim );
		}
	}

	public static class Shot extends Item {
		{
			image = ItemSpriteSheet.SINGLE_BULLET;
		}
	}
}
