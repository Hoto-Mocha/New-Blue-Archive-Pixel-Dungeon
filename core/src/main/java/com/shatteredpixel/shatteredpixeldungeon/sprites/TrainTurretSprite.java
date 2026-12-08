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

	//예고한 공격이 실제로 나갈 때 따로 재생하는 애니메이션
	private Animation gun;
	private Animation rocket;

	public TrainTurretSprite() {
		super();

		texture( Assets.Sprites.HIGHLANDER_TURRET );

		shadowWidth = 1f;
		shadowHeight = 1.2f;
		shadowOffset = 0.25f;
		perspectiveRaise = -14/16f;

		TextureFilm frames = new TextureFilm( texture, 49, 59 );

		//0 기본, 1 몸체 내려감, 2 램프 깜빡임, 3 이동, 4~7 기관총, 8~11 로켓 발사, 12~15 사망
		idle = new Animation( 12, true );
		idle.frames( frames, 0, 0, 1, 1, 0, 0, 1, 1, 2, 0, 1, 1 );

		//바퀴는 움직이지 않고 몸체만 흔들린다
		run = new Animation( 8, true );
		run.frames( frames, 0, 3 );

		gun = new Animation( 16, false );
		gun.frames( frames, 4, 5, 6, 7, 4, 5, 6, 7, 0 );

		rocket = new Animation( 11, false );
		rocket.frames( frames, 8, 9, 9, 10, 11, 0 );

		attack = gun.clone();

		zap = rocket.clone();

		die = new Animation( 8, false );
		die.frames( frames, 12, 13, 14, 15 );

		play( idle );
	}

	//포탑은 열차 진행 방향(오른쪽)만 바라본다. 불러올 때의 무작위 방향, 이동, 공격 방향 모두 무시한다
	@Override
	public void turnTo( int from, int to ) {
		flipHorizontal = false;
	}

	//기관총 사격 (패턴 공격은 공격 동작과 무관하게 재생한다)
	public void fireGun(){
		if (curAnim == die) return;
		play( gun );
	}

	//로켓 발사
	public void fireRocket(){
		if (curAnim == die) return;
		play( rocket );
	}

	@Override
	public void onComplete( Animation anim ) {
		if (anim == gun || anim == rocket){
			idle();
			return;
		}
		super.onComplete( anim );
	}
}
