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

package com.shatteredpixel.shatteredpixeldungeon.items.giftbox;

import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

public class RareGiftBox extends GiftBox {
    {
        image = ItemSpriteSheet.GIFT_BOX_RARE;
    }

    @Override
    protected Item prize() {
        Item prize;

        switch (Random.Int(3)) {
            case 0:
                prize = Generator.randomUsingDefaults( Generator.Category.ARMOR );
                if (((Armor)prize).hasCurseGlyph()){
                    ((Armor) prize).inscribe(null);
                }
                break;
            case 1: case 2: default:
                prize = Generator.randomUsingDefaults( Generator.Category.WEAPON );
                if (((Weapon)prize).hasCurseEnchant()){
                    ((Weapon) prize).enchant(null);
                }
                break;
        }

        return prize;
    }
}
