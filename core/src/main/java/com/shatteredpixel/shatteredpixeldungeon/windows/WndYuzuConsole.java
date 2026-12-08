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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.console.YuzuConsoleContent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.active.console.Console;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RightClickMenu;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.utils.PointF;

import java.util.ArrayList;

public class WndYuzuConsole extends Window {

	protected static final int WIDTH    = 120;

	public static int BTN_SIZE = 20;

	public WndYuzuConsole(Console console, Hero yuzu, boolean info){
		ArrayList<YuzuConsoleContent> contents = YuzuConsoleContent.getContentList(yuzu, console);

		ArrayList<IconButton> contentBtns = new ArrayList<>();

		for (YuzuConsoleContent content : contents) {
			IconButton contentBtn = new ConsoleButton(content, yuzu, console, info);
			add(contentBtn);
			contentBtns.add(contentBtn);
		}

		int left = 2 + (WIDTH - contentBtns.size() * (BTN_SIZE + 4)) / 2;
		for (IconButton btn : contentBtns) {
			btn.setRect(left, 0, BTN_SIZE, BTN_SIZE);
			left += btn.width() + 4;
		}

		resize(WIDTH, BTN_SIZE);

		//if we are on mobile, offset the window down to just above the toolbar
		if (SPDSettings.interfaceSize() != 2){
			offset(0, (int) (GameScene.uiCamera.height/2 - 30 - height/2));
		}

	}

	public class ConsoleButton extends IconButton {

		YuzuConsoleContent content;
		Hero yuzu;
		Console console;
		boolean info;

		NinePatch bg;

		public ConsoleButton(YuzuConsoleContent content, Hero yuzu, Console console, boolean info){
			super(new HeroIcon(content));

			this.content = content;
			this.yuzu = yuzu;
			this.console = console;
			this.info = info;

			if (!content.canSelect(yuzu)){
				icon.alpha( 0.3f );
			} else if (content.isEnhanced(yuzu)) {
				icon.brightness(1.5f);
			}

			bg = Chrome.get(Chrome.Type.TOAST);
			addToBack(bg);
		}

		@Override
		protected void onPointerDown() {
			super.onPointerDown();
		}

		@Override
		protected void onPointerUp() {
			super.onPointerUp();
			if (!content.canSelect(Dungeon.hero)){
				icon.alpha( 0.3f );
			} else if (content.isEnhanced(yuzu)) {
				icon.brightness(1.5f);
			}
		}

		@Override
		protected void layout() {
			super.layout();

			if (bg != null) {
				bg.size(width, height);
				bg.x = x;
				bg.y = y;
			}
		}

		@Override
		protected void onClick() {
			if (info){
				GameScene.show(new WndTitledMessage(new HeroIcon(content), Messages.titleCase(content.name()), content.desc()));
			} else {
				if (!content.canSelect(Dungeon.hero)) {
					return;
				} else {
					executeContent();
				}
			}
		}

		@Override
		protected boolean onLongClick() {
			GameScene.show(new WndTitledMessage(new HeroIcon(content), Messages.titleCase(content.name()), content.desc()));
			return true;
		}

		@Override
		protected void onRightClick() {
			GameScene.show(new WndTitledMessage(new HeroIcon(content), Messages.titleCase(content.name()), content.desc()));
		}

		public void executeContent() {
			hide();
			content.onSelect(Dungeon.hero);
			content.onContentSelect(console, Dungeon.hero, info);
			Item.updateQuickslot();
		}
	}

}
