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

package com.shatteredpixel.shatteredpixeldungeon.items.active;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

public class HandGrenade extends Grenade {
    {
        image = ItemSpriteSheet.GRENADE;

        max_amount = 1;
        amount = max_amount;
        dropChance = 0.125f;
    }

    @Override
    public int explodeMinDmg(int lvl) {
        int dmg = super.explodeMinDmg(lvl);
        if (Dungeon.hero != null) {
            if (Dungeon.hero.hasTalent(Talent.MIYAKO_T1_1)) dmg += Dungeon.hero.pointsInTalent(Talent.MIYAKO_T1_1)+1;
        }
        return dmg;
    }

    @Override
    public int explodeMaxDmg(int lvl) {
        int dmg = super.explodeMaxDmg(lvl);
        if (Dungeon.hero != null) {
            if (Dungeon.hero.hasTalent(Talent.MIYAKO_T1_1)) dmg += Dungeon.hero.pointsInTalent(Talent.MIYAKO_T1_1)+1;
        }
        return dmg;
    }

    @Override
    public Grenade.Boomer knockItem(){
        return new HandGrenadeBoomer();
    }

    public class HandGrenadeBoomer extends Boomer {

        {
            image = ItemSpriteSheet.GRENADE;
        }

        //needs to be overridden
        @Override
        protected void activate(int cell) {
            super.activate(cell);
            explode(cell);
        }

        @Override
        public int throwPos(Hero user, int dst) {
            if (Dungeon.level.distance(user.pos, dst) < 4) {
                switch (Dungeon.hero.pointsInTalent(Talent.MIYAKO_T3_1)) {
                    case 1:
                        return new Ballistica( user.pos, dst, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID ).collisionPos;
                    case 2:
                        return new Ballistica( user.pos, dst, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID ).collisionPos;
                    case 3:
                        return new Ballistica( user.pos, dst, Ballistica.STOP_TARGET ).collisionPos;
                    case 0: default:
                        return super.throwPos(user, dst);
                }
            } else {
                return super.throwPos(user, dst);
            }
        }
    }
}
