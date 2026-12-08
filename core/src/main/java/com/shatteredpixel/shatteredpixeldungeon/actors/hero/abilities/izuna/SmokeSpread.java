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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.izuna;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.SmokeScreen;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.GreaterHaste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;

public class SmokeSpread extends ArmorAbility {
    {
        baseChargeUse = 25f;
    }

    @Override
    public int icon() {
        return HeroIcon.IZUNA_1;
    }

    @Override
    protected void activate(ClassArmor armor, Hero hero, Integer target) {
        hero.busy();
        Sample.INSTANCE.play( Assets.Sounds.GAS );
        int centerVolume = 180+45*hero.pointsInTalent(Talent.IZUNA_ARMOR1_2);
        for (int i : PathFinder.NEIGHBOURS8){
            if (!Dungeon.level.solid[hero.pos+i]){
                GameScene.add( Blob.seed( hero.pos+i, 180+45*hero.pointsInTalent(Talent.IZUNA_ARMOR1_2), SmokeScreen.class ) );
            } else {
                centerVolume += 180+45*hero.pointsInTalent(Talent.IZUNA_ARMOR1_2);
            }
        }

        GameScene.add( Blob.seed( hero.pos, centerVolume, SmokeScreen.class ) );

        if (hero.hasTalent(Talent.IZUNA_ARMOR1_1)) {
            Buff.affect(hero, Haste.class, hero.pointsInTalent(Talent.IZUNA_ARMOR1_1));
            Buff.affect(hero, GreaterHaste.class).set(1+hero.pointsInTalent(Talent.IZUNA_ARMOR1_1));
        }

        if (hero.hasTalent(Talent.IZUNA_ARMOR1_3)) {
            for (int i : PathFinder.NEIGHBOURS8){
                int cell = hero.pos + i;
                Char ch = Actor.findChar(cell);
                if (ch != null && ch.alignment == Char.Alignment.ENEMY && !ch.flying) {
                    Buff.affect(ch, Roots.class, 2*hero.pointsInTalent(Talent.IZUNA_ARMOR1_3));
                    if (Dungeon.level.heroFOV[cell]) {
                        CellEmitter.bottom(cell).start(EarthParticle.FACTORY, 0.05f, 8);
                    }
                }
            }
        }

        Invisibility.dispel();
        hero.sprite.operate(hero.pos);
        hero.spendAndNext(1f);

        armor.charge -= chargeUse( hero );
        armor.updateQuickslot();
    }

    @Override
    public Talent[] talents() {
        return new Talent[]{Talent.IZUNA_ARMOR1_1, Talent.IZUNA_ARMOR1_2, Talent.IZUNA_ARMOR1_3, Talent.HEROIC_ENERGY};
    }
}
