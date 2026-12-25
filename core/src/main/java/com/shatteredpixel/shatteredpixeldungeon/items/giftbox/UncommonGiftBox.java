package com.shatteredpixel.shatteredpixeldungeon.items.giftbox;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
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

        switch (Random.Int(4)) {
            case 0: default:
                prize = Generator.randomUsingDefaults( Generator.Category.POTION );
                break;
            case 1:
                prize = Generator.randomUsingDefaults( Generator.Category.SCROLL );
                break;
            case 2:
                prize = new PotionOfExperience();
                break;
            case 3:
                prize = new ScrollOfTransmutation();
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
