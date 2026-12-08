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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.shops;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.QuestEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public class QuestTracker extends YuzuShopContent {
     public static final QuestTracker INSTANCE = new QuestTracker();

    @Override
    public int icon() {
        return HeroIcon.SHOP_5;
    }

    @Override
    public void onSelect(Hero hero) {
        if (findQuestMob().isEmpty()) {
            GLog.w(Messages.get(this, "no_quest"));
            return;
        }

        for (Mob mob : findQuestMob()) {
            Buff.append(hero, TalismanOfForesight.CharAwareness.class, 10).charID = mob.id();
        }
        Dungeon.observe();
        hero.next();
    }

    @Override
    public boolean canSelect(Hero hero) {
        return super.canSelect(hero);
    }

    @Override
    public int creditUse(Hero hero) {
        return 50*inflationParameter();
    }

    @Override
    public boolean hideWindow() {
        return true;
    }

    public ArrayList<Mob> findQuestMob() {
        ArrayList<Mob> questMobs = new ArrayList<>();
        for (Char ch : Actor.chars()) {
            if (ch instanceof Mob && ch.buff(QuestEnemy.class) != null) {
                questMobs.add((Mob) ch);
            }
        }
        return questMobs;
    }
}
