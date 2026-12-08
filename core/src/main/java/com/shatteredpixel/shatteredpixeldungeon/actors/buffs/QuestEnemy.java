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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

public class QuestEnemy extends Buff {

    {
        type = buffType.POSITIVE;
    }

    protected int color = 0xFFFFFF;
    protected int rays = 6;

    @Override
    public int icon() {
        return BuffIndicator.CORRUPT;
    }

    @Override
    public void tintIcon(Image icon) {
        icon.hardlight(color);
    }

    @Override
    public void fx(boolean on) {
        if (on) target.sprite.aura( color, rays );
        else target.sprite.clearAura();
    }

    {
        immunities.add(AllyBuff.class);
    }

    public static void rollForQuest(Mob m){
        if (Dungeon.hero == null || Dungeon.hero.heroClass != HeroClass.YUZU) return;
        if (Dungeon.mobsToQuest <= 0) Dungeon.mobsToQuest = 8;
        if (!m.buffs(ChampionEnemy.class).isEmpty()) return;

        Dungeon.mobsToQuest--;

        if (Dungeon.mobsToQuest <= 0 && Dungeon.hero != null) {
            Buff.affect(m, QuestEnemy.class);
            m.state = m.WANDERING;
        }
    }

    @Override
    public void detach() {
        super.detach();
        Buff.affect(Dungeon.hero, QuestEnemyTracker.class);
        Dungeon.level.drop(new Gold().random(), target.pos).sprite.drop();
    }

    public static class QuestEnemyTracker extends Buff {}

}
