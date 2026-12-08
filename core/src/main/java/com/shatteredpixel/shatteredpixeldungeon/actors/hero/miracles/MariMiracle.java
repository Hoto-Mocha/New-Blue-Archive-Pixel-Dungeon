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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.miracles;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CrossNecklace;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;

import java.util.ArrayList;
import java.util.HashSet;

public abstract class MariMiracle {

    public static final HashSet<Class> MIRACLE_DAMAGE = new HashSet<>();
    static {
        MIRACLE_DAMAGE.add( PunishmentThunder.class );
        MIRACLE_DAMAGE.add( LightBullet.class );
        MIRACLE_DAMAGE.add( SilverBullet.class );
        MIRACLE_DAMAGE.add( HolyBullet.class );
        MIRACLE_DAMAGE.add( ThunderLance.class );
        MIRACLE_DAMAGE.add( Baptize.class );
    }

    public abstract void onCast(CrossNecklace cross, Hero hero);

    public float chargeUse( Hero hero ){
        return 1;
    }

    public boolean canCast( Hero hero ){
        return true;
    }

    public String name(){
        return Messages.get(this, "name");
    }

    public String shortDesc(){
        return Messages.get(this, "short_desc") + " " + Messages.get(this, "charge_cost", (int)chargeUse(Dungeon.hero));
    }

    public String desc(){
        return Messages.get(this, "desc") + "\n\n" + Messages.get(this, "charge_cost", (int)chargeUse(Dungeon.hero));
    }

    public boolean usesTargeting(){
        return false;
    }

    public int targetingFlags(){
        return -1; //-1 for no targeting
    }

    public int icon(){
        return HeroIcon.NONE;
    }

    public void onMiracleCast(CrossNecklace cross, Hero hero){
        Invisibility.dispel();

        if (hero.hasTalent(Talent.MARI_T1_1) && hero.buff(Talent.BlessOfPlentyTracker.class) != null){
            int amount = 1 + 2*hero.pointsInTalent(Talent.MARI_T1_1);
            Buff.affect(hero, Barrier.class).setShield(amount);
            hero.buff(Talent.BlessOfPlentyTracker.class).detach();
        }

        cross.spendCharge(chargeUse(hero));
        Talent.onArtifactUsed(hero);
    }

    public static Gun getEquippedGun(Hero hero) {
        if (!(hero.belongings.weapon instanceof Gun)) {
            return null;
        } else {
            return (Gun) hero.belongings.weapon;
        }
    }

    public static ArrayList<MariMiracle> getMiracleList(Hero mari, int tier){
        ArrayList<MariMiracle> miracles = new ArrayList<>();

        if (tier == 1) {
            miracles.add(LightBullet.INSTANCE);
            miracles.add(Protection.INSTANCE);
            miracles.add(Pray.INSTANCE);

            if (mari.hasTalent(Talent.MARI_T1_2)) {
                miracles.add(UnholyDetection.INSTANCE);
            }

        } else if (tier == 2) {
            if (mari.hasTalent(Talent.MARI_T2_3)) {
                miracles.add(SilverBullet.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_T2_4)) {
                miracles.add(MindBind.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_T2_5)) {
                miracles.add(BlessOfCharity.INSTANCE);
            }

        } else if (tier == 3){
            if (mari.hasTalent(Talent.MARI_T3_1)) {
                miracles.add(Purification.INSTANCE);
            }
            if (mari.subClass == HeroSubClass.DEVOUT_PRAYER) {
                miracles.add(HolyBullet.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_EX1_1)) {
                miracles.add(HolyBlast.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_EX1_2)) {
                miracles.add(ThunderLance.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_EX1_3)) {
                miracles.add(HolyMantle.INSTANCE);
            }
            if (mari.subClass == HeroSubClass.SYMBOL_OF_PEACE) {
                miracles.add(HealingTouch.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_EX2_1)) {
                miracles.add(Baptize.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_EX2_2)) {
                miracles.add(Salvation.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_EX2_3)) {
                miracles.add(Repent.INSTANCE);
            }

        } else if (tier == 4){
            if (mari.hasTalent(Talent.MARI_ARMOR1_1)) {
                miracles.add(Flash.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_ARMOR1_2)) {
                miracles.add(BlessOfLight.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_ARMOR1_3)) {
                miracles.add(PunishmentBullet.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_ARMOR2_1)) {
                miracles.add(HolyBody.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_ARMOR2_2)) {
                miracles.add(HolyMind.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_ARMOR2_3)) {
                miracles.add(HolySoul.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_ARMOR3_1)) {
                miracles.add(Encore.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_ARMOR3_2)) {
                miracles.add(CharityKiss.INSTANCE);
            }
            if (mari.hasTalent(Talent.MARI_ARMOR3_3)) {
                miracles.add(HeartOverflow.INSTANCE);
            }


        }

        return miracles;
    }

    public static ArrayList<MariMiracle> getAllMiracles() {
        ArrayList<MariMiracle> miracles = new ArrayList<>();
        miracles.add(LightBullet.INSTANCE);
        miracles.add(Protection.INSTANCE);
        miracles.add(Pray.INSTANCE);
        miracles.add(UnholyDetection.INSTANCE);
        miracles.add(SilverBullet.INSTANCE);
        miracles.add(MindBind.INSTANCE);
        miracles.add(BlessOfCharity.INSTANCE);
        miracles.add(Purification.INSTANCE);
        miracles.add(HolyBullet.INSTANCE);
        miracles.add(HolyBlast.INSTANCE);
        miracles.add(ThunderLance.INSTANCE);
        miracles.add(HolyMantle.INSTANCE);
        miracles.add(HealingTouch.INSTANCE);
        miracles.add(Baptize.INSTANCE);
        miracles.add(Salvation.INSTANCE);
        miracles.add(Repent.INSTANCE);
        miracles.add(Flash.INSTANCE);
        miracles.add(BlessOfLight.INSTANCE);
        miracles.add(PunishmentBullet.INSTANCE);
        miracles.add(HolyBody.INSTANCE);
        miracles.add(HolyMind.INSTANCE);
        miracles.add(HolySoul.INSTANCE);
        miracles.add(Encore.INSTANCE);
        miracles.add(CharityKiss.INSTANCE);
        miracles.add(HeartOverflow.INSTANCE);

        return miracles;
    }

    //this is in the miracle class, but it is used for Mari's passive ability
    public static class PunishmentThunder {

        public static int thunderDamage(Hero hero) {

            int damage = (int)Math.ceil(hero.lvl/5f);

            if (hero.buff(Protection.ProtectionBuff.class) != null) {
                damage += hero.buff(Protection.ProtectionBuff.class).thunderDamageBonus(hero);

                if (hero.subClass == HeroSubClass.DEVOUT_PRAYER) {
                    Gun gun = getEquippedGun(hero);
                    if (gun != null) {
                        Buff.affect(hero, LightBullet.LightMagazine.class).stack(gun, 1);
                    }
                }
            }

            return damage;
        }
    }

}
