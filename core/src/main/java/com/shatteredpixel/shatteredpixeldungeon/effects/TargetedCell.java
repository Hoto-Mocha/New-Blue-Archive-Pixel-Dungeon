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

package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.SparseArray;

public class TargetedCell extends Image implements Bundlable {

	public int pos;
	public float time;
	public int color = DEFAULT_COLOR;

	public static final int DEFAULT_COLOR = 0xFF0000;

	private float left;

	public static SparseArray<TargetedCell> cells = new SparseArray<>();

	public void reset( int pos, float time ){
		reset( pos, time, DEFAULT_COLOR );
	}

	public void reset( int pos, float time, int color ){
		if (color == DEFAULT_COLOR) {
			copy(Icons.get(Icons.TARGET));
		} else {
			//원본 아이콘은 노란색이라 곱셈 색조로는 파란 계열이 나오지 않는다. 흰색 버전을 쓴다
			texture(whiteTarget());
			frame(0, 0, 16, 16);
		}
		origin.set( width/2f );
		camera = null;

		this.pos = pos;
		point( DungeonTilemap.tileToWorld( pos ) );

		this.color = color;
		hardlight(color);

		left = 1f;
		this.time = time;

		alpha(1f);
		scale.set(1f);

		synchronized (cells) {
			cells.put(pos, this);
		}
	}

	//exponent to modify time left with to get alpha and size
	//This number is chosen so we get ~80% size/opacity at 0.6 seconds left
	private static final float SCALE_FACTOR = 0.4368f;

	//realtime remaining to pause at while waiting for actors to resolve
	private static final float PAUSE_TIME = 0.6f;

	@Override
	public void update() {
		left -= Game.elapsed;
		if (time >= Actor.now()){
			left = Math.max(left, PAUSE_TIME);
		}
		if (left > 0) {
			alpha( (float)Math.pow(left, SCALE_FACTOR) );
			scale.set( (float)Math.pow(left, SCALE_FACTOR) );
		} else {
			time = 0;
			synchronized (cells) {
				cells.remove(pos);
			}
			killAndErase();
		}
	}

	public static void fixTime(float min){
		synchronized (cells){
			for (TargetedCell c : cells.valueList()){
				c.time -= min;
			}
		}
	}

	private static final String WHITE_KEY = "targeted_cell_white";

	//TARGET 아이콘의 색 있는 픽셀을 흰색으로 바꾼 텍스처. 어떤 색으로도 물들일 수 있다
	private static SmartTexture whiteTarget(){
		if (TextureCache.contains(WHITE_KEY)) return TextureCache.get(WHITE_KEY);

		SmartTexture tx = TextureCache.create(WHITE_KEY, 16, 16);
		Pixmap src = TextureCache.get(Assets.Interfaces.ICONS).bitmap;
		Pixmap dst = tx.bitmap;
		dst.setBlending(Pixmap.Blending.None);
		for (int x = 0; x < 16; x++){
			for (int y = 0; y < 16; y++){
				int c = src.getPixel(x, 32 + y); //RGBA8888
				int a = c & 0xFF;
				boolean colored = (c >>> 8) != 0;
				dst.drawPixel(x, y, colored && a > 0 ? (0xFFFFFF00 | a) : c);
			}
		}
		tx.filter(Texture.NEAREST, Texture.NEAREST);
		return tx;
	}

	private static final String POS = "pos";
	private static final String COLOR = "color";
	private static final String TIME = "time";

	@Override
	public void storeInBundle(Bundle bundle) {
		bundle.put(POS, pos);
		bundle.put(TIME, time);
		bundle.put(COLOR, color);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		pos = bundle.getInt(POS);
		time = bundle.getInt(TIME);
		color = bundle.contains(COLOR) ? bundle.getInt(COLOR) : DEFAULT_COLOR;
	}

}
