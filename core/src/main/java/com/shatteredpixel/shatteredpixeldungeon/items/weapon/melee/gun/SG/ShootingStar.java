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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SG;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SpecialGun;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class ShootingStar extends SG implements SpecialGun {
    {
        image = ItemSpriteSheet.SHOOTING_STAR;
        tier = 4;
    }

    @Override
    public int baseBulletMax(int lvl) {
        return  (tier()+2) +
                Math.round(0.5f * lvl * (tier()-1)); //3티어급 성능
    }

    @Override
    public Bullet knockBullet() {
        return new ShootingStarBullet();
    }

    public class ShootingStarBullet extends SGBullet {
        @Override
        public void onShoot(boolean shootAll, boolean useRound) {
            curUser.sprite.centerEmitter().start( Speck.factory( Speck.SCREAM ), 0.3f, 3 );
            for (Mob mob : Dungeon.level.mobs.toArray( new Mob[0] )) {
                mob.beckon( curUser.pos );
            }
            super.onShoot(shootAll, useRound);
        }

        @Override
        public int proc(Char attacker, Char defender, int damage) {
            if (!(defender.isImmune(Amok.class))) {
                Buff.affect(defender, Amok.class, 2f);
            }
            return super.proc(attacker, defender, damage);
        }
    }

    public static class Recipe extends BaseRecipe {

        @Override
        public Class<? extends Gun> ingredients() {
            return SG.class;
        }

        @Override
        public Class<? extends Gun> result() {
            return ShootingStar.class;
        }
    }
}
