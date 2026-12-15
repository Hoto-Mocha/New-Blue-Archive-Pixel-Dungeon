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
import com.watabou.noosa.TextureFilm;

//임시 스프라이트: 전용 그림이 생기면 texture(...)만 바꾸면 된다 (학생 몹 공통 12x17 프레임 배치)
public class MeguSprite extends MobSprite {

	public MeguSprite() {
		super();

		texture( Assets.Sprites.NIKO );

		TextureFilm film = new TextureFilm( texture, 12, 17 );

		idle = new Animation( 1, true );
		idle.frames( film, 0, 0, 0, 1, 0, 0, 1, 1 );

		run = new Animation( 20, true );
		run.frames( film, 2, 3, 4, 5, 6, 7 );

		die = new Animation( 20, false );
		die.frames( film, 8, 9, 10, 11, 12 );

		attack = new Animation( 15, false );
		attack.frames( film, 13, 14, 15, 0 );

		zap = attack.clone();

		idle();
	}

	//채굴하러 가는 동안(무적)은 주황빛을 띤다. 피격 깜빡임 등으로 색이 초기화돼도 다시 입힌다
	@Override
	public void resetColor() {
		super.resetColor();
		if (ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Megu
				&& ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Megu) ch).isMining()){
			tint(1f, 0.5f, 0.2f, 0.4f);
		} else if (ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Megu
				&& ((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Megu) ch).isOverheated()){
			//과열: 붉게 달아오른다
			tint(1f, 0.15f, 0.1f, 0.45f);
		}
	}

	@Override
	public void link(com.shatteredpixel.shatteredpixeldungeon.actors.Char ch) {
		super.link(ch);
		resetColor();
	}
}
