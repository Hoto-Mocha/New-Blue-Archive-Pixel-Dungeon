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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CrossNecklace;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.Elastic;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

public class HolyBlast extends MariMiracle {
    public static final HolyBlast INSTANCE = new HolyBlast();

    @Override
    public float chargeUse(Hero hero) {
        return 6;
    }

    @Override
    public int icon() {
        return HeroIcon.HOLY_BLAST;
    }

    public String desc(){
        return Messages.get(this, "desc", Dungeon.hero.pointsInTalent(Talent.MARI_EX1_1)) + "\n\n" + Messages.get(this, "charge_cost", (int)chargeUse(Dungeon.hero));
    }

    @Override
    public boolean canCast(Hero hero) {
        return super.canCast(hero) && hero.hasTalent(Talent.MARI_EX1_1) && hero.buff(HolyBlastCooldown.class) == null;
    }

    @Override
    public void onCast(CrossNecklace cross, Hero hero) {
        hero.busy();
        Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
        hero.sprite.operate(hero.pos, new Callback() {
            @Override
            public void call() {
                for (int i : PathFinder.NEIGHBOURS8) {
                    int c = hero.pos + i;
                    Char ch = Actor.findChar(c);
                    if (ch != null && !Char.hasProp(ch, Char.Property.IMMOVABLE)) {
                        Elastic.pushEnemy(hero, ch, null, hero.pointsInTalent(Talent.MARI_EX1_1));
                    }
                }
                Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.6f+0.2f*hero.pointsInTalent(Talent.MARI_EX1_1));
                WandOfBlastWave.BlastWave.blast(hero.pos, hero.pointsInTalent(Talent.MARI_EX1_1)*2, 0xFFFF00);
                hero.spendAndNext(Actor.TICK);
                hero.sprite.idle();
                onMiracleCast(cross, hero);
            }
        });
    }

    @Override
    public void onMiracleCast(CrossNecklace cross, Hero hero) {
        super.onMiracleCast(cross, hero);
        Buff.affect(hero, HolyBlastCooldown.class);
    }

    public static class HolyBlastCooldown extends FlavourBuff {
        public static final float DURATION = 20f;

        @Override
        public int icon() {
            return BuffIndicator.TIME;
        }

        @Override
        public void tintIcon(Image icon) {
            icon.hardlight(0x444444);
        }

        @Override
        public float iconFadePercent() {
            return Math.max(0, visualcooldown()/DURATION);
        }
    }

}
