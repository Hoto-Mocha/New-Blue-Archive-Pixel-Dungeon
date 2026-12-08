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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.nonomi;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Light;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;

public class BlackCard extends ArmorAbility {
    {
        baseChargeUse = 35f;
    }

    @Override
    protected void activate(ClassArmor armor, Hero hero, Integer target) {
        float damagePerGold = 30f - 5f * hero.pointsInTalent(Talent.NONOMI_ARMOR2_1);
        if (Dungeon.gold < damagePerGold) {
            GLog.w(Messages.get(this, "no_gold"));
            return;
        }
        armor.charge -= chargeUse(hero);
        armor.updateQuickslot();
        Invisibility.dispel();
        int damage = (int)(Dungeon.gold/damagePerGold);

        if (hero.hasTalent(Talent.NONOMI_ARMOR2_3)) {
            Buff.affect(hero, Light.class, Math.round(Dungeon.gold/(5f-hero.pointsInTalent(Talent.NONOMI_ARMOR2_3))));
        }

        hero.sprite.showStatusWithIcon( CharSprite.NEGATIVE, Integer.toString(-Dungeon.gold), FloatingText.GOLD );
        Dungeon.gold = 0;

        for (Mob mob : Actor.enemiesInHeroFOV(Dungeon.level)) {
            mob.damage(damage, hero);
            if (hero.hasTalent(Talent.NONOMI_ARMOR2_2) && !mob.isAlive()) {
                new Gold().quantity(20*hero.pointsInTalent(Talent.NONOMI_ARMOR2_2)).doPickUp(hero);
            }
        }

        GameScene.flash( 0x80FFFFFF );

        Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
        Sample.INSTANCE.play(Assets.Sounds.BLAST);

        hero.sprite.operate(hero.pos);
        hero.spendAndNext(1f);
    }

    @Override
    public int icon() {
        return HeroIcon.NONOMI_2;
    }

    @Override
    public Talent[] talents() {
        return new Talent[]{Talent.NONOMI_ARMOR2_1, Talent.NONOMI_ARMOR2_2, Talent.NONOMI_ARMOR2_3, Talent.HEROIC_ENERGY};
    }
}
