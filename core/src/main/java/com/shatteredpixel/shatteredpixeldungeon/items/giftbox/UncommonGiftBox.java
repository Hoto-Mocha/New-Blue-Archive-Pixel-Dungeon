package com.shatteredpixel.shatteredpixeldungeon.items.giftbox;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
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
