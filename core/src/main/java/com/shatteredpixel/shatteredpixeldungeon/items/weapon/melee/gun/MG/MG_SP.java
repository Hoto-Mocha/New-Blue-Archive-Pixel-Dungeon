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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.MG;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class MG_SP extends MG {
    {
        image = ItemSpriteSheet.MG_SPECIAL;

        tier = 3;
        bones = false;
        unique = true;
    }

    @Override
    public int tier() {
        return super.tier() + ((Dungeon.hero != null) ? (int)(Dungeon.hero.lvl/20f) : 0);
    }

    @Override
    public int value() {
        return -1;
    }

    @Override
    public int buffedLvl() {
        return super.buffedLvl() + ((Dungeon.hero != null) ? (Math.max(0, Dungeon.hero.pointsInTalent(Talent.NONOMI_T3_1)-1)) : 0);
    }
}
