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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CrossNecklace;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class BlessOfLight extends MariMiracle {
    public static BlessOfLight INSTANCE = new BlessOfLight();

    @Override
    public int icon() {
        return HeroIcon.BLESS_OF_LIGHT;
    }

    @Override
    public float chargeUse(Hero hero) {
        return 3;
    }

    @Override
    public boolean canCast(Hero hero) {
        return super.canCast(hero)
                && hero.hasTalent(Talent.MARI_ARMOR1_2)
                && hero.buff(LightBullet.LightMagazine.class) != null
                && hero.buff(BlessOfLightBuff.class) == null;
    }

    @Override
    public void onCast(CrossNecklace cross, Hero hero) {
        hero.busy();
        hero.sprite.operate(hero.pos, new Callback() {
            @Override
            public void call() {
                hero.sprite.idle();
                hero.next();
            }
        });
        Sample.INSTANCE.play(Assets.Sounds.READ);
        Buff.affect(hero, BlessOfLightBuff.class);
        onMiracleCast(cross, hero);
    }

    public static class BlessOfLightBuff extends Buff {
        @Override
        public boolean act() {
            if (target.buff(LightBullet.LightMagazine.class) == null) detach();
            return super.act();
        }

        public void proc(Hero hero, Char ch, int damage) {
            if (ch != null) {
                hero.heal(Math.round(0.1f*hero.pointsInTalent(Talent.MARI_ARMOR1_2)*damage));
                ch.sprite.emitter().start( ShadowParticle.UP, 0.05f, 10 );
            }
        }
    }
}
