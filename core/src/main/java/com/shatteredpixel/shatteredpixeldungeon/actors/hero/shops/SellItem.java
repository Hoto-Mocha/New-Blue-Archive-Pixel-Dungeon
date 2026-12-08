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
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;

public class SellItem extends YuzuShopContent {
    public static SellItem INSTANCE = new SellItem();

    @Override
    public int icon() {
        return HeroIcon.SHOP_3;
    }

    @Override
    public void onSelect(Hero hero) {
        Heap heap = getHeap(hero);
        if (heap == null) return;
        sellItem(hero, heap);
    }

    public void sellItem(Hero hero, Heap heap) {
        int totalValue = 0;
        if (heap.type != Heap.Type.HEAP) {
            return;
        } else {
            for (Item item : heap.items.toArray( new Item[0] )) {

                //doesn't sell unique items and items cannot sell
                if (item.unique || item.value() <= 0){
                    continue;
                }

                totalValue += item.value();
                heap.items.remove( item );
            }

            if (heap.isEmpty()){
                heap.destroy();
            } else if (heap.sprite != null) {
                heap.sprite.view(heap).place( heap.pos );
            }
        }

        new Gold(totalValue).doPickUp(hero, hero.pos);
    }

    public int checkValue(Heap heap) {
        int totalValue = 0;
        for (Item item : heap.items.toArray( new Item[0] )) {
            //doesn't count unique items and items cannot sell
            if (item.unique || item.value() <= 0){
                continue;
            }
            totalValue += item.value();
        }
        return totalValue;
    }

    @Override
    public int creditUse(Hero hero) {
        return 100;
    }

    @Override
    public boolean canSelect(Hero hero) {
        Heap heap = getHeap(hero);
        return super.canSelect(hero) && heap != null && heap.type == Heap.Type.HEAP && checkValue(heap) > 0;
    }

    public Heap getHeap(Hero hero) {
        return Dungeon.level.heaps.get(hero.pos);
    }

    public String desc(){
        if (canSelect(Dungeon.hero)) {
            return Messages.get(this, "desc_value", checkValue(getHeap(Dungeon.hero))) + "\n\n" + Messages.get(this, "credit_cost", creditUse(Dungeon.hero));
        } else {
            return Messages.get(this, "desc") + "\n\n" + Messages.get(this, "credit_cost", creditUse(Dungeon.hero));
        }
    }
}
