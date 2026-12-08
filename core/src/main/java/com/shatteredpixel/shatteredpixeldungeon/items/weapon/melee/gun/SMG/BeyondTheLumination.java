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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SMG;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CounterBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SpecialGun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class BeyondTheLumination extends SMG implements SpecialGun {
    public static final int HEAL_COUNT = 30;

    {
        image = ItemSpriteSheet.BEYOND_THE_LUMINATION;
        tier = 4;
        shootingAccuracy = 0.8f;
        adjacentShootingAccuracy = 1.25f;
    }

    @Override
    public int baseBulletMax(int lvl) {
        return 2 * (tier()) +
                Math.round(0.5f * lvl * (tier()-1)); //3티어 성능
    }

    @Override
    public int defenseFactor( Char owner ) {
        return DRMax();
    }

    public int DRMax(){
        return DRMax(buffedLvl());
    }

    public int DRMax(int lvl){
        return 4 + lvl;
    }

    public static void defenseProc(Hero hero, KindOfWeapon weapon, int wepDr) {
        if (weapon instanceof BeyondTheLumination && wepDr > 0) {
            Buff.affect(hero, BeyondTheLumination.DRCount.class).countUp(wepDr);
        }
    }

    public String statsInfo(){
        if (isIdentified()){
            return Messages.get(this, "stats_desc", 4+buffedLvl(), HEAL_COUNT);
        } else {
            return Messages.get(this, "typical_stats_desc", 4, HEAL_COUNT);
        }
    }

    public static class DRCount extends CounterBuff {
        @Override
        public void countUp(float inc) {
            super.countUp(inc);
            if (count() >= HEAL_COUNT) {
                target.heal(1);
                detach();
            }
        }
    }

    public static class Recipe extends BaseRecipe {

        @Override
        public Class<? extends Gun> ingredients() {
            return SMG.class;
        }

        @Override
        public Class<? extends Gun> result() {
            return BeyondTheLumination.class;
        }
    }
}
