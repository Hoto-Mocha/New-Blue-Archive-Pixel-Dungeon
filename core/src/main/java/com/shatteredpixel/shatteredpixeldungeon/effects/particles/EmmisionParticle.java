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

package com.shatteredpixel.shatteredpixeldungeon.effects.particles;

import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.Emitter.Factory;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

public class EmmisionParticle extends PixelParticle {

	public static final Factory FACTORY = new Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((EmmisionParticle)emitter.recycle( EmmisionParticle.class )).reset( x, y );
		}
	};

	public EmmisionParticle() {
		super();
		
		color( 0xD5D5D5 );
	}
	
	public void reset( float x, float y ) {
		revive();
		
		this.x = x;
		this.y = y-5;

		size = 0;
		left = lifespan = Random.Float( 1f, 1.2f );
		speed.set( Random.Float(-2, 2), Random.Float(-4, -6) );
		acc.set(0, -8);
	}
	
	@Override
	public void update() {
		super.update();
        am = left / lifespan;
		size( 8 * (1 - left / lifespan) );
	}
}