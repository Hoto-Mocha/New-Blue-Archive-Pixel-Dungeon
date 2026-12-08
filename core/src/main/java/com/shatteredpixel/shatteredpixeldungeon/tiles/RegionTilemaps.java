/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Blue Archive Pixel Dungeon
 * Copyright (C) 2023-2026 Hoto-Mocha
 * Created By Claude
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


package com.shatteredpixel.shatteredpixeldungeon.tiles;

import java.util.HashSet;

//레벨의 일부 직사각형 구역만 다른 타일셋으로 다시 그리는 지형·벽 타일맵.
//열차 보스전 승강장의 출구 쪽을 다음 계층 타일셋으로 보여 줄 때 쓴다
public class RegionTilemaps {

	private static boolean inRegion(int pos, int cols, int x0, int y0, int x1, int y1){
		int x = pos % cols, y = pos / cols;
		return x >= x0 && x <= x1 && y >= y0 && y <= y1;
	}

	//skipTop..skipBottom 줄은 원래 타일셋 그대로 둔다 (skipTop > skipBottom이면 건너뛰는 줄 없음)
	public static DungeonTilemap terrain(String tex, int x0, int y0, int x1, int y1, int skipTop, int skipBottom){
		//본 지형 타일맵이 쓰는 정적 참조를 덮어쓰지 않게 되돌려 둔다
		DungeonTerrainTilemap prev = DungeonTerrainTilemap.instance;
		Terrain t = new Terrain(x0, y0, x1, y1, skipTop, skipBottom);
		DungeonTerrainTilemap.instance = prev;
		t.retexture(tex);
		t.updateMap();
		return t;
	}

	public static DungeonTilemap walls(String tex, int x0, int y0, int x1, int y1){
		//본 벽 타일맵 생성자가 비우는 목록을 되살린다
		HashSet<Integer> skip = new HashSet<>(DungeonWallsTilemap.skipCells);
		Walls w = new Walls(x0, y0, x1, y1);
		DungeonWallsTilemap.skipCells.addAll(skip);
		w.retexture(tex);
		w.updateMap();
		return w;
	}

	private static class Terrain extends DungeonTerrainTilemap {
		private final int x0, y0, x1, y1, skipTop, skipBottom;
		Terrain(int x0, int y0, int x1, int y1, int skipTop, int skipBottom){
			super();
			this.x0 = x0; this.y0 = y0; this.x1 = x1; this.y1 = y1;
			this.skipTop = skipTop; this.skipBottom = skipBottom;
		}
		//구역 안의 바닥은 특수 바닥(EMPTY_SP, EMPTY_DECO)도 모두 일반 바닥(EMPTY) 그림으로 그린다
		@Override
		protected int getTileVisual(int pos, int tile, boolean flat) {
			if (tile == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EMPTY_SP
					|| tile == com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EMPTY_DECO){
				tile = com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.EMPTY;
			}
			return super.getTileVisual(pos, tile, flat);
		}

		@Override
		protected boolean needsRender(int pos) {
			int y = pos / mapWidth;
			return super.needsRender(pos) && inRegion(pos, mapWidth, x0, y0, x1, y1)
					&& (y < skipTop || y > skipBottom);
		}
	}

	private static class Walls extends DungeonWallsTilemap {
		private final int x0, y0, x1, y1;
		Walls(int x0, int y0, int x1, int y1){
			super();
			this.x0 = x0; this.y0 = y0; this.x1 = x1; this.y1 = y1;
		}
		@Override
		protected boolean needsRender(int pos) {
			return super.needsRender(pos) && inRegion(pos, mapWidth, x0, y0, x1, y1);
		}
		@Override
		public boolean overlapsPoint(float x, float y) {
			return false;
		}
		@Override
		public boolean overlapsScreenPoint(int x, int y) {
			return false;
		}
	}
}
