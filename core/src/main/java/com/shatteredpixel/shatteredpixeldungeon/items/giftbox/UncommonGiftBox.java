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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class UncommonGiftBox extends GiftBox {
    {
        image = ItemSpriteSheet.GIFT_BOX_UNCOMMON;
    }

    @Override
    protected void onUse() {
        curUser = Dungeon.hero;
        Hero hero = curUser;

        Item prize;

        switch (Random.Int(10)) {
            case 0: case 1: case 2: case 3: default:
                prize = Generator.randomUsingDefaults( Generator.Category.POTION );
                break;
            case 4: case 5: case 6: case 7:
                prize = Generator.randomUsingDefaults( Generator.Category.SCROLL );
                break;
            case 8:
                prize = new PotionOfExperience();
                break;
            case 9:
                prize = new ScrollOfTransmutation();
                break;
        }

        prize.cursedKnown = true;
        prize.cursed = false;
        prize.doPickUp(hero);
        GLog.i( Messages.capitalize(Messages.get(Hero.class, "you_now_have", prize.name())) );

        detach(hero.belongings.backpack);
        hero.sprite.operate(hero.pos);
    }
}
