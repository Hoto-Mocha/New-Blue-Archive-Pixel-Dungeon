package com.shatteredpixel.shatteredpixeldungeon.items.giftbox;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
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
        if (!prize.collect()) Dungeon.level.drop(prize, hero.pos).sprite.drop();

        detach(hero.belongings.backpack);
        hero.sprite.operate(hero.pos);
        hero.spendAndNext(Actor.TICK);
    }
}
