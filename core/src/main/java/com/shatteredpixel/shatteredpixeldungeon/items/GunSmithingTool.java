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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class GunSmithingTool extends Item {

    public static final String AC_USE		= "USE";

    {
        image = ItemSpriteSheet.GUNSMITHING_TOOL;
        defaultAction = AC_USE;
        stackable = true;

        unique = true;
        bones = false;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_USE);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);

        if (action.equals(AC_USE)) {
            GameScene.selectItem( itemSelector );
        }
    }

    private String inventoryTitle(){
        return Messages.get(this, "inv_title");
    }

    protected Class<?extends Bag> preferredBag = Belongings.Backpack.class;

    protected boolean usableOnItem( Item item ){
        return item instanceof Gun && item.isUpgradable();
    }

    protected static void onItemSelected() {
        curUser.busy();
        curUser.spend( 1f );
        (curUser.sprite).operate( curUser.pos );

        Sample.INSTANCE.play( Assets.Sounds.EVOKE );
        CellEmitter.center( curUser.pos ).burst( Speck.factory( Speck.STAR ), 7 );
        Invisibility.dispel();

        updateQuickslot();

        Item tool = Dungeon.hero.belongings.getItem(GunSmithingTool.class);
        if (tool != null) {
            tool.detach(Dungeon.hero.belongings.backpack);
        }
    };

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }

    @Override
    public int value() {
        return 30*quantity;
    }

    public static class WndModSelect extends WndOptions {

        private static Gun gun;
        private static String[] mods = {"barrel", "magazine", "bullet", "weight", "attach", "enchant"};

        public WndModSelect(Gun gun){
            super(new ItemSprite(new GunSmithingTool()),
                    Messages.titleCase(new GunSmithingTool().name()),
                    Messages.get(GunSmithingTool.class, "mod_select"),
                    Messages.get(GunSmithingTool.class, mods[0]),
                    Messages.get(GunSmithingTool.class, mods[1]),
                    Messages.get(GunSmithingTool.class, mods[2]),
                    Messages.get(GunSmithingTool.class, mods[3]),
                    Messages.get(GunSmithingTool.class, mods[4]),
                    Messages.get(GunSmithingTool.class, mods[5]),
                    Messages.get(GunSmithingTool.class, "cancel"));
            this.gun = gun;
        }

        @Override
        protected void onSelect(int index) {
            if (index < 6) {
                GameScene.show(new WndMod(gun, mods[index]));
            } else {
                hide();
            }
        }

        @Override
        protected boolean hasInfo(int index) {
            return index < 6;
        }

        @Override
        protected void onInfo( int index ) {
            GameScene.show(new WndTitledMessage(
                    Icons.get(Icons.INFO),
                    Messages.titleCase(Messages.get(GunSmithingTool.class, mods[index])),
                    Messages.get(GunSmithingTool.class, mods[index] + "_desc")));
        }

    }

    public static class WndMod extends Window {

        protected static final int WIDTH_P = 120;
        protected static final int WIDTH_L = 144;

        private static final int MARGIN 		= 2;
        private static final int BUTTON_HEIGHT	= 20;
        int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

        public WndMod( final Gun toMod, final String key ) {
            super();

            IconTitle titlebar = new IconTitle( toMod );
            titlebar.setRect( 0, 0, width, 0 );
            add( titlebar );

            RenderedTextBlock tfMesage = PixelScene.renderTextBlock( Messages.get(GunSmithingTool.class, key + "_desc"), 6 );
            tfMesage.maxWidth(width - MARGIN * 2);
            tfMesage.setPos(MARGIN, titlebar.bottom() + MARGIN);
            add( tfMesage );

            float pos = tfMesage.top() + tfMesage.height();

            switch (key) {
                case "barrel":
                    for (final Gun.BarrelMod barrel : Gun.BarrelMod.values()) {
                        if (toMod.barrelMod != barrel) {
                            RedButton btnMod = new RedButton( Messages.get(this, barrel.name()) ) {
                                @Override
                                protected void onClick() {
                                    hide();
                                    toMod.barrelMod=barrel;
                                    onItemSelected();
                                }
                            };
                            btnMod.setRect( MARGIN, pos + MARGIN, width - MARGIN * 2, BUTTON_HEIGHT );
                            add( btnMod );

                            pos = btnMod.bottom();
                        }
                    }
                    break;
                case "magazine":
                    for (final Gun.MagazineMod magazine : Gun.MagazineMod.values()) {
                        if (toMod.magazineMod != magazine) {
                            RedButton btnMod = new RedButton( Messages.get(this, magazine.name()) ) {
                                @Override
                                protected void onClick() {
                                    hide();
                                    toMod.magazineMod=magazine;
                                    onItemSelected();
                                }
                            };
                            btnMod.setRect( MARGIN, pos + MARGIN, width - MARGIN * 2, BUTTON_HEIGHT );
                            add( btnMod );

                            pos = btnMod.bottom();
                        }
                    }
                    break;
                case "bullet":
                    for (final Gun.BulletMod bullet : Gun.BulletMod.values()) {
                        if (toMod.bulletMod != bullet) {
                            RedButton btnMod = new RedButton( Messages.get(this, bullet.name()) ) {
                                @Override
                                protected void onClick() {
                                    hide();
                                    toMod.bulletMod=bullet;
                                    onItemSelected();
                                }
                            };
                            btnMod.setRect( MARGIN, pos + MARGIN, width - MARGIN * 2, BUTTON_HEIGHT );
                            add( btnMod );

                            pos = btnMod.bottom();
                        }
                    }
                    break;
                case "weight":
                    for (final Gun.WeightMod weight : Gun.WeightMod.values()) {
                        if (toMod.weightMod != weight) {
                            RedButton btnMod = new RedButton( Messages.get(this, weight.name()) ) {
                                @Override
                                protected void onClick() {
                                    hide();
                                    toMod.weightMod = weight;
                                    onItemSelected();
                                }
                            };
                            btnMod.setRect( MARGIN, pos + MARGIN, width - MARGIN * 2, BUTTON_HEIGHT );
                            add( btnMod );

                            pos = btnMod.bottom();
                        }
                    }
                    break;
                case "attach":
                    for (final Gun.AttachMod attach : Gun.AttachMod.values()) {
                        if (toMod.attachMod != attach) {
                            RedButton btnMod = new RedButton( Messages.get(this, attach.name()) ) {
                                @Override
                                protected void onClick() {
                                    hide();
                                    toMod.attachMod=attach;
                                    onItemSelected();
                                }
                            };
                            btnMod.setRect( MARGIN, pos + MARGIN, width - MARGIN * 2, BUTTON_HEIGHT );
                            add( btnMod );

                            pos = btnMod.bottom();
                        }
                    }
                    break;
                case "enchant":
                    for (final Gun.EnchantMod enchant : Gun.EnchantMod.values()) {
                        if (toMod.enchantMod != enchant) {
                            RedButton btnMod = new RedButton( Messages.get(this, enchant.name()) ) {
                                @Override
                                protected void onClick() {
                                    hide();
                                    toMod.enchantMod=enchant;
                                    onItemSelected();
                                }
                            };
                            btnMod.setRect( MARGIN, pos + MARGIN, width - MARGIN * 2, BUTTON_HEIGHT );
                            add( btnMod );

                            pos = btnMod.bottom();
                        }
                    }
                    break;
            }

            RedButton btnCancel = new RedButton( Messages.get(GunSmithingTool.class, "cancel") ) {
                @Override
                protected void onClick() {
                    hide();
                }
            };
            btnCancel.setRect( MARGIN, pos + MARGIN, width - MARGIN * 2, BUTTON_HEIGHT );
            add( btnCancel );

            resize( width, (int)btnCancel.bottom() + MARGIN );
        }
    }

    protected WndBag.ItemSelector itemSelector = new WndBag.ItemSelector() {

        @Override
        public String textPrompt() {
            return inventoryTitle();
        }

        @Override
        public Class<? extends Bag> preferredBag() {
            return preferredBag;
        }

        @Override
        public boolean itemSelectable(Item item) {
            return usableOnItem(item);
        }

        @Override
        public void onSelect( Item item ) {

            //FIXME this safety check shouldn't be necessary
            //it would be better to eliminate the curItem static variable.
            if (!(curItem instanceof GunSmithingTool)){
                return;
            }

            if (item != null && itemSelectable(item)) {
                GameScene.show(new WndModSelect((Gun)item));
            }
        }
    };

    public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe.SimpleRecipe {

        {
            inputs =  new Class[]{StoneOfAugmentation.class};
            inQuantity = new int[]{1};

            cost = 4;

            output = GunSmithingTool.class;
            outQuantity = 1;
        }

    }
}
