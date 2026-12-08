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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mari.MariTrinity;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CrossNecklace;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public abstract class TrinityMiracle extends MariMiracle {
    @Override
    public float chargeUse(Hero hero) {
        return 6;
    }

    @Override
    public boolean canCast(Hero hero) {
        return super.canCast(hero) && hero.buff(MariTrinity.TrinityBuff.class) != null && hero.armorAbility instanceof MariTrinity;
    }

    protected MariTrinity.TrinityBuff getBuff(Hero hero) {
        return hero.buff(MariTrinity.TrinityBuff.class);
    }

    public abstract void castEffect(Hero hero);

    @Override
    public void onCast(CrossNecklace cross, Hero hero) {
        if (getBuff(hero) == null) return;

        hero.busy();
        Sample.INSTANCE.play(Assets.Sounds.READ);
        hero.sprite.operate(hero.pos, new Callback() {
            @Override
            public void call() {
                hero.sprite.idle();
                hero.next();
            }
        });
        castEffect(hero);
        onMiracleCast(cross, hero);
    }
}
