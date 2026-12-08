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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.MT;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.nonomi.Bipod;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class MT extends Gun {

    {
        max_round = 2;
        round = max_round;
        reload_time = 2f;
        shootingSpeed = 1.5f;
        explode = true;
        quickUse = true;
        ignoreWall = true;
    }

    @Override
    protected int baseBulletMin(int lvl) {
        return super.baseBulletMin(lvl)*2;
    }

    @Override
    public int baseBulletMax(int lvl) {
        return 5 * tier() +
                lvl * tier();
    }

    @Override
    public Bullet knockBullet() {
        return new MTBullet();
    }

    public class MTBullet extends Bullet {
        {
            image = ItemSpriteSheet.GRENADE_RED;
        }

        @Override
        public float delayFactor(Char user) {
            float speed = super.delayFactor(user);

            if (!MT.this.isEquipped(Dungeon.hero)) {
                speed *= 2f;
            }

            return speed;
        }

        @Override
        public float accuracyFactor(Char owner, Char target) {
            float accuracy = super.accuracyFactor(owner, target);
            if (Dungeon.level.heroFOV[target.pos]) {
                accuracy *= 0.1f;
            }
            return accuracy;
        }
    }

}
