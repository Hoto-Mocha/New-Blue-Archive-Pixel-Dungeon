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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.active.Laptop;
import com.shatteredpixel.shatteredpixeldungeon.levels.VaultLevel;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndYuzuShop;
import com.watabou.noosa.Visual;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

public abstract class YuzuShopContent {
    public abstract void onSelect(Hero hero);

    public abstract int creditUse(Hero hero);

    public boolean canSelect( Hero hero ){
        return Dungeon.gold >= creditUse(hero) || Dungeon.level instanceof VaultLevel;
    }

    public String name(){
        return Messages.get(this, "name");
    }

    public String shortDesc(){
        return Messages.get(this, "short_desc") + ".\n" + Messages.get(this, "credit_cost", creditUse(Dungeon.hero));
    }

    public String desc(){
        return Messages.get(this, "desc") + "\n\n" + Messages.get(this, "credit_cost", creditUse(Dungeon.hero));
    }

    public int icon(){
        return HeroIcon.NONE;
    }

    public void beforeContentSelect(Hero hero) {
        if (Dungeon.level instanceof VaultLevel) return;
        Dungeon.gold -= creditUse(hero);
    }

    public void onContentSelect(Laptop laptop, Hero hero, boolean info) {
        if (!(Dungeon.level instanceof VaultLevel)) {
            if (hero.hasTalent(Talent.YUZU_T2_5)) {
                Item i = new Gold(Math.round(creditUse(hero)*0.05f*hero.pointsInTalent(Talent.YUZU_T2_5)));
                hero.spend(-i.pickupDelay()); //골드 획득에 턴 소모를 제거
                i.doPickUp(hero, hero.pos);
            } else {
                Sample.INSTANCE.play( Assets.Sounds.GOLD, 1, 1, Random.Float( 0.9f, 1.1f ) );
            }
        }
        if (!hideWindow()) GameScene.show(new WndYuzuShop(laptop, hero, info));
    }

    public boolean hideWindow() {
        return false;
    }

    public static int inflationParameter() {
        //based on the depth of deepest floor that has been visited
        return 1+(Math.min(Statistics.deepestFloor, 25)/5);
    }

    public static ArrayList<YuzuShopContent> getContentList(Hero yuzu, int tier) {
        ArrayList<YuzuShopContent> contents = new ArrayList<>();

        if (tier == 1) {
            contents.add(RandomConsumable.INSTANCE);
            contents.add(RandomEquipment.INSTANCE);
            contents.add(SellItem.INSTANCE);
            contents.add(PayToWin.INSTANCE);
            contents.add(QuestTracker.INSTANCE);
        } else if (tier == 2) {
            contents.add(BuyCritChance.INSTANCE);
            contents.add(BuyCritDmgMulti.INSTANCE);
            contents.add(BuyCreditMulti.INSTANCE);
            contents.add(BuyDropMulti.INSTANCE);
            contents.add(BuySearchChance.INSTANCE);
        } else if (tier == 3) {
            if (yuzu.subClass == HeroSubClass.GAME_START) {
                contents.add(BuyContinueConsole.INSTANCE);
                contents.add(BuyFighterConsole.INSTANCE);
                contents.add(BuyFantasyConsole.INSTANCE);
                contents.add(BuySandboxConsole.INSTANCE);
            }
        } else if (tier == 4) {
            if (yuzu.hasTalent(Talent.YUZU_ARMOR3_1)) {
                contents.add(Invulnerable.INSTANCE);
            }
            if (yuzu.hasTalent(Talent.YUZU_ARMOR3_2)) {
                contents.add(InfiniteAmmo.INSTANCE);
            }
            if (yuzu.hasTalent(Talent.YUZU_ARMOR3_3)) {
                contents.add(CreditDuplicate.INSTANCE);
            }
        }

        return contents;
    }

    public static ArrayList<YuzuShopContent> getAllContents() {
        ArrayList<YuzuShopContent> contents = new ArrayList<>();

        return contents;
    }

    public static void showFlareForBonusDrop( Visual vis, int tier ){
        if (vis == null || vis.parent == null) return;
        switch (tier){
            default:
                break; //do nothing
            case 1:
                new Flare(6, 20).color(0x00FF00, true).show(vis, 3f);
                break;
            case 2:
                new Flare(6, 24).color(0x00AAFF, true).show(vis, 3.33f);
                break;
            case 3:
                new Flare(6, 28).color(0xAA00FF, true).show(vis, 3.67f);
                break;
            case 4:
                new Flare(6, 32).color(0xFFAA00, true).show(vis, 4f);
                break;
            case 5:
                new Flare(6, 36).color(0xFF0000, true).show(vis, 4.33f);
                break;
            case 6:
                new Flare(6, 40).color(0x0000FF, true).show(vis, 4.67f);
                break;
        }
    }
}
