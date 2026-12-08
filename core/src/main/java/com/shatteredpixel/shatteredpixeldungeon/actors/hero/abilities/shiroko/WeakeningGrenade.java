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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.shiroko;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.items.active.Grenade;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class WeakeningGrenade extends ArmorAbility {
    {
        baseChargeUse = 35f;
    }

    @Override
    public int icon() {
        return HeroIcon.SHIROKO_2;
    }

    @Override
    public String targetingPrompt() {
        return Messages.get(this, "prompt");
    }

    @Override
    public int targetedPos(Char user, int dst) {
        return dst;
    }

    @Override
    protected void activate(ClassArmor armor, Hero hero, Integer target) {
        if (target == null) return;

        int dst = new Ballistica( hero.pos, target, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID ).collisionPos;
        if (Actor.findChar(target) instanceof Hero || Actor.findChar(dst) instanceof Hero) {
            GLog.w(Messages.get(this, "cannot_self"));
            return;
        }

        new WeakeningGrenadeItem().knockItem().cast(hero, target);

        Gun gun = null;
        if (hero.belongings.weapon() instanceof Gun) gun = (Gun) hero.belongings.weapon();
        if (gun != null && hero.hasTalent(Talent.SHIROKO_ARMOR2_3)) {
            gun.manualReload(hero.pointsInTalent(Talent.SHIROKO_ARMOR2_3), true);
        }

        //수류탄이 폭발할때 작동하므로 불필요
        //Invisibility.dispel();
        armor.charge -= chargeUse(hero);
        armor.updateQuickslot();
    }

    public static class WeakeningGrenadeItem extends Grenade {

        @Override
        public int explodeMinDmg(int lvl){
            return Math.round((5 + lvl + Dungeon.scalingDepth()) * (1+0.25f*Dungeon.hero.pointsInTalent(Talent.SHIROKO_ARMOR2_1)));
        }

        @Override
        public int explodeMaxDmg(int lvl){
            return Math.round((10 + 2*lvl + Dungeon.scalingDepth()*2) * (1+0.25f*Dungeon.hero.pointsInTalent(Talent.SHIROKO_ARMOR2_1)));
        }

        @Override
        public void effectsOnChar(Char ch) {
            Buff.affect(ch, Weakness.class, Math.round(10f * (1+0.25f*Dungeon.hero.pointsInTalent(Talent.SHIROKO_ARMOR2_1))));

            if (Dungeon.hero.hasTalent(Talent.SHIROKO_ARMOR2_2)) {
                float chance = 0.3f*Dungeon.hero.pointsInTalent(Talent.SHIROKO_ARMOR2_2);
                if (Random.Float() < chance) {
                    GameScene.flash(0x80FFFFFF);
                    Buff.affect(ch, Blindness.class, 5f);
                }
                if (Random.Float() < chance-1) {
                    Buff.affect(ch, Paralysis.class, 5f);
                }
            }
        }

        @Override
        public Boomer knockItem() {
            return new WeakeningGrenadeBoomer();
        }

        public class WeakeningGrenadeBoomer extends Boomer {

            {
                image = ItemSpriteSheet.GRENADE;
            }

            @Override
            protected void activate(int cell) {
                super.activate(cell);
                explode(cell);
            }

            @Override
            public int throwPos(Hero user, int dst) {
                return new Ballistica( user.pos, dst, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID ).collisionPos;
            }

            @Override
            public float castDelay(Char user, int cell) {
                if (Random.Float() < 0.25f*Dungeon.hero.pointsInTalent(Talent.SHIROKO_ARMOR2_3)) {
                    return 0;
                } else {
                    return super.castDelay(user, cell);
                }
            }
        }
    }


    @Override
    public Talent[] talents() {
        return new Talent[]{Talent.SHIROKO_ARMOR2_1, Talent.SHIROKO_ARMOR2_2, Talent.SHIROKO_ARMOR2_3, Talent.HEROIC_ENERGY};
    }
}
