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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.quick;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.NinjaCape;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class AssassinsKunai extends QuickWeapon {
    {
        tier = 1;
        image = ItemSpriteSheet.ASSASSIN_KUNAI;
        hitSound = Assets.Sounds.HIT_STAB;

        bones = false;
        unique = true;
    }

    public float assassinationMin(int lvl) {
        return augment.damageFactor((6 + lvl)/(20f + lvl));
    }

    public float assassinationMax(int lvl) {
        return augment.damageFactor((4 + lvl)/(8f + lvl));
    }


    public int assassinationMin(Mob enemy, int lvl) {
        int dmg = Math.round(enemy.HT*assassinationMin(lvl));
        if (Char.hasProp(enemy, Char.Property.BOSS) || Char.hasProp(enemy, Char.Property.MINIBOSS)) {
            dmg = dmg/3;
        }
        return dmg;
    }


    public int assassinationMax(Mob enemy, int lvl) {
        int dmg = Math.round(enemy.HT*assassinationMax(lvl));
        if (Char.hasProp(enemy, Char.Property.BOSS) || Char.hasProp(enemy, Char.Property.MINIBOSS)) {
            dmg = dmg/3;
        }
        return dmg;
    }

    @Override
    public int max(int lvl) {
        return  4*(tier+1) +
                lvl*(tier+1);
    }

    @Override
    public int damageRoll(Char owner) {
        if (owner instanceof Hero) {
            Hero hero = (Hero)owner;
            Char enemy = hero.attackTarget();
            if (enemy instanceof Mob && ((Mob) enemy).surprisedBy(hero)) {
                int baseDmg = super.damageRoll(owner);
                int bonusDmg = Hero.heroDamageIntRange(assassinationMin((Mob) enemy, buffedLvl()), assassinationMax((Mob) enemy, buffedLvl()));
                return baseDmg + bonusDmg;
            }
        }
        return super.damageRoll(owner);
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        if (defender instanceof Mob && ((Mob) defender).surprisedBy(attacker)) {
            defender.sprite.emitter().burst( ShadowParticle.UP, 5 );
            if (defender.HP - damage <= 0) {
                NinjaCape cape = Dungeon.hero.belongings.getItem(NinjaCape.class);
                if (cape != null) {
                    cape.directCharge(1);
                    ScrollOfRecharging.charge(Dungeon.hero);
                }
            }
        }
        return super.proc(attacker, defender, damage);
    }

    @Override
    public boolean transmutable() {
        return false;
    }
}
