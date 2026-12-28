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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.console.fantasy;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PitfallParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.PitfallTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.BArray;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

public class BlackHole extends FantasyConsoleContent {
    public static final BlackHole INSTANCE = new BlackHole();

    @Override
    public int icon() {
        return HeroIcon.FANTASY_BLACKHOLE;
    }

    @Override
    public boolean execute(Hero hero, int cell) {
        if (cell == hero.pos) {
            GLog.i( Messages.get(Wand.class, "self_target") );
            return false;
        }
        hero.busy();
        hero.sprite.zap(cell);

        if (isEnhanced(hero)) {
            Buff.affect(hero, Levitation.class, 2f);
        }

        PitfallTrap.DelayedPit p = Buff.append(Dungeon.hero, PitfallTrap.DelayedPit.class, 1);
        p.depth = Dungeon.depth;
        p.branch = Dungeon.branch;

        ArrayList<Integer> positions = new ArrayList<>();
        PathFinder.buildDistanceMap( cell, BArray.and( BArray.not(Dungeon.level.solid, null), Dungeon.level.passable, null ), 3 );
        for (int i = 0; i < PathFinder.distance.length; i++) {
            if (PathFinder.distance[i] < Integer.MAX_VALUE) {
                CellEmitter.floor(i).burst(PitfallParticle.FACTORY4, 8);
                positions.add(i);
            }
        }
        p.setPositions(positions);
        Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
        Sample.INSTANCE.play(Assets.Sounds.MISS);

        hero.spendAndNext(1f);

        return true;
    }

    @Override
    public int countUse() {
        return 10;
    }

    @Override
    public boolean canSelect(Hero hero) {
    return super.canSelect(hero) && Dungeon.depth % 5 != 0 && Dungeon.depth != 26 && Dungeon.branch != 0;
    }
}
