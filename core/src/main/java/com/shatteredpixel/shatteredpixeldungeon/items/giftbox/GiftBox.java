package com.shatteredpixel.shatteredpixeldungeon.items.giftbox;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

import java.util.ArrayList;

public abstract class GiftBox extends Item {

    {
        stackable = true;
        defaultAction = AC_OPEN;
    }

    public static final String AC_OPEN = "OPEN";

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_OPEN);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (action.equals(AC_OPEN)) {
            onUse();
        }
    }

    protected abstract void onUse();

    @Override
    public boolean isIdentified() {
        return true;
    }
}
