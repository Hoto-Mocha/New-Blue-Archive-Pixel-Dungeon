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

package com.shatteredpixel.shatteredpixeldungeon.items;

import static com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping.discover;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Awareness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.SpellSprite;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfExperience;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.elixirs.ElixirOfFeatherFall;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.GooBlob;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.Chasm;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.DistortionTrap;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.SummoningTrap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Collections;
//This is from Elemental PD

public class Teleporter extends Item {

    String AC_TELEPORT = "teleport";
    String AC_RETURN = "return";
    String AC_SPAWN = "spawn";
    String AC_RANDOMSPAWN = "randomSpawn";
    String AC_GETITEM = "getItem";
    String AC_MAPPING = "mapping";
    String AC_LEVELUP = "levelUp";
    String AC_TEST = "test";

    static ArrayList<Class<?>> itemClass = new ArrayList<>();

    public static int[] secretRooms = new int[32];

    {
        defaultAction = AC_TELEPORT;
        image = ItemSpriteSheet.TELEPORTER;

        Collections.addAll(itemClass, Generator.Category.WEP_T1.classes);
        Collections.addAll(itemClass, Generator.Category.WEP_T2.classes);
        Collections.addAll(itemClass, Generator.Category.WEP_T3.classes);
        Collections.addAll(itemClass, Generator.Category.WEP_T4.classes);
        Collections.addAll(itemClass, Generator.Category.WEP_T5.classes);
        Collections.addAll(itemClass, Generator.Category.GUN_T1.classes);
        Collections.addAll(itemClass, Generator.Category.GUN_T2.classes);
        Collections.addAll(itemClass, Generator.Category.GUN_T3.classes);
        Collections.addAll(itemClass, Generator.Category.GUN_T4.classes);
        Collections.addAll(itemClass, Generator.Category.GUN_T5.classes);
        Collections.addAll(itemClass, Generator.Category.MIS_T1.classes);
        Collections.addAll(itemClass, Generator.Category.MIS_T2.classes);
        Collections.addAll(itemClass, Generator.Category.MIS_T3.classes);
        Collections.addAll(itemClass, Generator.Category.MIS_T4.classes);
        Collections.addAll(itemClass, Generator.Category.MIS_T5.classes);
        Collections.addAll(itemClass, Generator.Category.ARMOR.classes);
        Collections.addAll(itemClass, Generator.Category.WAND.classes);
        Collections.addAll(itemClass, Generator.Category.RING.classes);
        Collections.addAll(itemClass, Generator.Category.ARTIFACT.classes);
        Collections.addAll(itemClass, Generator.Category.SEED.classes);
        Collections.addAll(itemClass, Generator.Category.STONE.classes);
        Collections.addAll(itemClass, Generator.Category.FOOD.classes);
        for (Class classes : Generator.Category.POTION.classes){
            itemClass.add(classes);
            itemClass.add(ExoticPotion.regToExo.get(classes));
        }
        for (Class classes : Generator.Category.SCROLL.classes){
            itemClass.add(classes);
            itemClass.add(ExoticScroll.regToExo.get(classes));
        }
        Collections.addAll(itemClass,
                Honeypot.class,
                Bomb.class,
                TengusMask.class,
                KingsCrown.class,
                EnergyCrystal.class,
                Stylus.class,
                Torch.class,
                Gold.class,
                Ankh.class,
                LiquidMetal.class,
                Pickaxe.class,
                TrinketCatalyst.class,
                MetalShard.class,
                GooBlob.class
        );
        Collections.addAll(itemClass, Generator.Category.TRINKET.classes);
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_TELEPORT);
        actions.add(AC_RETURN);
        actions.add(AC_SPAWN);
        actions.add(AC_RANDOMSPAWN);
        actions.add(AC_GETITEM);
        actions.add(AC_MAPPING);
        actions.add(AC_LEVELUP);
        actions.add(AC_TEST);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {

        super.execute(hero, action);
        if (action.equals(AC_TELEPORT)) {
            Buff.affect(hero, ElixirOfFeatherFall.FeatherBuff.class, 3f);
            Chasm.heroFall(hero.pos);
            int length = Dungeon.level.length();
            int[] map = Dungeon.level.map;
            boolean[] mapped = Dungeon.level.mapped;
            boolean[] discoverable = Dungeon.level.discoverable;

            for (int i=0; i < length; i++) {

                int terr = map[i];

                if (discoverable[i]) {

                    mapped[i] = true;
                    if ((Terrain.flags[terr] & Terrain.SECRET) != 0) {

                        Dungeon.level.discover( i );

                        if (Dungeon.level.heroFOV[i]) {
                            GameScene.discoverTile( i, terr );
                            discover( i );
                        }
                    }
                }
            }
            GameScene.updateFog();
        }
        if (action.equals(AC_RETURN)) {
            InterlevelScene.mode = InterlevelScene.Mode.RETURN;
            InterlevelScene.returnDepth = Math.max(1, (Dungeon.depth - 1));
            InterlevelScene.returnBranch = Dungeon.branch;
            InterlevelScene.returnPos = -2;
            Game.switchScene( InterlevelScene.class );
        }
        if (action.equals(AC_SPAWN)) {
            SummoningTrap trap1 = new SummoningTrap();
            trap1.pos = hero.pos;
            trap1.activate();
            hero.next();
        }
        if (action.equals(AC_RANDOMSPAWN)) {
            DistortionTrap trap2 = new DistortionTrap();
            trap2.pos = hero.pos;
            trap2.activate();
            hero.next();
        }
        if (action.equals(AC_GETITEM)) {

            ShatteredPixelDungeon.scene().addToFront(new WndTextInput(Messages.get(Teleporter.class, "getitem_title"),
                    Messages.get(Teleporter.class, "getitem_desc"),
                    Messages.get(Teleporter.class, "getitem_default_item")+"\n"+
                            Messages.get(Teleporter.class, "getitem_amount")+" \n"+
                            Messages.get(Teleporter.class, "getitem_upgrade")+" \n"+
                            Messages.get(Teleporter.class, "getitem_identify")+" ",
                    100,
                    true,
                    Messages.get(Teleporter.class, "getitem_yes"),
                    Messages.get(Teleporter.class, "getitem_no")){
                @Override
                public void onSelect(boolean positive, String text) {
                    if (positive && text != "") {
                        if (text.trim().equals("help")) {
                            GameScene.show(new WndTitledMessage(
                                    Icons.get(Icons.INFO),
                                    Messages.titleCase(Messages.get(Teleporter.class, "help_title")),
                                    Messages.get(Teleporter.class, "help_desc")));
                        } else if (text.trim().equals("list")) {
                            StringBuilder itemList = new StringBuilder();
                            for (Class classes : itemClass) {
                                itemList.append(Messages.get(classes, "name")).append(", ");
                            }
                            GameScene.show(new WndTitledMessage(
                                    Icons.get(Icons.INFO),
                                    Messages.titleCase(Messages.get(Teleporter.class, "list_title")),
                                    itemList.toString()));
                        } else {
                            //받은 문장을 엔터 단위로 끊는다.
                            String[] strInput = text.split("\n");
                            if (strInput.length < 4) {
                                GLog.w(Messages.get(Teleporter.class, "too_short"));
                                hide();
                                return;
                            }

                            //아이템 이름 결정 메커니즘
                            String itemName = strInput[0]; //1번째 줄에 들어가는 문장(아이템 이름)을 저장

                            Class finalItemClass = null;
                            for (Class classes : itemClass) {
                                if (itemName.equalsIgnoreCase(Messages.get(classes, "name"))) {
                                    finalItemClass = classes;
                                    break;
                                }
                            }
                            if (finalItemClass == null) { //null check
                                GLog.w(Messages.get(Teleporter.class, "wrong_itemname_1", itemName));
                                hide();
                                return;
                            }

                            Item item = (Item) Reflection.newInstance(finalItemClass);
                            if (item == null) {
                                GLog.w(Messages.get(Teleporter.class, "wrong_itemname_2"));
                                hide();
                                return;
                            }

                            //아이템 수량 결정 메커니즘
                            String amount = strInput[1].replaceAll(Messages.get(Teleporter.class, "getitem_amount"), "").replaceAll(" ", ""); //기본 문장과 공백을 제거
                            int itemAmount = 1;
                            if (!amount.equals("")) {
                                try {
                                    itemAmount = Integer.parseInt(amount);
                                } catch (NumberFormatException e) {
                                    GLog.w(Messages.get(Teleporter.class, "wrong_amount"));
                                    hide();
                                }
                            }
                            if (!item.stackable) {
                                itemAmount = 1;
                            }

                            //아이템 강화수치 결정 메커니즘
                            String upgrade = strInput[2].replaceAll(Messages.get(Teleporter.class, "getitem_upgrade"), "").replaceAll(" ", ""); //기본 문장과 공백을 제거
                            int itemUpgrade = 0;
                            if (!upgrade.equals("")) {
                                try {
                                    itemUpgrade = Integer.parseInt(upgrade);
                                } catch (NumberFormatException e) {
                                    GLog.w(Messages.get(Teleporter.class, "wrong_upgrade"));
                                    hide();
                                }
                            }
                            if (!item.isUpgradable()) {
                                itemUpgrade = 0;
                            }

                            //아이템 감정 여부 결정 메커니즘
                            String identify = strInput[3].replaceAll(Messages.get(Teleporter.class, "getitem_identify"), "").replaceAll(" ", ""); //기본 문장과 공백을 제거
                            System.out.println(Messages.get(Teleporter.class, "true"));
                            if (identify.equals(Messages.get(Teleporter.class, "true"))) {
                                identify = "true";
                            }
                            boolean isIdentified = Boolean.parseBoolean(identify);

                            //최종 아이템 지급
                            if (isIdentified) {
                                item.quantity(itemAmount).upgrade(itemUpgrade).identify();
                            } else {
                                item.quantity(itemAmount).upgrade(itemUpgrade);
                            }
                            if (!item.doPickUp( hero )) {
                                Dungeon.level.drop(item, hero.pos).sprite.drop();
                            }
                        }
                    } else {
                        hide();
                    }
                }
            });
        }
        if (action.equals(AC_MAPPING)) {
            int length = Dungeon.level.length();
            int[] map = Dungeon.level.map;
            boolean[] mapped = Dungeon.level.mapped;
            boolean[] discoverable = Dungeon.level.discoverable;

            boolean noticed = false;

            for (int i=0; i < length; i++) {

                int terr = map[i];

                if (discoverable[i]) {

                    mapped[i] = true;
                    if ((Terrain.flags[terr] & Terrain.SECRET) != 0) {

                        Dungeon.level.discover( i );

                        if (Dungeon.level.heroFOV[i]) {
                            GameScene.discoverTile( i, terr );
                            discover( i );

                            noticed = true;
                        }
                    }
                }
            }
            GameScene.updateFog();

            GLog.i( Messages.get(this, "layout") );
            if (noticed) {
                Sample.INSTANCE.play( Assets.Sounds.SECRET );
            }

            SpellSprite.show( curUser, SpellSprite.MAP );
        }
        if (action.equals(AC_LEVELUP)) {
            for (int lvl = hero.lvl; lvl < 30; lvl++) {
                Potion expPotion = new PotionOfExperience();
                expPotion.apply(hero);
            }
        }
        if (action.equals(AC_TEST)) {
            GameScene.selectCell(cellSelector);
        }
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    private CellSelector.Listener cellSelector = new CellSelector.Listener() {
        @Override
        public void onSelect( Integer target ) {
            if (target != null) {
//                Char ch = Actor.findChar(target);
//                if (ch != null) {
//                    ch.destroy();
//                    if (ch.sprite != null) {
//                        CellEmitter.get(target).burst(Speck.factory(Speck.WOOL), 4);
//                        Sample.INSTANCE.play(Assets.Sounds.PUFF);
//                        ch.sprite.killAndErase();
//                    }
//                }

//                Char ch = Actor.findChar(target);
//                if (ch instanceof Shopkeeper) {
//                    ((Shopkeeper)ch).run(true);
//                    curUser.next();
//                }

//                Mob mob;
//                switch (Random.Int(4)) {
//                    case 0:
//                        mob = Yukino.spawnAt(target);
//                        break;
//                    case 1:
//                        mob = Niko.spawnAt(target);
//                        break;
//                    case 2:
//                        mob = Kurumi.spawnAt(target);
//                        break;
//                    case 3: default:
//                        mob = Otogi.spawnAt(target);
//                        break;
//                }
//                GameScene.add(mob, 2f);
//                curUser.next();

//                Char ch = Actor.findChar(target);
//                if (ch != null) {
//                    if (ScrollOfTeleportation.teleportChar(ch)){
//
//                        if (ch instanceof Mob) {
//                            if (((Mob) ch).state == ((Mob) ch).HUNTING) ((Mob) ch).state = ((Mob) ch).WANDERING;
//                            ((Mob) ch).beckon(Dungeon.level.randomDestination( ch ));
//                        }
//                        if (!Char.hasProp(ch, Char.Property.BOSS) && !Char.hasProp(ch, Char.Property.MINIBOSS)) {
//                            Buff.affect(ch, Paralysis.class, Paralysis.DURATION);
//                        }
//
//                    }
//                } else {
//                    GLog.w( Messages.get(this, "no_target") );
//                }

//                Char ch = Actor.findChar(target);
//                if (ch instanceof Mob) {
//                    GLog.i(((Mob) ch).isTargeting(Dungeon.hero)+"");
//                }

//                if (Dungeon.hero.buff(AntiMaterialRifle.GotRifleTracker.class) != null) Dungeon.hero.buff(AntiMaterialRifle.GotRifleTracker.class).detach();

                new Gold(100000).doPickUp(Dungeon.hero, Dungeon.hero.pos);

//                if (Dungeon.level.passable[target] && Actor.findChar(target) == null) {
//                    Mob mob = new Sandbag();
//                    mob.pos = target;
//                    GameScene.add(mob);
//                    ScrollOfTeleportation.appear(mob, mob.pos);
//                    Dungeon.level.occupyCell(mob);
//                }

//                if (curUser.buff(CallOfStar.CallOfStarCooldown.class) != null) {
//                    curUser.buff(CallOfStar.CallOfStarCooldown.class).detach();
//                }
//                Buff.affect(curUser, CallOfStar.class).onHit(100);

//                Buff.affect(curUser, Awareness.class, 100f);
//                GLog.i((Dungeon.level.map[target] == Terrain.STATUE) + "");

                Char ch = Actor.findChar(target);
                if (ch != null) ch.HP = 1;
            }
        }
        @Override
        public String prompt() {
            return Messages.get(SpiritBow.class, "prompt");
        }
    };

}