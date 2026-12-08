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

package com.shatteredpixel.shatteredpixeldungeon.effects.particles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/**
 * 10층 지붕 페이즈의 낭떠러지 바람. 기본 낭떠러지 바람(WindParticle) 대신 쓴다.
 * 열차가 오른쪽으로 달리고 있으므로 바람은 왼쪽으로 빠르게 스쳐 지나가며, 가로로 긴 줄무늬로 보인다.
 */
public class TrainWindParticle extends PixelParticle {

	public static final Emitter.Factory FACTORY = new Emitter.Factory() {
		@Override
		public void emit( Emitter emitter, int index, float x, float y ) {
			((TrainWindParticle)emitter.recycle( TrainWindParticle.class )).reset( x, y );
		}
	};

	private float baseSize;

	public TrainWindParticle() {
		super();
		color( 0xFFFFFF );
	}

	public void reset( float x, float y ) {
		revive();

		this.x = x;
		this.y = y;

		left = lifespan = Random.Float( 0.35f, 0.7f );
		baseSize = Random.Float( 1, 2.5f );
		size( baseSize );

		//왼쪽으로 빠르게, 위아래로는 거의 흔들리지 않는다
		speed.set( -Random.Float( 110, 200 ), Random.Float( -4, 4 ) );
		am = 0;
	}

	@Override
	public void update() {
		super.update();
		float p = left / lifespan;
		am = (p < 0.5f ? p : 1 - p) * 0.9f;
		//빠를수록 가로로 길게 늘어진 줄무늬
		scale.set( baseSize * 5, baseSize * 0.6f );
	}

	public static class Wind extends Emitter {

		private int pos;

		public Wind( int pos ) {
			super();

			this.pos = pos;
			PointF p = DungeonTilemap.tileToWorld( pos );
			pos( p.x, p.y, DungeonTilemap.SIZE, DungeonTilemap.SIZE );

			pour( FACTORY, 1.2f );
		}

		@Override
		public void update() {
			if (visible = (pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos])) {
				super.update();
			}
		}
	}
}
