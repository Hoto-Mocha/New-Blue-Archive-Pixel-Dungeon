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

package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mari.MariTrinity;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Gizmo;

public class RGBBlock extends Gizmo {

	private static final float CYCLE_TIME = 3.0f;
	private final CharSprite target;
	private final MariTrinity.TrinityBuff buff;

	public RGBBlock(CharSprite target, MariTrinity.TrinityBuff buff) {
		this.target = target;
		this.buff = buff;
	}

	@Override
	public void update() {
		super.update();
		if (buff == null || target == null) return;

		float interval = (Game.timeTotal % CYCLE_TIME) / (CYCLE_TIME / 3f);

		float r0 = 1.0f;
		float g0 = buff.red() ? 0.0f : 1.0f;
		float b0 = buff.red() ? 0.0f : 1.0f;

		float r1 = buff.yellow() ? 0.0f : 1.0f;
		float g1 = 1.0f;
		float b1 = buff.yellow() ? 0.0f : 1.0f;

		float r2 = buff.blue() ? 0.0f : 1.0f;
		float g2 = buff.blue() ? 0.0f : 1.0f;
		float b2 = 1.0f;

		float r, g, b;

		if (interval < 1.0f) {
			float t = interval;
			r = r0 + (r1 - r0) * t;
			g = g0 + (g1 - g0) * t;
			b = b0 + (b1 - b0) * t;
		} else if (interval < 2.0f) {
			float t = interval - 1.0f;
			r = r1 + (r2 - r1) * t;
			g = g1 + (g2 - g1) * t;
			b = b1 + (b2 - b1) * t;
		} else {
			float t = interval - 2.0f;
			r = r2 + (r0 - r2) * t;
			g = g2 + (g0 - g2) * t;
			b = b2 + (b0 - b2) * t;
		}

		target.tint(r, g, b, 0.5f);
	}

	public void darken() {
		target.resetColor();
		killAndErase();
	}

	public static RGBBlock lighten(CharSprite sprite, MariTrinity.TrinityBuff buff) {
		RGBBlock glowBlock = new RGBBlock(sprite, buff);
		if (sprite.parent != null) {
			sprite.parent.add(glowBlock);
		}
		return glowBlock;
	}

}
