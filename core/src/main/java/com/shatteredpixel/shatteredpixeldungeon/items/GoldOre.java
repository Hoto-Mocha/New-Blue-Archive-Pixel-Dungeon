package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class GoldOre extends Item {
    {
        image = ItemSpriteSheet.GOLD_ORE;
        stackable = true;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public int value() {
        return 30 * quantity;
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }
}
