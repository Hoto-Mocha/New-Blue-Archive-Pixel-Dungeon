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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Viscosity;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CrossNecklace;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;

public class HealingTouch extends TargetedMariMiracle {
    public static HealingTouch INSTANCE = new HealingTouch();

    @Override
    public int icon() {
        return HeroIcon.HEALING_TOUCH;
    }

    @Override
    public boolean canCast(Hero hero) {
        return super.canCast(hero) && hero.subClass == HeroSubClass.SYMBOL_OF_PEACE;
    }

    @Override
    protected void onTargetSelected(CrossNecklace cross, Hero hero, Integer target) {
        if (target == null) return;

        if (!Dungeon.level.heroFOV[target]) {
            hero.yellW("fov");
            return;
        }

        Char ch = Actor.findChar(target);

        if (ch == null) {
            hero.yellW("no_target");
            return;
        }

        hero.busy();
        hero.sprite.operate(target);
        Sample.INSTANCE.play(Assets.Sounds.READ);
        int HPLost = ch.HT - ch.HP;
        if (HPLost > 0){
            ch.heal(HPLost);
            NeutralDeferedDamage deferred = Buff.affect( ch, NeutralDeferedDamage.class );
            deferred.extend( HPLost );

            ch.sprite.showStatus( CharSprite.WARNING, Messages.get(Viscosity.class, "deferred", HPLost) );

            if (Dungeon.level.heroFOV[target]) {
                CellEmitter.get( target ).burst( Speck.factory( Speck.LIGHT ), 4 );
            }
        }
        if (ch != hero) {
            Buff.affect(hero, Barrier.class).setShield(HPLost);
        }
        hero.spendAndNext(Actor.TICK);
        onMiracleCast(cross, hero);
    }

    public static class NeutralDeferedDamage extends Viscosity.DeferedDamage {
        {
            type = buffType.NEUTRAL; //cannot be removed by cleansing effect
        }
    }
}
