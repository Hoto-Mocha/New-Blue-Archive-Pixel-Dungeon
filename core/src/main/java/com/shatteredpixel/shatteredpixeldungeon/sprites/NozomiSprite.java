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

//TODO 임시 스프라이트: 히카리와 같은 텐구 텍스처에 붉은 색조를 입혀 구분한다.
public class NozomiSprite extends HikariSprite {

	public NozomiSprite() {
		super();
		tintNozomi();
	}

	private void tintNozomi(){
		tint(1, 0.3f, 0.2f, 0.35f);
	}

	@Override
	public void resetColor() {
		super.resetColor();
		tintNozomi();
	}
}
