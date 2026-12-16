package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class GoldOre extends Item {
    {
        image = ItemSpriteSheet.GOLD_ORE;
        stackable = true;
    }

    @Override
    public int value() {
        return 250;
    }
}
