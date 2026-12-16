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

import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

//WndMessage와 같지만, 글이 화면보다 길면 스크롤해서 읽을 수 있다
public class WndScrollMessage extends Window {

	private static final int WIDTH_MIN = 120;
	private static final int WIDTH_MAX = 220;
	private static final int MARGIN = 4;

	public WndScrollMessage( String text ) {

		super();

		int width = WIDTH_MIN;

		RenderedTextBlock info = PixelScene.renderTextBlock( text, 6 );
		info.maxWidth(width - MARGIN * 2);

		while (PixelScene.landscape()
				&& info.height() > 120
				&& width < WIDTH_MAX){
			width += 20;
			info.maxWidth(width - MARGIN * 2);
		}

		int w = (int)info.width() + MARGIN * 2;

		Component content = new Component();
		content.add(info);
		info.setPos(MARGIN, MARGIN);
		float contentH = info.height() + MARGIN * 2;
		content.setSize(w, contentH);

		//화면 높이를 넘지 않게 하고, 넘치는 부분은 스크롤한다
		float maxH = PixelScene.uiCamera.height - 40;
		float h = Math.min(contentH, maxH);

		ScrollPane pane = new ScrollPane(content);
		add(pane);

		resize(w, (int)Math.ceil(h));
		pane.setRect(0, 0, w, (int)Math.ceil(h));
	}
}
