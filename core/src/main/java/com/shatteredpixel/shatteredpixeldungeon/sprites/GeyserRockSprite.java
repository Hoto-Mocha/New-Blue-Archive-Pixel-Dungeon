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

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.Game;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

//임시 스프라이트: 아이템 그림의 바위(지오맨서의 바위)를 쓴다. 활성화되면 덜덜 떨린다
public class GeyserRockSprite extends MobSprite {

	private boolean shaking = false;
	private float shakeTime = 0;

	public GeyserRockSprite() {
		super();

		texture( Assets.Sprites.ITEMS );

		idle = new Animation( 1, true );
		idle.frames( ItemSpriteSheet.film, ItemSpriteSheet.GEO_BOULDER );

		run = idle.clone();
		attack = idle.clone();
		zap = idle.clone();
		die = idle.clone();

		idle();
	}

	public void activate(){
		shaking = true;
	}

	@Override
	public void update() {
		super.update();
		if (shaking && ch != null && visible && !isMoving){
			shakeTime -= Game.elapsed;
			if (shakeTime <= 0){
				shakeTime = 0.05f;
				PointF base = worldToCamera(ch.pos);
				x = base.x + Random.Float(-1f, 1f);
			}
		}
	}
}
