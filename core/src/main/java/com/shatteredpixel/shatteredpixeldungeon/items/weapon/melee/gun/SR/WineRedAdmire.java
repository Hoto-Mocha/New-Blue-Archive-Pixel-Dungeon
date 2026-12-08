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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SR;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SpecialGun;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class WineRedAdmire extends SR implements SpecialGun {
    {
        tier = 5;
        image = ItemSpriteSheet.WINE_RED_ADMIRE;
    }

    public float explosionChance(int lvl) {
        return (2f+lvl)/(20f+lvl);
    }

    @Override
    protected int baseBulletMin(int lvl) {
        return (tier() - 1 + lvl)*2;
    }

    @Override
    public int baseBulletMax(int lvl) {
        return  5 * (tier()+1) +
                lvl * (tier()+1); //4티어 성능
    }

    @Override
    public Bullet knockBullet() {
        return new WineRedAdmireBullet();
    }

    public class WineRedAdmireBullet extends SRBullet {
        @Override
        public void shoot(int cell, boolean useRound) {
            super.shoot(cell, useRound);

            if (Dungeon.level.distance(Dungeon.hero.pos, cell) > 2 && Random.Float() < explosionChance(buffedLvl())) {
                for (int i : PathFinder.NEIGHBOURS4) {
                    int c = cell+i;
                    if (!Dungeon.level.solid[c] || Dungeon.level.passable[c]) new WineRedAdmireBomb().explode(c);
                }
            }
        }
    }

    public static class WineRedAdmireBomb extends Bomb.ConjuredBomb {

        {
            maxDamage = 8 + 2*Dungeon.scalingDepth();
        }

        @Override
        public boolean destroyItem() {
            return false;
        }
    }

    public static class Recipe extends SpecialGun.BaseRecipe {

        @Override
        public Class<? extends Gun> ingredients() {
            return SR.class;
        }

        @Override
        public Class<? extends Gun> result() {
            return WineRedAdmire.class;
        }
    }
}
