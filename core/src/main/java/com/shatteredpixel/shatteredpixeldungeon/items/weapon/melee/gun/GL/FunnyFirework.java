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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.GL;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SpecialGun;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class FunnyFirework extends GL implements SpecialGun {

    {
        image = ItemSpriteSheet.FUNNY_FIREWORK;
        tier = 4;
//        selfHarm = false;
    }

    @Override
    public int baseBulletMax(int lvl) {
        return 4 * (tier() + 1) +
                lvl * (tier() + 1);
    }

    @Override
    public Bullet knockBullet(){
        return new FunnyFireworkBullet();
    }

    public class FunnyFireworkBullet extends GLBullet {
        @Override
        public int proc(Char attacker, Char defender, int damage) {
            if (!defender.isImmune(Blindness.class) && defender.isAlive()) {
                Buff.prolong(defender, Blindness.class, 2f);
            }
            return super.proc(attacker, defender, damage);
        }

        @Override
        public void onShoot(boolean shootAll, boolean useRound) {
            super.onShoot(shootAll, useRound);

            if (Dungeon.level.viewDistance < 6 ){
//                GameScene.flash(0x60FFFFFF);
                if (Dungeon.isChallenged(Challenges.DARKNESS)){
                    Buff.prolong( curUser, Light.class, 2f + buffedLvl());
                } else {
                    Buff.prolong( curUser, Light.class, 10f+buffedLvl()*5);
                }
            }
        }
    }

    public static class Recipe extends BaseRecipe {

        @Override
        public Class<? extends Gun> ingredients() {
            return GL.class;
        }

        @Override
        public Class<? extends Gun> result() {
            return FunnyFirework.class;
        }
    }
}
