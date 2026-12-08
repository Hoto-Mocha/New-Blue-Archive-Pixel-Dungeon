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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.AR;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SpecialGun;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class TacticalTherapy extends AR implements SpecialGun {
    {
        image = ItemSpriteSheet.TACTICAL_THERAPY;
        tier = 4;
    }

    @Override
    public Bullet knockBullet() {
        return new TacticalTherapyBullet();
    }

    public class TacticalTherapyBullet extends ARBullet {
        @Override
        public int proc(Char attacker, Char defender, int damage) {
            int dmg = super.proc(attacker, defender, damage);
            if (defender.alignment == Char.Alignment.ALLY) {
                defender.heal(Math.round(dmg*0.3f));
                return 0;
            }
            return dmg;
        }
    }

    public static class Recipe extends SpecialGun.BaseRecipe {

        @Override
        public Class<? extends Gun> ingredients() {
            return AR.class;
        }

        @Override
        public Class<? extends Gun> result() {
            return TacticalTherapy.class;
        }
    }
}
