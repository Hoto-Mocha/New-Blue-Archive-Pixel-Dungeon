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
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.utils.Random;

public class RandomEquipment extends YuzuShopContent {
    public static RandomEquipment INSTANCE = new RandomEquipment();

    @Override
    public int icon() {
        return HeroIcon.SHOP_2;
    }

    @Override
    public void onSelect(Hero hero) {
        Item prize = prize();
        if (Random.Float() < 0.05f*hero.pointsInTalent(Talent.YUZU_T3_1)) {
            prize.upgrade(1);
        }
        prize.cursedKnown = true;
        Dungeon.level.drop(prize, hero.pos).sprite.drop();
        if (prize.level() >= 3) {
            showFlareForBonusDrop(hero.sprite, 6);
        } else if (prize.level() >= 2) {
            showFlareForBonusDrop(hero.sprite, 5);
        } else if (prize.level() >= 1) {
            showFlareForBonusDrop(hero.sprite, 4);
        } else {
            showFlareForBonusDrop(hero.sprite, 3);
        }

    }

    public Item prize() {
        switch (Random.Int(2)) {
            case 0: default:
                Weapon w = Generator.randomWeapon(Dungeon.depth/5, true);
                if (w.hasCurseEnchant()) w.enchant(null);
                return w;
            case 1:
                Armor a = Generator.randomArmor(Dungeon.depth/5, true);
                if (a.hasCurseGlyph()) a.inscribe(null);
                return a;
        }
    }

    @Override
    public int creditUse(Hero hero) {
        return 500 * inflationParameter();
    }
}
