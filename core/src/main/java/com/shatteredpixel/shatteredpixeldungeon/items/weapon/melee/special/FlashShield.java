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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.special;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlashShieldBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class FlashShield extends MeleeWeapon {

    {
        image = ItemSpriteSheet.FLASH_SHIELD;

        tier = 1;
        unique = true;
        bones = false;
    }

    @Override
    public int min(int lvl) {
        return  tier() +  //base
                lvl;    //level scaling
    }

    @Override
    public int max(int lvl) {
        return  4*(tier()+1) +    //base
                lvl*(tier()+1);   //level scaling
    }

    @Override
    public String statsInfo() {
        if (isIdentified()){
            return Messages.get(this, "stats_desc", DRMax(), 20, -2, tier());
        } else {
            return Messages.get(this, "typical_stats_desc", DRMax(0), 20, -2, tier());
        }
    }

    @Override
    public int tier() {
        if (Dungeon.hero != null) return (int) Math.ceil(Dungeon.hero.lvl/6f);
        else return super.tier();
    }



    @Override
    public int defenseFactor( Char owner ) {
        return DRMax();
    }

    public int DRMax(){
        return DRMax(buffedLvl());
    }

    //6 extra defence, plus 2 per level
    public int DRMax(int lvl){
        return tier()*lvl+1;
    }

    public static float bulletAccuracyFactor(Hero hero) {
        FlashShield shield = hero.belongings.getItem(FlashShield.class);
        if (shield != null && shield.isEquipped(hero)) return 1.2f;
        else return 1f;
    }

    public static int gunSTRFactor(Hero hero) {
        FlashShield shield = hero.belongings.getItem(FlashShield.class);
        if (shield != null && shield.isEquipped(hero)) return -2;
        else return 0;
    }

    @Override
    public boolean doEquip(Hero hero) {
        boolean result = super.doEquip(hero);
        if (hero.subClass == HeroSubClass.SHIELD_DEPLOY) {
            Buff.affect(hero, FlashShieldBuff.class).checkShield(hero);
        }
        return result;
    }

    @Override
    public boolean doUnequip(Hero hero, boolean collect, boolean single) {
        boolean result = super.doUnequip(hero, collect, single);
        if (hero.subClass == HeroSubClass.SHIELD_DEPLOY) {
            Buff.affect(hero, FlashShieldBuff.class).checkShield(hero);
        }
        return result;
    }
}
