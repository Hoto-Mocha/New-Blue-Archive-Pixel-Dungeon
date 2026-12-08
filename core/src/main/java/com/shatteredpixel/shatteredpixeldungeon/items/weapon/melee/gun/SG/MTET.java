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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SpecialGun;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

public class MTET extends SG implements SpecialGun { //Multipurpose Tactical Enforcement Tool
    {
        tier = 4;
        image = ItemSpriteSheet.MTET;
    }

    @Override
    protected int baseBulletMin(int lvl) {
        return tier() - 1 + lvl;
    }

    @Override
    public int baseBulletMax(int lvl) {
        return  (tier()+2) +
                Math.round(0.5f * lvl * (tier()-1)); //3티어 성능
    }

    @Override
    public Bullet knockBullet() {
        return new MTETBullet();
    }

    public class MTETBullet extends SGBullet {
        @Override
        public int proc(Char attacker, Char defender, int damage) {
            float procChance = (buffedLvl()+1f)/(buffedLvl()+3f);
            if (Random.Float() < procChance) {

                float powerMulti = Math.max(1f, procChance);

                if (defender.buff(Burning.class) == null){
                    Buff.affect(defender, Burning.class).reignite(defender, 8f);
                    powerMulti -= 1;
                }

                if (powerMulti > 0){
                    int burnDamage = Random.NormalIntRange( 1, 3 + Dungeon.scalingDepth()/4 );
                    burnDamage = Math.round(burnDamage * 0.67f * powerMulti);
                    if (burnDamage > 0) {
                        defender.damage(burnDamage, new Burning());
                    }
                }

                defender.sprite.emitter().burst( FlameParticle.FACTORY, buffedLvl() + 1 );

            }

            return super.proc(attacker, defender, damage);
        }
    }

    public static class Recipe extends SpecialGun.BaseRecipe {

        @Override
        public Class<? extends Gun> ingredients() {
            return SG.class;
        }

        @Override
        public Class<? extends Gun> result() {
            return MTET.class;
        }
    }
}
