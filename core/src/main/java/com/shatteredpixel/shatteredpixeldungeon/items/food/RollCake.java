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

package com.shatteredpixel.shatteredpixeldungeon.items.food;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mika.RollCakeThrow;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;

public class RollCake extends Food {

    {
        image = ItemSpriteSheet.ROLL_CAKE;
        energy = Hunger.HUNGRY/6f; //50 food value

        bones = false;
    }

    @Override
    protected float eatingTime(){
        if (Talent.hasFoodTalent(Dungeon.hero)){
            return 0;
        } else {
            return 1;
        }
    }

    @Override
    protected void satisfy(Hero hero) {
        super.satisfy(hero);
        hero.heal(3);
        if (hero.hasTalent(Talent.MIKA_ARMOR1_3)) {
            Buff.affect(hero, Haste.class, 2*hero.pointsInTalent(Talent.MIKA_ARMOR1_3));
        }
    }

    @Override
    protected void onThrow(int cell) {
        if (Dungeon.hero != null && Dungeon.hero.armorAbility instanceof RollCakeThrow) {
            Char ch = Actor.findChar(cell);
            if (ch != null) {
                affectChar(ch);
            }
        }
        Splash.at(cell, 0x513231, 5);
        Sample.INSTANCE.play(Assets.Sounds.PLANT);
    }

    private void affectChar(Char ch) {
        ch.heal(10);
        Hero hero = Dungeon.hero;
        if (ch.alignment == Char.Alignment.ENEMY) {
            Buff.affect(ch, Slow.class, Slow.DURATION*2);
            if (hero.hasTalent(Talent.MIKA_ARMOR1_1)) {
                Buff.affect(ch, Blindness.class, 2*hero.pointsInTalent(Talent.MIKA_ARMOR1_1));
            }
            if (hero.hasTalent(Talent.MIKA_ARMOR1_2)) {
                Buff.affect(ch, Ooze.class).set(5*hero.pointsInTalent(Talent.MIKA_ARMOR1_2));
            }
        }
        if (hero.hasTalent(Talent.MIKA_ARMOR1_3)) {
            Buff.affect(hero, Haste.class, 2*hero.pointsInTalent(Talent.MIKA_ARMOR1_3));
        }
    }

    @Override
    public int value() {
        return 5 * quantity;
    }
}
