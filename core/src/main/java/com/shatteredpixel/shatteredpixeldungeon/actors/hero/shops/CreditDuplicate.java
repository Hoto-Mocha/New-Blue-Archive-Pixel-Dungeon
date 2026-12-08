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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.yuzu.VIPMembership;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;

public class CreditDuplicate extends YuzuShopContent {
    public static final CreditDuplicate INSTANCE = new CreditDuplicate();

    @Override
    public int icon() {
        return HeroIcon.SHOP_13;
    }

    @Override
    public void onSelect(Hero hero) {
        if (hero.buff(VIPMembership.VIPBuff.class) == null) return;
        int turnsRemain = (int)hero.buff(VIPMembership.VIPBuff.class).visualcooldown();
        new Gold(turnsRemain*50*(1+hero.pointsInTalent(Talent.YUZU_ARMOR3_3))).doPickUp(hero, hero.pos);
        hero.buff(VIPMembership.VIPBuff.class).detach();
    }

    @Override
    public int creditUse(Hero hero) {
        return 0;
    }

    @Override
    public boolean hideWindow() {
        return true;
    }

    @Override
    public String desc() {
        int turnsRemain = 1;
        if (Dungeon.hero.buff(VIPMembership.VIPBuff.class) != null) turnsRemain = (int)Dungeon.hero.buff(VIPMembership.VIPBuff.class).visualcooldown();
        return Messages.get(this, "desc", turnsRemain*50*(1+Dungeon.hero.pointsInTalent(Talent.YUZU_ARMOR3_3))) + "\n\n" + Messages.get(this, "credit_cost", creditUse(Dungeon.hero));
    }

    @Override
    public boolean canSelect(Hero hero) {
        return super.canSelect(hero) && hero.buff(VIPMembership.VIPBuff.class) != null;
    }
}
