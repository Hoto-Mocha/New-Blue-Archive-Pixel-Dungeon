package com.shatteredpixel.shatteredpixeldungeon.items.giftbox;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;

public class UniqueGiftBox extends GiftBox {
    {
        image = ItemSpriteSheet.GIFT_BOX_UNIQUE;
    }

    @Override
    protected void onUse() {
        curUser = Dungeon.hero;
        Hero hero = curUser;

        Item prize;

        switch (Random.Int(3)) {
            case 0:
                prize = Generator.randomUsingDefaults( Generator.Category.WAND );
                break;
            case 1:
                prize = Generator.randomUsingDefaults( Generator.Category.ARTIFACT );
                break;
            case 2: default:
                prize = Generator.randomUsingDefaults( Generator.Category.RING );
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
