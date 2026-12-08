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

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.WondrousResin;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SpecialGun;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

public class Mulligan extends MG implements SpecialGun {
    {
        image = ItemSpriteSheet.MULLIGAN;
        tier = 4;
    }

    @Override
    public Bullet knockBullet() {
        return new MulliganBullet();
    }

    public class MulliganBullet extends MGBullet {
        @Override
        public int proc(Char attacker, Char defender, int damage) {
            if (defender.isAlive()) {
                randomEffect(attacker, defender, buffedLvl());
            }
            return super.proc(attacker, defender, damage);
        }
    }

    public void randomEffect(Char owner, Char enemy, int lvl) {
        Ballistica aim = new Ballistica(owner.pos, enemy.pos, Ballistica.STOP_TARGET);
        boolean positiveOnly = Random.Float() < (1f+lvl)/(3f+lvl);
        if (!positiveOnly) {
            positiveOnly = Random.Float() < WondrousResin.positiveCurseEffectChance();
        }
        CursedWand.randomValidEffect(this, owner, aim, positiveOnly).effect(null, owner, aim, positiveOnly);
    }

    public static class Recipe extends BaseRecipe {

        @Override
        public Class<? extends Gun> ingredients() {
            return MG.class;
        }

        @Override
        public Class<? extends Gun> result() {
            return Mulligan.class;
        }
    }
}
