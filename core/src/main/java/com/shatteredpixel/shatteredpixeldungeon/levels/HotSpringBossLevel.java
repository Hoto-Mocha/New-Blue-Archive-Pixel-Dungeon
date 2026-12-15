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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Bones;
import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.watabou.utils.BArray;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GeyserRock;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Kasumi;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Megu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.CavesPainter;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * 15층 보스전: 게헨나 온천개발부(메구, 카스미)의 불법 온천 굴착 현장.
 *
 * 45x45 암반 속 좁은 동굴에서 시작하고, 채굴과 발파가 이어질수록 동굴이 넓어진다.
 * 1차전 메구: 체력 20%마다 간헐천 바위(10개 중 가장 가까운 것)를 캐러 가고, 캐낸 자리는 10턴마다 간헐천이 분출한다.
 * 2차전 카스미: 메구가 쓰러지면 위쪽 가운데 5x5 암반 공간을 드릴로 뚫고 출구를 만들며 나타난다.
 * 폭탄 벽(20개, 강화 30개)은 영웅이 곡괭이로 캐지 않는 한 부서질 때 낙석을 일으킨다.
 * 곡괭이가 있으면 보스전 도중 이 층의 단단한 타일(5x5 공간 제외)과 간헐천 바위를 캘 수 있다.
 */
public class HotSpringBossLevel extends Level {

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	public static final int WIDTH = 45;
	public static final int HEIGHT = 45;

	//발파와 채굴로 무너뜨릴 수 있는 구역 (포함 범위)
	public static final int DIG_LEFT = 2, DIG_RIGHT = WIDTH-3, DIG_TOP = 2, DIG_BOTTOM = HEIGHT-6;

	//카스미가 나타나는 위쪽 가운데의 5x5 암반 공간. 가운데에 출구가 생긴다
	public static final int SANCTUM_LEFT = 20, SANCTUM_TOP = 2, SANCTUM_SIZE = 5;
	public static final int CENTER_X = 22;

	//처음에 열려 있는 좁은 동굴
	private static final int CAVE_CX = 22, CAVE_CY = 32;
	private static final float CAVE_RX = 6f, CAVE_RY = 4f;
	private static final int SEAL_Y = CAVE_CY + 6;

	private static final int ROCK_COUNT = 10;

	//페이즈
	public static final int PHASE_NONE   = 0;
	public static final int PHASE_MEGU   = 1;
	public static final int PHASE_KASUMI = 2;
	public static final int PHASE_DONE   = 3;

	public int phase = PHASE_NONE;

	//예고 공격 종류
	public static final int FLAME       = 1; //메구의 화염
	public static final int BAND        = 2; //카스미의 띠 발파
	public static final int ROCK        = 3; //낙석
	public static final int GEYSER      = 4; //간헐천 분출구 (간헐천 함정 발동)
	public static final int GEYSER_RING = 5; //간헐천이 밀어낼 범위 (표시만)
	public static final int ROCK_FRENZY = 6; //카스미 폭주 중의 낙석

	public static final int OWNER_NONE   = 0;
	public static final int OWNER_MEGU   = 1;
	public static final int OWNER_KASUMI = 2;

	public static final int FLAME_COLOR  = 0xFF2A10;
	public static final int BAND_COLOR   = 0xFF7A00;
	public static final int ROCK_COLOR   = 0xC08040;
	public static final int GEYSER_COLOR = 0x60C8FF;

	//띠 발파는 영웅이 공격하는 도중(영웅 차례)에 예고되므로, 그 턴의 위험 처리에서 1이 바로 깎인다.
	//3으로 두면 예고 뒤 영웅이 2번 행동한 다음에 터진다 (카스미의 무적도 그때까지 유지된다)
	public static final int BAND_TURNS = 3;
	private static final int BOMB_FUSE = 3;
	private static final int GEYSER_PERIOD = 8;

	//{칸, 남은 턴, 종류, 주인}
	private ArrayList<int[]> strikes = new ArrayList<>();
	//{칸, 지난 턴}
	private ArrayList<int[]> bombs = new ArrayList<>();
	//{칸, 생긴 턴}
	private ArrayList<int[]> vents = new ArrayList<>();
	private HashSet<Integer> bombWalls = new HashSet<>();
	private int[] rockCells = new int[0];
	private int hazardTurn = 0;

	@Override
	public void playLevelMusic() {
		if (locked){
			if (phase == PHASE_KASUMI){
				Music.INSTANCE.play(Assets.Music.CAVES_BOSS_FINALE, true);
			} else {
				Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
			}
		} else if (phase == PHASE_NONE){
			Music.INSTANCE.end();
		} else {
			Music.INSTANCE.playTracks(CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false);
		}
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_CAVES;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_CAVES;
	}

	public int cell(int x, int y){
		return x + y*width();
	}

	public static int entranceCell(){
		return CENTER_X + (HEIGHT-4)*WIDTH;
	}

	public static int exitCell(){
		return CENTER_X + (SANCTUM_TOP + SANCTUM_SIZE/2)*WIDTH;
	}

	public boolean inSanctum(int c){
		int x = c % width(), y = c / width();
		return x >= SANCTUM_LEFT && x < SANCTUM_LEFT + SANCTUM_SIZE && y >= SANCTUM_TOP && y < SANCTUM_TOP + SANCTUM_SIZE;
	}

	public boolean insideDig(int c){
		if (c < 0 || c >= length()) return false;
		int x = c % width(), y = c / width();
		return x >= DIG_LEFT && x <= DIG_RIGHT && y >= DIG_TOP && y <= DIG_BOTTOM && !inSanctum(c);
	}

	//발파, 채굴로 부술 수 있는 단단한 타일
	public boolean isDiggable(int c){
		if (!insideDig(c)) return false;
		int t = map[c];
		return t == Terrain.WALL || t == Terrain.WALL_DECO || t == Terrain.MINE_BOULDER || t == Terrain.STATUE;
	}

	private boolean sanctumOpen(){
		return map[exitCell()] == Terrain.EXIT;
	}

	// ===================== 지형 생성 =====================

	@Override
	protected boolean build() {

		setSize(WIDTH, HEIGHT);
		bombWalls.clear();

		Painter.fill(this, 0, 0, WIDTH, HEIGHT, Terrain.WALL);

		//처음에는 좁은 동굴만 열려 있다. 가장자리는 거칠게 깎는다
		boolean[] rough = Patch.generate(width, height, 0.55f, 3, true);
		for (int c = 0; c < length(); c++){
			if (!insideDig(c)) continue;
			float d = ellipse(c, CAVE_CX, CAVE_CY, CAVE_RX, CAVE_RY);
			if (d < 0.55f || (d < 1.35f && rough[c])){
				map[c] = Terrain.EMPTY;
			}
		}

		//입구에서 동굴까지 구불구불한 2칸 굴
		int tx = CENTER_X;
		for (int y = HEIGHT-5; y >= CAVE_CY; y--){
			Painter.set(this, tx, y, Terrain.EMPTY);
			Painter.set(this, tx-1, y, Terrain.EMPTY);
			if (y % 2 == 0) tx = Math.max(CENTER_X-2, Math.min(CENTER_X+3, tx + Random.IntRange(-1, 1)));
		}
		Painter.fill(this, CENTER_X-1, HEIGHT-5, 3, 1, Terrain.EMPTY);
		Painter.set(this, entranceCell(), Terrain.ENTRANCE);
		transitions.add(new LevelTransition(this, entranceCell(), LevelTransition.Type.REGULAR_ENTRANCE));

		//출구는 카스미가 나타날 때 생긴다 (그 전에는 암반에 묻혀 있다)
		transitions.add(new LevelTransition(this, exitCell(), LevelTransition.Type.REGULAR_EXIT));

		//동굴 안의 장애물: 바위 더미와 튀어나온 암벽
		int meguStart = cell(CAVE_CX, CAVE_CY - 2);
		ArrayList<Integer> caveCells = new ArrayList<>();
		for (int c = 0; c < length(); c++){
			if (insideDig(c) && map[c] == Terrain.EMPTY
					&& ellipse(c, CAVE_CX, CAVE_CY, CAVE_RX, CAVE_RY) < 1.4f
					&& distance(c, meguStart) > 1){
				caveCells.add(c);
			}
		}
		for (int i = 0; i < 4 && !caveCells.isEmpty(); i++){
			int c = Random.element(caveCells);
			map[c] = Terrain.WALL;
			int n = c + PathFinder.NEIGHBOURS4[Random.Int(4)];
			if (caveCells.contains(n)) map[n] = Terrain.WALL;
		}
		for (int c : caveCells){
			if (map[c] == Terrain.EMPTY && Random.Int(9) == 0) map[c] = Terrain.MINE_BOULDER;
		}

		//처음부터 있던 작은 온천 웅덩이
		boolean[] patch = Patch.generate(width, height, 0.15f, 2, true);
		for (int c = 0; c < length(); c++){
			if (insideDig(c) && map[c] == Terrain.EMPTY && patch[c]){
				map[c] = Terrain.WATER;
			}
		}

		//메구의 증기 방어막을 위해 온천 웅덩이가 너무 적으면 하나 더 판다
		int water = 0;
		for (int c = 0; c < length(); c++) if (map[c] == Terrain.WATER) water++;
		if (water < 6 && !caveCells.isEmpty()){
			int pool = Random.element(caveCells);
			for (int n : PathFinder.NEIGHBOURS9){
				int c = pool + n;
				if (insideDig(c) && map[c] == Terrain.EMPTY && distance(c, meguStart) > 1) map[c] = Terrain.WATER;
			}
		}

		new CavesPainter().paint(this, null);

		map[meguStart] = Terrain.EMPTY;
		map[entranceCell()] = Terrain.ENTRANCE;
		//5x5 암반 공간은 순수한 암벽으로 둔다
		Painter.fill(this, SANCTUM_LEFT, SANCTUM_TOP, SANCTUM_SIZE, SANCTUM_SIZE, Terrain.WALL);

		//입구에서 닿지 않는 동굴 조각은 메운다
		boolean[] pass = new boolean[length];
		for (int i = 0; i < length; i++){
			pass[i] = (Terrain.flags[map[i]] & Terrain.PASSABLE) != 0;
		}
		PathFinder.buildDistanceMap(entranceCell(), pass);
		if (PathFinder.distance[meguStart] == Integer.MAX_VALUE) return false;
		for (int c = 0; c < length(); c++){
			if (insideDig(c) && pass[c] && PathFinder.distance[c] == Integer.MAX_VALUE){
				map[c] = Terrain.WALL;
			}
		}

		//암반 속 방들: 동굴 퀘스트 층처럼 구역을 나눠 동굴 방을 만들고, 방끼리는 최소 한 칸 벽으로 막는다
		ArrayList<Integer> rocks = carveChambers();
		if (rocks == null) return false;

		//간헐천 바위 10개: 시작 방을 뺀 방 10개의 중앙에 하나씩
		rockCells = new int[rocks.size()];
		for (int i = 0; i < rocks.size(); i++) rockCells[i] = rocks.get(i);

		//폭탄이 심어진 벽
		int bombCount = 30;
		//장식 벽(WALL_DECO)은 폭탄 벽 표시 전용으로 쓴다. 다른 장식 벽은 평범한 벽으로 되돌린다
		for (int c = 0; c < length(); c++){
			if (map[c] == Terrain.WALL_DECO) map[c] = Terrain.WALL;
		}
		//빈 바닥(동굴이나 공동)에 맞닿아 드러나 있는 벽에만 심는다
		ArrayList<Integer> faces = new ArrayList<>();
		for (int c = 0; c < length(); c++){
			if (!insideDig(c) || rocks.contains(c)) continue;
			if (map[c] != Terrain.WALL && map[c] != Terrain.WALL_DECO) continue;
			for (int n : PathFinder.NEIGHBOURS4){
				int o = c + n;
				if (o >= 0 && o < length() && (Terrain.flags[map[o]] & Terrain.PASSABLE) != 0){
					faces.add(c);
					break;
				}
			}
		}
		//되도록 서로 떨어뜨려 놓고, 자리가 모자라면 간격을 줄인다
		for (int gap = 4; gap >= 1 && bombWalls.size() < bombCount; gap--){
			Random.shuffle(faces);
			for (int c : faces){
				if (bombWalls.size() >= bombCount) break;
				if (bombWalls.contains(c)) continue;
				boolean apart = true;
				for (int o : bombWalls){
					if (distance(c, o) < gap) { apart = false; break; }
				}
				if (apart) bombWalls.add(c);
			}
		}
		for (int c : bombWalls) map[c] = Terrain.WALL_DECO;
		return true;
	}

	//발파 구역을 사각형으로 나눈다. 사각형의 테두리 줄은 벽으로 남으니 인접한 방 사이에는 항상 벽이 한 칸 이상 있다
	private void splitArea(int l, int t, int r, int b, ArrayList<int[]> out){
		int w = r - l, h = b - t;
		boolean canV = w > 14, canH = h > 14;
		if (!canV && !canH){
			out.add(new int[]{l, t, r, b});
			return;
		}
		boolean vertical = canV && (!canH || w > h || (w == h && Random.Int(2) == 0));
		if (vertical){
			int x = Random.IntRange(l + 7, r - 7);
			splitArea(l, t, x, b, out);
			splitArea(x, t, r, b, out);
		} else {
			int y = Random.IntRange(t + 7, b - 7);
			splitArea(l, t, r, y, out);
			splitArea(l, y, r, b, out);
		}
	}

	private static final int CHAMBER_COUNT = 10;

	private ArrayList<Integer> carveChambers(){
		//시작 동굴, 입구 굴, 5x5 암반 공간 주변은 비워 둔다 (방이 맞붙지 않도록)
		boolean[] reserved = new boolean[length()];
		for (int c = 0; c < length(); c++){
			boolean open = (Terrain.flags[map[c]] & Terrain.PASSABLE) != 0 || map[c] == Terrain.MINE_BOULDER;
			int x = c % width(), y = c / width();
			boolean sanctum = x >= SANCTUM_LEFT && x < SANCTUM_LEFT + SANCTUM_SIZE && y >= SANCTUM_TOP && y < SANCTUM_TOP + SANCTUM_SIZE;
			if (!open && !sanctum) continue;
			int rad = (y > CAVE_CY + CAVE_RY) ? 2 : 1;
			for (int dx = -rad; dx <= rad; dx++) for (int dy = -rad; dy <= rad; dy++){
				int nx = x + dx, ny = y + dy;
				if (nx >= 0 && ny >= 0 && nx < width() && ny < height()) reserved[nx + ny*width()] = true;
			}
		}

		ArrayList<int[]> rects = new ArrayList<>();
		splitArea(DIG_LEFT - 1, DIG_TOP - 1, DIG_RIGHT + 1, DIG_BOTTOM + 1, rects);

		int[] roomOf = new int[length()];
		java.util.Arrays.fill(roomOf, -1);

		for (int id = 0; id < rects.size(); id++){
			int[] rc = rects.get(id);
			int l = rc[0] + 1, t = rc[1] + 1, r = rc[2] - 1, b = rc[3] - 1;
			int iw = r - l + 1, ih = b - t + 1;
			if (iw < 3 || ih < 3) continue;

			//방 모양: 구역 안의 타원을 거친 패치로 깎고, 모서리를 둥글게 다듬는다
			boolean[] patch = Patch.generate(iw, ih, 0.35f, 2, true);
			boolean[] open = new boolean[iw*ih];
			float rx = iw/2f, ry = ih/2f;
			float cx = (iw-1)/2f + Random.Float(-0.5f, 0.5f), cy = (ih-1)/2f + Random.Float(-0.5f, 0.5f);
			for (int y = 0; y < ih; y++) for (int x = 0; x < iw; x++){
				float dx = (x - cx)/rx, dy = (y - cy)/ry;
				float d = dx*dx + dy*dy;
				open[x + y*iw] = d < 0.3f || (d < 0.95f && !patch[x + y*iw]);
			}
			for (int it = 0; it < 2; it++){
				boolean[] next = open.clone();
				for (int y = 0; y < ih; y++) for (int x = 0; x < iw; x++){
					int n = 0;
					for (int oy = -1; oy <= 1; oy++) for (int ox = -1; ox <= 1; ox++){
						if (ox == 0 && oy == 0) continue;
						int nx = x+ox, ny = y+oy;
						if (nx >= 0 && ny >= 0 && nx < iw && ny < ih && open[nx + ny*iw]) n++;
					}
					if (open[x + y*iw] && n < 3) next[x + y*iw] = false;
					else if (!open[x + y*iw] && n >= 6) next[x + y*iw] = true;
				}
				open = next;
			}
			ArrayList<Integer> cells = new ArrayList<>();
			for (int y = 0; y < ih; y++) for (int x = 0; x < iw; x++){
				int c = cell(l + x, t + y);
				if (!open[x + y*iw] || reserved[c] || !insideDig(c) || map[c] != Terrain.WALL) continue;
				cells.add(c);
			}
			ArrayList<Integer> best = largestGroup(cells);
			if (best.size() < 6) continue;

			for (int c : best){
				map[c] = Terrain.EMPTY;
				roomOf[c] = id;
			}
		}

		//이웃한 방끼리는 적어도 한 곳에서 벽 한 칸만 사이에 두고 마주 보게 한다 (동굴 퀘스트 층의 방 연결처럼)
		for (int i = 0; i < rects.size(); i++){
			for (int j = i+1; j < rects.size(); j++){
				linkRooms(i, rects.get(i), j, rects.get(j), roomOf, reserved);
			}
		}

		//다른 방과 한 칸 벽으로 맞닿지 못한 방은 다시 메운다
		pruneLoneRooms(roomOf);

		//방이 10개보다 많으면, 남은 방들의 연결이 끊기지 않는 선에서 하나씩 메운다
		ArrayList<Integer> ids = new ArrayList<>();
		for (int c = 0; c < length(); c++) if (roomOf[c] != -1 && !ids.contains(roomOf[c])) ids.add(roomOf[c]);
		while (ids.size() > CHAMBER_COUNT){
			Random.shuffle(ids);
			boolean removed = false;
			for (int id : ids){
				ArrayList<Integer> cells = new ArrayList<>();
				for (int c = 0; c < length(); c++) if (roomOf[c] == id) cells.add(c);
				int[] before = new int[cells.size()];
				for (int i = 0; i < cells.size(); i++){ before[i] = map[cells.get(i)]; map[cells.get(i)] = Terrain.WALL; roomOf[cells.get(i)] = -1; }
				if (loneCells(roomOf).isEmpty() && lastAllLinked){
					ids.remove((Integer)id);
					removed = true;
					break;
				}
				for (int i = 0; i < cells.size(); i++){ map[cells.get(i)] = before[i]; roomOf[cells.get(i)] = id; }
			}
			if (!removed) return null;
		}
		if (ids.size() < CHAMBER_COUNT) return null;
		loneCells(roomOf);
		if (!lastAllLinked) return null;

		//방마다 중앙 칸 (무게중심에 가장 가까운 방 칸)
		ArrayList<Integer> centers = new ArrayList<>();
		for (int id : ids){
			float sx = 0, sy = 0; int n = 0;
			for (int c = 0; c < length(); c++) if (roomOf[c] == id){ sx += c % width(); sy += c / width(); n++; }
			sx /= n; sy /= n;
			int best = -1; float bd = Float.MAX_VALUE;
			for (int c = 0; c < length(); c++){
				if (roomOf[c] != id) continue;
				float dx = c % width() - sx, dy = c / width() - sy;
				if (dx*dx + dy*dy < bd){ bd = dx*dx + dy*dy; best = c; }
			}
			centers.add(best);
		}

		//방마다 가끔 온천 웅덩이와 바위 더미 (중앙 칸은 비워 둔다)
		for (int id : ids){
			ArrayList<Integer> room = new ArrayList<>();
			for (int c = 0; c < length(); c++) if (roomOf[c] == id) room.add(c);
			if (Random.Int(2) == 0){
				int pool = Random.element(room);
				int size = Random.IntRange(3, Math.max(3, room.size()/4));
				ArrayList<Integer> blob = new ArrayList<>();
				blob.add(pool);
				for (int k = 0; blob.size() < size && k < size*6; k++){
					int n = Random.element(blob) + PathFinder.NEIGHBOURS4[Random.Int(4)];
					if (n >= 0 && n < length() && roomOf[n] == id && !blob.contains(n)) blob.add(n);
				}
				for (int c : blob) map[c] = Terrain.WATER;
			}
			for (int c : room){
				if (map[c] == Terrain.EMPTY && Random.Int(14) == 0) map[c] = Terrain.MINE_BOULDER;
			}
		}
		for (int c : centers){
			map[c] = Terrain.EMPTY;
			for (int n : PathFinder.NEIGHBOURS8) if (map[c+n] == Terrain.MINE_BOULDER) map[c+n] = Terrain.EMPTY;
		}
		return centers;
	}

	private boolean lastAllLinked = true;

	//다른 방과 한 칸 벽으로 맞닿지 못한 방(시작 동굴 제외)의 칸들
	private ArrayList<Integer> loneCells(int[] roomOf){
		int[] comp = new int[length()];
		java.util.Arrays.fill(comp, -1);
		int n = 0;
		for (int c = 0; c < length(); c++){
			if (map[c] == Terrain.WALL || map[c] == Terrain.WALL_DECO || comp[c] != -1) continue;
			ArrayList<Integer> q = new ArrayList<>();
			q.add(c); comp[c] = n;
			while (!q.isEmpty()){
				int x = q.remove(q.size()-1);
				for (int o : PathFinder.NEIGHBOURS4){
					int y = x + o;
					if (y < 0 || y >= length() || comp[y] != -1) continue;
					if (map[y] == Terrain.WALL || map[y] == Terrain.WALL_DECO) continue;
					comp[y] = n; q.add(y);
				}
			}
			n++;
		}
		boolean[] linked = new boolean[n];
		for (int c = width(); c < length() - width(); c++){
			if (comp[c] != -1) continue;
			int[][] pairs = {{c-1, c+1}, {c-width(), c+width()}};
			for (int[] pr : pairs){
				int a = comp[pr[0]], b = comp[pr[1]];
				if (a != -1 && b != -1 && a != b){ linked[a] = true; linked[b] = true; }
			}
		}
		lastAllLinked = true;
		for (boolean b : linked) if (!b) lastAllLinked = false;
		ArrayList<Integer> out = new ArrayList<>();
		for (int c = 0; c < length(); c++){
			if (comp[c] != -1 && !linked[comp[c]] && roomOf[c] != -1) out.add(c);
		}
		return out;
	}

	private void pruneLoneRooms(int[] roomOf){
		ArrayList<Integer> lone;
		while (!(lone = loneCells(roomOf)).isEmpty()){
			for (int c : lone){ map[c] = Terrain.WALL; roomOf[c] = -1; }
		}
	}

	private ArrayList<Integer> largestGroup(ArrayList<Integer> cells){
		ArrayList<Integer> best = new ArrayList<>();
		java.util.HashSet<Integer> seen = new java.util.HashSet<>();
		java.util.HashSet<Integer> pool = new java.util.HashSet<>(cells);
		for (int start : cells){
			if (seen.contains(start)) continue;
			ArrayList<Integer> comp = new ArrayList<>();
			ArrayList<Integer> q = new ArrayList<>();
			q.add(start); seen.add(start);
			while (!q.isEmpty()){
				int c = q.remove(q.size()-1);
				comp.add(c);
				for (int n : PathFinder.NEIGHBOURS4){
					int o = c + n;
					if (pool.contains(o) && seen.add(o)) q.add(o);
				}
			}
			if (comp.size() > best.size()) best = comp;
		}
		return best;
	}

	//두 구역이 경계를 공유하면, 경계의 한 칸을 사이에 두고 양쪽 방이 맞닿도록 방을 넓힌다
	private void linkRooms(int a, int[] ra, int b, int[] rb, int[] roomOf, boolean[] reserved){
		int dir; //경계와 수직인 한 칸 이동량
		int lo, hi, line;
		boolean vertical;
		if (ra[2] == rb[0] || rb[2] == ra[0]){
			vertical = true;
			line = ra[2] == rb[0] ? ra[2] : ra[0];
			lo = Math.max(ra[1], rb[1]) + 1; hi = Math.min(ra[3], rb[3]) - 1;
		} else if (ra[3] == rb[1] || rb[3] == ra[1]){
			vertical = false;
			line = ra[3] == rb[1] ? ra[3] : ra[1];
			lo = Math.max(ra[0], rb[0]) + 1; hi = Math.min(ra[2], rb[2]) - 1;
		} else return;
		if (hi < lo) return;

		//a 쪽이 경계의 어느 편에 있는지
		boolean aFirst = vertical ? ra[2] == line : ra[3] == line;
		int roomA = aFirst ? a : b, roomB = aFirst ? b : a;
		int step = vertical ? 1 : width();

		boolean hasA = false, hasB = false;
		for (int c = 0; c < length(); c++){
			if (roomOf[c] == a) hasA = true;
			if (roomOf[c] == b) hasB = true;
		}
		if (!hasA || !hasB) return;

		ArrayList<Integer> wallCells = new ArrayList<>();
		for (int k = lo; k <= hi; k++){
			int w = vertical ? cell(line, k) : cell(k, line);
			if (roomOf[w - step] == roomA && roomOf[w + step] == roomB) return; //이미 맞닿아 있다
			if (!reserved[w - step] && !reserved[w + step] && insideDig(w - step) && insideDig(w + step)) wallCells.add(w);
		}
		if (wallCells.isEmpty()) return;

		Random.shuffle(wallCells);
		for (int w : wallCells){
			ArrayList<Integer> pa = pathTo(w - step, -step, roomA, roomOf, reserved);
			ArrayList<Integer> pb = pathTo(w + step, step, roomB, roomOf, reserved);
			if (pa == null || pb == null) continue;
			for (int c : pa){ if (map[c] == Terrain.WALL) map[c] = Terrain.EMPTY; roomOf[c] = roomA; }
			for (int c : pb){ if (map[c] == Terrain.WALL) map[c] = Terrain.EMPTY; roomOf[c] = roomB; }
			return;
		}
	}

	//start 칸에서 같은 방의 가장 가까운 칸까지 곧게 꺾인 길. 비워 둔 칸을 지나야 하면 null
	private ArrayList<Integer> pathTo(int start, int away, int room, int[] roomOf, boolean[] reserved){
		int best = -1, bestD = Integer.MAX_VALUE;
		for (int c = 0; c < length(); c++){
			if (roomOf[c] != room) continue;
			int d = Math.abs(c % width() - start % width()) + Math.abs(c / width() - start / width());
			if (d < bestD){ bestD = d; best = c; }
		}
		if (best == -1) return null;
		ArrayList<Integer> path = new ArrayList<>();
		int x = start % width(), y = start / width();
		int tx = best % width(), ty = best / width();
		boolean alongX = Math.abs(away) == 1;
		while (x != tx || y != ty){
			int c = cell(x, y);
			if (reserved[c] || !insideDig(c) || (roomOf[c] != -1 && roomOf[c] != room)) return null;
			if (roomOf[c] != room) path.add(c);
			if (alongX ? x != tx : y == ty) x += Integer.signum(tx - x);
			else y += Integer.signum(ty - y);
		}
		return path;
	}

	//타원 중심으로부터의 정규화된 거리 제곱 (1 미만이면 타원 안)
	private float ellipse(int c, int cx, int cy, float rx, float ry){
		float dx = (c % width() - cx) / rx;
		float dy = (c / width() - cy) / ry;
		return dx*dx + dy*dy;
	}

	@Override
	protected void createMobs() {
		for (int c : rockCells){
			GeyserRock rock = new GeyserRock();
			rock.pos = c;
			mobs.add(rock);
		}
	}

	@Override
	protected void createItems() {
		Random.pushGenerator(Random.Long());
			ArrayList<Item> bonesItems = Bones.get();
			if (bonesItems != null) {
				int pos;
				do {
					pos = randomRespawnCell(null);
				} while (pos == entrance());
				for (Item i : bonesItems) {
					drop(i, pos).setHauntedIfCursed().type = Heap.Type.REMAINS;
				}
			}
		Random.popGenerator();
	}

	@Override
	public int randomRespawnCell( Char ch ) {
		ArrayList<Integer> candidates = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8){
			int cell = entrance() + i;
			if (passable[cell]
					&& Actor.findChar(cell) == null
					&& (!Char.hasProp(ch, Char.Property.LARGE) || openSpace[cell])){
				candidates.add(cell);
			}
		}
		if (candidates.isEmpty()){
			return -1;
		} else {
			return Random.element(candidates);
		}
	}

	@Override
	public boolean setCellToWater(boolean includeTraps, int cell) {
		if (!insideDig(cell)) return false;
		return super.setCellToWater(includeTraps, cell);
	}

	@Override
	public boolean invalidHeroPos(int tile) {
		if (inSanctum(tile) && !sanctumOpen()) return true;
		return super.invalidHeroPos(tile);
	}

	@Override
	public void occupyCell(Char ch) {
		if (ch == Dungeon.hero && !locked && phase == PHASE_NONE && insideDig(ch.pos)
				&& ch.pos / width() <= SEAL_Y){
			seal();
		}
		super.occupyCell(ch);

		if (ch instanceof Megu) meguOnWater((Megu) ch);
	}

	//메구는 물 위에 있으면 물을 증발시키고 방어막을 얻는다
	//(걸어 들어갔을 때뿐 아니라, 서 있는 자리에 간헐천 등으로 물이 생겼을 때도)
	public void meguOnWater(Megu megu){
		if (!megu.isAlive() || map[megu.pos] != Terrain.WATER) return;
		set(megu.pos, Terrain.EMPTY);
		GameScene.updateMap(megu.pos);
		if (heroFOV[megu.pos]) CellEmitter.get(megu.pos).burst(Speck.factory(Speck.STEAM), 6);
		megu.steamShield();
	}

	// ===================== 전투 시작과 끝 =====================

	@Override
	public void seal() {
		super.seal();
		Statistics.qualifiedForBossChallengeBadge = true;
		phase = PHASE_MEGU;

		int entrance = entrance();
		set(entrance, Terrain.WALL);

		Heap heap = heaps.get(entrance);
		while (heap != null && !heap.isEmpty()) {
			int n;
			do {
				n = entrance + PathFinder.NEIGHBOURS8[Random.Int(8)];
			} while (!passable[n]);
			Heap dropped = drop(heap.pickUp(), n);
			dropped.seen = heap.seen;
		}

		Char ch = Actor.findChar(entrance);
		if (ch != null) {
			int n;
			do {
				n = entrance + PathFinder.NEIGHBOURS8[Random.Int(8)];
			} while (!passable[n]);
			ch.pos = n;
			ch.sprite.place(n);
		}

		GameScene.updateMap(entrance);
		Dungeon.observe();

		CellEmitter.get(entrance).start(Speck.factory(Speck.ROCK), 0.07f, 10);
		PixelScene.shake(3, 0.7f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);

		Megu megu = new Megu();
		megu.state = megu.HUNTING;
		megu.pos = cell(CAVE_CX, CAVE_CY - 2);
		if (Actor.findChar(megu.pos) != null || !passable[megu.pos]) megu.pos = cell(CAVE_CX+1, CAVE_CY-2);
		GameScene.add(megu);
		megu.notice();

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
			}
		});
	}

	@Override
	public void unseal() {
		super.unseal();

		set(entrance(), Terrain.ENTRANCE);
		GameScene.updateMap(entrance());
		Dungeon.observe();

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut(5f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.end();
					}
				});
			}
		});
	}

	public Megu megu(){
		for (Mob m : mobs){
			if (m instanceof Megu && m.isAlive()) return (Megu) m;
		}
		return null;
	}

	public Kasumi kasumi(){
		for (Mob m : mobs){
			if (m instanceof Kasumi && m.isAlive()) return (Kasumi) m;
		}
		return null;
	}

	//메구가 쓰러졌다: 카스미가 드릴로 5x5 암반을 뚫고 출구를 만들며 나타난다
	public void meguDown(Megu megu){
		if (phase != PHASE_MEGU) return;
		phase = PHASE_KASUMI;
		clearStrikes();

		for (Mob m : mobs.toArray(new Mob[0])){
			if (m instanceof GeyserRock) ((GeyserRock) m).deactivate();
		}

		for (int c = 0; c < length(); c++){
			if (!inSanctum(c)) continue;
			set(c, c == exitCell() ? Terrain.EXIT : Terrain.EMPTY_SP);
			markDiscoverable(c);
			if (heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(Speck.ROCK), 6);
		}
		GameScene.updateMap();
		Dungeon.observe();
		PixelScene.shake(5, 1.5f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		GLog.w(Messages.get(this, "drill"));

		Kasumi kasumi = new Kasumi();
		kasumi.state = kasumi.HUNTING;
		kasumi.pos = cell(CENTER_X, SANCTUM_TOP + SANCTUM_SIZE - 1);
		GameScene.add(kasumi);
		kasumi.arrive();

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				Music.INSTANCE.fadeOut(0.5f, new Callback() {
					@Override
					public void call() {
						Music.INSTANCE.play(Assets.Music.CAVES_BOSS_FINALE, true);
					}
				});
			}
		});
	}

	public void kasumiDown(Kasumi kasumi){
		finishFight(kasumi.pos);
	}

	private void finishFight(int lastPos){
		if (phase == PHASE_DONE) return;
		phase = PHASE_DONE;
		clearStrikes();
		for (int[] b : bombs.toArray(new int[0][])) removeBombItem(b[0]);
		bombs.clear();

		unseal();
		GameScene.bossSlain();

		//출구까지 길이 막혀 있다면 뚫어 준다
		ensurePathToExit();

		//60% 확률로 2개, 30% 확률로 3개, 10% 확률로 4개 (DM-300과 같음)
		int shards = Random.chances(new float[]{0, 0, 6, 3, 1});
		for (int i = 0; i < shards; i++){
			int ofs;
			do {
				ofs = PathFinder.NEIGHBOURS8[Random.Int(8)];
			} while (!passable[lastPos + ofs]);
			drop(new MetalShard(), lastPos + ofs).sprite.drop(lastPos);
		}

		Badges.validateBossSlain();
		if (Statistics.qualifiedForBossChallengeBadge){
			Badges.validateBossChallengeCompleted();
		}
		Statistics.scoreAlert(3000, "boss");
		Statistics.bossScores[2] += 3000;

		LloydsBeacon beacon = Dungeon.hero.belongings.getItem(LloydsBeacon.class);
		if (beacon != null) {
			beacon.upgrade();
		}

		yellAs("kasumi", "victory_kasumi");
		GLog.p(Messages.get(this, "victory"));
	}

	private void ensurePathToExit(){
		PathFinder.buildDistanceMap(exitCell(), passable);
		if (PathFinder.distance[Dungeon.hero.pos] != Integer.MAX_VALUE) return;
		int c = exitCell();
		int w = width();
		int target = Dungeon.hero.pos;
		while (c != target){
			int dx = Integer.signum(target % w - c % w);
			int dy = Integer.signum(target / w - c / w);
			c += dx + dy*w;
			if (solid[c] && insideDig(c)){
				set(c, Terrain.EMPTY_DECO);
				markDiscoverable(c);
			}
		}
		GameScene.updateMap();
		Dungeon.observe();
	}

	// ===================== 지형 파괴 =====================

	//무너진 칸과 그 주변을 시야로 밝힐 수 있게 한다 (곡괭이로 캔 칸과 같은 처리)
	private void markDiscoverable(int c){
		for (int n : PathFinder.NEIGHBOURS9){
			if (c + n >= 0 && c + n < length()) discoverable[c + n] = true;
		}
	}

	//간헐천 바위가 활성화되면 그 위치가 드러난다
	public void reveal(int c){
		markDiscoverable(c);
		for (int n : PathFinder.NEIGHBOURS9){
			if (c + n >= 0 && c + n < length()) mapped[c + n] = true;
		}
		GameScene.updateFog(c, 2);
	}

	//단단한 타일을 부순다. 폭탄 벽이면 (영웅이 캔 것이 아닌 한) 낙석이 일어난다
	public boolean destroyTerrain(int c, int owner){
		if (!isDiggable(c)) return false;
		if (Actor.findChar(c) instanceof GeyserRock) return false;
		set(c, Terrain.EMPTY_DECO);
		markDiscoverable(c);
		if (heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(Speck.ROCK), 4);
		if (bombWalls.remove(c)){
			bombWallBlast(c, owner);
		}
		return true;
	}

	//폭탄 벽이 터진다: 낙석을 부르고, 5x5 안의 다른 폭탄 벽과 카스미 폭탄을 연쇄로 터뜨린다
	private void bombWallBlast(int c, int owner){
		if (heroFOV[c]){
			CellEmitter.center(c).burst(BlastParticle.FACTORY, 8);
			CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
		}
		bombWallRockfall(c, owner);
		for (int o : new ArrayList<>(bombWalls)){
			if (distance(o, c) <= 2 && bombWalls.contains(o)){
				destroyTerrain(o, owner);
				GameScene.updateMap(o);
			}
		}
		for (int[] b : bombs.toArray(new int[0][])){
			if (bombs.contains(b) && distance(b[0], c) <= 2){
				bombs.remove(b);
				detonate(b[0], true);
			}
		}
	}

	//곡괭이로 캘 수 있는지: 보스전 도중, 5x5 공간 밖의 단단한 타일
	public boolean heroCanMine(int c){
		//바위 더미는 보스전 전후에도 언제든 캘 수 있다
		if (map[c] == Terrain.MINE_BOULDER && insideMap(c)) return true;
		return locked && (phase == PHASE_MEGU || phase == PHASE_KASUMI) && isDiggable(c)
				&& map[c] != Terrain.STATUE;
	}

	//영웅이 곡괭이로 캤다: 폭탄은 안전하게 제거되어 낙석이 일어나지 않는다
	public void onHeroMined(int c){
		if (bombWalls.remove(c)){
			GLog.i(Messages.get(this, "bomb_wall_mined"));
		}
	}

	//폭탄 벽이 무너지며 지오맨서 마지막 페이즈와 같은 방식으로 낙석이 쏟아진다 (반경 6)
	private int bombWallLogTurn = -1;

	private void bombWallRockfall(int center, int owner){
		rockfall(center, owner);
		//연쇄로 여러 개가 터져도 경고는 한 번만
		if (bombWallLogTurn != hazardTurn){
			bombWallLogTurn = hazardTurn;
			GLog.w(Messages.get(this, "bomb_wall"));
		}
	}

	private void rockfall(int center, int owner){
		int range = 6;
		int w = width();
		int cx = center % w, cy = center / w;
		for (int y = cy - range; y <= cy + range; y++){
			for (int x = cx - range; x <= cx + range; x++){
				if (x < 0 || y < 0 || x >= w || y >= height()) continue;
				int c = x + y*w;
				if (!insideMap(c) || solid[c]) continue;
				if (Random.Int(1 + distance(center, c)/2) == 0){
					addStrike(c, 1, ROCK, owner);
				}
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.8f, 0.8f);
	}

	// ===================== 메구 =====================

	//남아 있는 간헐천 바위 중 무작위 하나
	public GeyserRock randomRock(){
		ArrayList<GeyserRock> rocks = new ArrayList<>();
		for (Mob m : mobs){
			if (m instanceof GeyserRock && m.isAlive()) rocks.add((GeyserRock) m);
		}
		return rocks.isEmpty() ? null : Random.element(rocks);
	}

	public GeyserRock nearestRock(int from){
		GeyserRock best = null;
		for (Mob m : mobs){
			if (m instanceof GeyserRock && m.isAlive()){
				if (best == null || trueDistance(m.pos, from) < trueDistance(best.pos, from)) best = (GeyserRock) m;
			}
		}
		return best;
	}

	//메구가 바위로 가는 다음 칸. 벽은 파고 지나갈 수 있다
	public int meguStep(int from, int to){
		boolean[] pass = new boolean[length()];
		for (int c = 0; c < length(); c++){
			pass[c] = (passable[c] || isDiggable(c)) && (Actor.findChar(c) == null || c == to);
		}
		pass[to] = true;
		return PathFinder.getStep(from, to, pass);
	}

	public void meguDig(int c){
		if (destroyTerrain(c, OWNER_MEGU)){
			Sample.INSTANCE.play(Assets.Sounds.MINE, 0.7f);
			GameScene.updateMap();
			Dungeon.observe();
		}
	}

	//메구가 바위를 캐냈다: 그 자리에서 곧바로 간헐천이 터진다
	public void meguMined(Megu megu, GeyserRock rock){
		int c = rock.pos;
		rock.mineOut(megu);
		eruptGeyser(c, megu);
		Dungeon.observe();
	}

	//간헐천 바위가 부서졌다: 누가 부쉈든 그 자리는 10턴마다 분출하는 간헐천 분출구가 된다
	//(벽 속에 있었다면 그 자리가 뚫린다)
	public void rockDestroyed(GeyserRock rock, Object cause){
		int c = rock.pos;
		if (solid[c] && insideDig(c)){
			set(c, Terrain.EMPTY_DECO);
			markDiscoverable(c);
			GameScene.updateMap();
			Dungeon.observe();
		}
		if (phase != PHASE_DONE && !isVent(c)){
			vents.add(new int[]{c, hazardTurn});
		}
		//플레이어가 부수거나 캐내도 그 자리에서 간헐천이 터진다
		//(메구의 채굴은 meguMined()에서 터뜨리고, 카스미의 띠 발파(cause == null)로 부서질 때는 터지지 않는다)
		if (phase != PHASE_DONE && cause != null && !(cause instanceof Megu)){
			eruptGeyser(c);
			Dungeon.observe();
		}
	}

	public void lobFlame(Megu megu, int target){
		if (megu.sprite != null && megu.sprite.parent != null && (megu.sprite.visible || heroFOV[target])){
			megu.sprite.zap(target);
			((MissileSprite) megu.sprite.parent.recycle(MissileSprite.class)).reset(megu.sprite, target, new FlameShot(), new Callback() {
				@Override
				public void call() {
				}
			});
		}
		Sample.INSTANCE.play(Assets.Sounds.BURNING, 0.8f, 0.8f);
	}

	public static class FlameShot extends Item {
		{
			image = ItemSpriteSheet.FIRE_BOMB;
		}
	}

	//간헐천이 솟구쳐 주변에 물을 흩뿌린다 (간헐천 함정과 같은 범위). 캐릭터를 밀어내지는 않고 불만 끈다
	private void eruptGeyser(int c){
		eruptGeyser(c, null);
	}

	//물을 뒤집어쓴 메구는 과열된다 (spare: 방금 바위를 캐낸 메구는 제외)
	private void eruptGeyser(int c, Megu spare){
		if (heroFOV[c]){
			Splash.at(DungeonTilemap.tileCenterToWorld(c), -PointF.PI/2, PointF.PI/2, 0x5bc1e3, 100, 0.01f);
		}
		Sample.INSTANCE.play(Assets.Sounds.GAS, 1f, 0.75f);

		Blob fire = blobs.get(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire.class);
		PathFinder.buildDistanceMap(c, BArray.not(solid, null), 2);
		for (int i = 0; i < PathFinder.distance.length; i++){
			int d = PathFinder.distance[i];
			if (d < 2 || (d == 2 && Random.Int(3) > 0)){
				Char ch = Actor.findChar(i);
				if (ch instanceof Megu && ch != spare && ch.isAlive() && !((Megu) ch).isMining()){
					//메구 발밑의 물은 곧바로 증발한다 (방어막 대신 과열)
					((Megu) ch).overheat();
					if (heroFOV[i]) CellEmitter.get(i).burst(Speck.factory(Speck.STEAM), 6);
				} else {
					setCellToWater(true, i);
				}
				if (fire != null) fire.clear(i);
				if (ch != null && ch.buff(Burning.class) != null) ch.buff(Burning.class).detach();
			}
		}
	}


	// ===================== 카스미 =====================

	//카스미 주변 3x3의 단단한 지형을 즉시 부순다
	public boolean kasumiBreakAround(int pos){
		boolean broke = false;
		for (int n : PathFinder.NEIGHBOURS9){
			if (destroyTerrain(pos + n, OWNER_KASUMI)) broke = true;
		}
		if (broke){
			Sample.INSTANCE.play(Assets.Sounds.MINE, 0.8f, 0.8f);
			GameScene.updateMap();
			Dungeon.observe();
		}
		return broke;
	}

	//폭주한 카스미가 한 칸 움직일 때마다 주변 4칸 안의 빈 칸에 낙석
	public void kasumiRockfall(int pos){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < length(); c++){
			//바로 옆 칸은 카스미가 곧장 부수므로 2칸 이상 떨어진 곳에 떨어뜨린다
			if (distance(c, pos) <= 4 && distance(c, pos) >= 2 && insideMap(c) && passable[c] && !solid[c] && Actor.findChar(c) == null){
				cells.add(c);
			}
		}
		//한 칸 움직일 때마다 낙석이 1~12개 쏟아진다
		Random.shuffle(cells);
		int count = Math.min(cells.size(), Random.NormalIntRange(1, 12));
		for (int i = 0; i < count; i++) addStrike(cells.get(i), 1, ROCK_FRENZY, OWNER_KASUMI);
	}

	//띠 발파. kind 1: 세로 띠, 2: 가로 띠, 3: 맵 전체의 단단한 타일과 간헐천 바위
	public void startBand(int kind){
		int off = Random.Int(6);
		int w = width();
		for (int c = 0; c < length(); c++){
			if (!insideDig(c) && !inSanctum(c)) continue;
			if (c / w < DIG_TOP || c / w > DIG_BOTTOM || c % w < DIG_LEFT || c % w > DIG_RIGHT) continue;
			boolean target;
			if (kind == 1){
				target = ((c % w) + off) % 6 < 3;
			} else if (kind == 2){
				target = ((c / w) + off) % 6 < 3;
			} else {
				target = isDiggable(c) || Actor.findChar(c) instanceof GeyserRock;
			}
			if (target) addStrike(c, BAND_TURNS, BAND, OWNER_KASUMI);
		}
		yellAs("kasumi", kind == 1 ? "band_v" : kind == 2 ? "band_h" : "band_all");
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 0.8f, 0.8f);
		Dungeon.hero.interrupt();
	}

	public void throwBomb(Kasumi kasumi, int target){
		if (solid[target] || !insideMap(target)) return;
		Heap h = drop(new KasumiBomb(), target);
		if (h.sprite != null && kasumi.sprite != null && (kasumi.sprite.visible || heroFOV[target])){
			h.sprite.drop(kasumi.pos);
		}
		bombs.add(new int[]{target, 0});
		if (heroFOV[target]){
			PointF p = DungeonTilemap.raisedTileCenterToWorld(target);
			FloatingText.show(p.x, p.y, target, BOMB_FUSE + "...", CharSprite.WARNING);
		}
	}

	private void removeBombItem(int c){
		Heap h = heaps.get(c);
		if (h == null) return;
		for (Item i : h.items.toArray(new Item[0])){
			if (i instanceof KasumiBomb){
				h.remove(i);
				break;
			}
		}
	}

	//카스미의 시야 밖에서 폭탄을 해체했다
	public void defuseBomb(int c){
		for (int[] b : bombs.toArray(new int[0][])){
			if (b[0] == c){
				bombs.remove(b);
				break;
			}
		}
	}

	private void detonate(int center){
		detonate(center, false);
	}

	//chained: 다른 폭발에 휘말려 터졌다
	private void detonate(int center, boolean chained){
		removeBombItem(center);
		HashSet<Char> hit = new HashSet<>();
		boolean broke = false;
		for (int c = 0; c < length(); c++){
			if (distance(c, center) > 2) continue;
			if (heroFOV[c]){
				CellEmitter.center(c).burst(BlastParticle.FACTORY, 4);
				CellEmitter.get(c).burst(SmokeParticle.FACTORY, 2);
			}
			if (destroyTerrain(c, OWNER_KASUMI)) broke = true;
			Char ch = Actor.findChar(c);
			if (ch == null || hit.contains(ch) || isBossSide(ch)) continue;
			hit.add(ch);
			int dmg = Math.round(Random.NormalIntRange(16, 28) * damageMulti()) - ch.drRoll();
			if (dmg > 0) ch.damage(dmg, new Explosion());
			if (ch == Dungeon.hero) heroHit(OWNER_KASUMI, HIT_SCORE_PENALTY);
		}
		if (broke){
			GameScene.updateMap();
			Dungeon.observe();
		}
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		PixelScene.shake(3, 0.5f);

		//범위 안의 다른 폭탄도 함께 터진다
		for (int[] b : bombs.toArray(new int[0][])){
			if (bombs.contains(b) && distance(b[0], center) <= 2){
				bombs.remove(b);
				detonate(b[0], true);
			}
		}
	}

	//카스미가 던진 폭탄. 주울 수 없고, 카스미가 보지 않을 때 줍기를 시도하면 해체할 수 있다
	public static class KasumiBomb extends Item {
		{
			image = ItemSpriteSheet.TENGU_BOMB;
			unique = true;
		}

		@Override
		public boolean doPickUp(Hero hero, int pos) {
			if (!(Dungeon.level instanceof HotSpringBossLevel)) return false;
			HotSpringBossLevel level = (HotSpringBossLevel) Dungeon.level;
			Kasumi kasumi = level.kasumi();
			if (kasumi != null && kasumi.fieldOfView != null && kasumi.fieldOfView[hero.pos]){
				GLog.w(Messages.get(HotSpringBossLevel.class, "bomb_watched"));
				return false;
			}
			level.defuseBomb(pos);
			GLog.p(Messages.get(HotSpringBossLevel.class, "bomb_defused"));
			Sample.INSTANCE.play(Assets.Sounds.UNLOCK);
			hero.spendAndNext(1f);
			return true;
		}

		@Override
		public String name() {
			return Messages.get(HotSpringBossLevel.class, "bomb_name");
		}

		@Override
		public String desc() {
			return Messages.get(HotSpringBossLevel.class, "bomb_desc");
		}

		@Override
		public boolean isUpgradable() {
			return false;
		}

		@Override
		public boolean isIdentified() {
			return true;
		}
	}

	// ===================== 예고 공격 =====================

	public void addStrike(int cell, int turns, int type, int owner){
		if (cell < 0 || cell >= length() || !insideMap(cell)) return;
		if (type == FLAME || type == ROCK || type == ROCK_FRENZY){
			if (solid[cell]) return;
		}
		for (int[] s : strikes){
			if (s[0] == cell && s[2] == type) return;
		}
		strikes.add(new int[]{cell, turns, type, owner});
		//보이지 않는 암벽 속까지 표시하면 너무 많으므로 생략한다
		if (!solid[cell] || heroFOV[cell] || mapped[cell] || visited[cell]){
			GameScene.targetedCell(cell, strikeColor(type), turns);
		}
	}

	private static int strikeColor(int type){
		switch (type){
			case FLAME: return FLAME_COLOR;
			case BAND: return BAND_COLOR;
			case ROCK: case ROCK_FRENZY: return ROCK_COLOR;
			case GEYSER: case GEYSER_RING: default: return GEYSER_COLOR;
		}
	}

	//한 보스가 예고해 둔 공격만 취소한다
	public void clearStrikesOf(int owner){
		ArrayList<Integer> cancelled = new ArrayList<>();
		for (int[] st : strikes.toArray(new int[0][])){
			if (st[3] == owner){
				strikes.remove(st);
				cancelled.add(st[0]);
			}
		}
		synchronized (TargetedCell.cells){
			for (int c : cancelled){
				boolean still = false;
				for (int[] st : strikes) if (st[0] == c) { still = true; break; }
				TargetedCell tc = TargetedCell.cells.get(c);
				if (!still && tc != null) tc.time = 0;
			}
		}
	}

	private void clearStrikes(){
		strikes.clear();
		synchronized (TargetedCell.cells){
			for (TargetedCell c : TargetedCell.cells.valueList()){
				c.time = 0;
			}
		}
	}

	//레벨이 직접 턴을 진행하기 위한 액터
	public static class HazardActor extends Actor {
		{
			//영웅이 움직인 뒤, 몹보다 먼저
			actPriority = MOB_PRIO+1;
		}

		@Override
		protected boolean act() {
			spend(TICK);
			if (Dungeon.level instanceof HotSpringBossLevel){
				((HotSpringBossLevel) Dungeon.level).hazardTick();
			}
			return true;
		}
	}

	@Override
	public Actor addRespawner() {
		HazardActor a = new HazardActor();
		Actor.add(a);
		return a;
	}

	private void hazardTick(){
		if (phase == PHASE_NONE || phase == PHASE_DONE) return;
		if (Dungeon.hero == null || !Dungeon.hero.isAlive()) return;

		//불러오기 등으로 보스가 모두 사라졌다면 마무리한다
		if (phase == PHASE_KASUMI && kasumi() == null){
			finishFight(Dungeon.hero.pos);
			return;
		}

		hazardTurn++;
		resolveStrikes();

		//카스미의 폭탄: 던진 뒤 3턴이 지나면 저절로 터진다 (카스미 시야 밖에서는 멈춘다)
		Kasumi kasumi = kasumi();
		for (int[] b : bombs.toArray(new int[0][])){
			if (!bombs.contains(b)) continue; //연쇄로 이미 터졌다
			Heap h = heaps.get(b[0]);
			boolean present = false;
			if (h != null) for (Item i : h.items) if (i instanceof KasumiBomb) present = true;
			if (!present){
				bombs.remove(b);
				continue;
			}
			//카스미가 보고 있는 폭탄만 카운트다운이 진행된다
			if (kasumi == null || kasumi.fieldOfView == null
					|| b[0] >= kasumi.fieldOfView.length || !kasumi.fieldOfView[b[0]]){
				continue;
			}
			b[1]++;
			int left = BOMB_FUSE - b[1];
			if (left <= 0){
				bombs.remove(b);
				detonate(b[0]);
			} else if (heroFOV[b[0]]){
				PointF p = DungeonTilemap.raisedTileCenterToWorld(b[0]);
				FloatingText.show(p.x, p.y, b[0], left + "...", CharSprite.WARNING);
			}
		}

		//간헐천 분출구: 8턴마다 분출 (1턴 전에 예고)
		for (int[] v : vents){
			int age = hazardTurn - v[1];
			if (age > 0 && age % GEYSER_PERIOD == GEYSER_PERIOD - 1){
				addStrike(v[0], 1, GEYSER, OWNER_NONE);
			}
		}
	}

	private void resolveStrikes(){
		ArrayList<int[]> firing = new ArrayList<>();
		for (int[] s : strikes.toArray(new int[0][])){
			s[1]--;
			if (s[1] <= 0){
				strikes.remove(s);
				firing.add(s);
			}
		}
		if (firing.isEmpty()) return;

		//터진 칸의 예고 표시는 바로 지운다 (같은 칸에 남은 예고가 있으면 둔다)
		synchronized (TargetedCell.cells){
			for (int[] f : firing){
				boolean still = false;
				for (int[] st : strikes) if (st[0] == f[0]) { still = true; break; }
				TargetedCell tc = TargetedCell.cells.get(f[0]);
				if (!still && tc != null) tc.time = 0;
			}
		}

		HashSet<Char> hit = new HashSet<>();
		boolean flame = false, band = false, rock = false, broke = false;
		ArrayList<Integer> geysers = new ArrayList<>();

		for (int[] s : firing){
			int c = s[0], type = s[2], owner = s[3];
			boolean seen = heroFOV[c];
			Char ch = Actor.findChar(c);
			switch (type){
				case FLAME:
					flame = true;
					if (seen) CellEmitter.get(c).burst(FlameParticle.FACTORY, 6);
					//물 위에 있으면 화염에 피해를 입지 않는다. 물은 33% 확률로 증발한다
					boolean wet = map[c] == Terrain.WATER;
					if (wet && Random.Int(3) == 0){
						set(c, Terrain.EMPTY);
						GameScene.updateMap(c);
						if (seen) CellEmitter.get(c).burst(Speck.factory(Speck.STEAM), 4);
					}
					if (!wet) hitChar(ch, type, owner, hit);
					break;
				case BAND:
					band = true;
					if (seen){
						CellEmitter.center(c).burst(BlastParticle.FACTORY, 4);
						CellEmitter.get(c).burst(SmokeParticle.FACTORY, 2);
					}
					if (ch instanceof GeyserRock){
						((GeyserRock) ch).mineOut(null);
					} else {
						hitChar(ch, type, owner, hit);
					}
					if (destroyTerrain(c, owner)) broke = true;
					break;
				case ROCK: case ROCK_FRENZY:
					rock = true;
					CellEmitter.get(c).start(Speck.factory(Speck.ROCK), 0.07f, 10);
					if (ch != null){
						hitChar(ch, ROCK, owner, hit);
					} else if (map[c] != Terrain.EMPTY_SP && map[c] != Terrain.EXIT && passable[c]
							&& !adjacent(c, entrance()) && !adjacent(c, exitCell())
							&& heaps.get(c) == null && !isVent(c)
							&& Random.Int(3) == 0){
						set(c, Terrain.MINE_BOULDER);
						GameScene.updateMap(c);
					}
					break;
				case GEYSER:
					geysers.add(c);
					break;
			}
		}

		//간헐천은 간헐천 함정처럼 물을 흩뿌리고 주변을 밀어낸다 (벽 충돌 외의 피해는 없다)
		for (int c : geysers){
			eruptGeyser(c);
		}

		if (broke){
			GameScene.updateMap();
			Dungeon.observe();
		}
		if (flame) Sample.INSTANCE.play(Assets.Sounds.BURNING);
		if (band){
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			PixelScene.shake(4, 0.8f);
		}
		if (rock){
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			PixelScene.shake(3, 0.7f);
		}
	}

	private boolean isVent(int c){
		for (int[] v : vents) if (v[0] == c) return true;
		return false;
	}

	//보스 점수: 패턴 공격 200점, 낙석 300점 감점. 카스미의 발파(폭탄, 띠 발파, 낙석)에 맞으면 보스 도전 배지를 받을 수 없다
	public static final int HIT_SCORE_PENALTY = 200;
	public static final int ROCK_SCORE_PENALTY = 300;

	private float damageMulti(){
		return Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 1.25f : 1f;
	}

	//보스와 간헐천 바위는 같은 편이라 패턴 공격에 피해를 입지 않는다
	private static boolean isBossSide(Char ch){
		return ch instanceof Megu || ch instanceof Kasumi || ch instanceof GeyserRock;
	}

	private void heroHit(int owner, int penalty){
		if (penalty > 0){
			Statistics.bossScores[2] -= penalty;
			Statistics.scoreAlert(-penalty, "boss");
		}
		if (owner == OWNER_KASUMI) Statistics.qualifiedForBossChallengeBadge = false;
		Dungeon.hero.interrupt();
	}

	private void hitChar(Char ch, int type, int owner, HashSet<Char> hit){
		if (ch == null || !ch.isAlive() || hit.contains(ch) || isBossSide(ch)) return;
		hit.add(ch);

		switch (type){
			case FLAME: {
				int dmg = Math.round(Random.NormalIntRange(8, 14) * damageMulti()) - ch.drRoll();
				if (dmg > 0) ch.damage(dmg, new Flame());
				if (ch.isAlive()) Buff.affect(ch, Burning.class).reignite(ch, 4f);
				if (ch == Dungeon.hero) heroHit(owner, 0); //화염에는 보스 점수 감소가 없다
				break;
			}
			case BAND: {
				int dmg = Math.round(Random.NormalIntRange(15, 25) * damageMulti()) - ch.drRoll();
				if (dmg > 0) ch.damage(dmg, new Explosion());
				if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, 3f);
				if (ch == Dungeon.hero) heroHit(owner, HIT_SCORE_PENALTY);
				break;
			}
			case ROCK: {
				//지오맨서의 낙석과 같은 피해와 마비
				ch.damage(Math.round(Random.NormalIntRange(6, 12) * damageMulti()), new FallingRock());
				if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, 3f);
				if (ch == Dungeon.hero) heroHit(owner, ROCK_SCORE_PENALTY);
				break;
			}
		}
	}

	//speaker: "kasumi" 또는 "megu"
	public static void yellAs(String speaker, String key){
		GLog.newLine();
		GLog.n("%s: \"%s\" ", Messages.get(HotSpringBossLevel.class, "speaker_" + speaker), Messages.get(HotSpringBossLevel.class, key));
	}

	// ===================== 피해 출처 =====================

	public static class Explosion implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail(this);
			GLog.n(Messages.get(HotSpringBossLevel.class, "explosion_death"));
		}
	}

	public static class Flame implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail(this);
			GLog.n(Messages.get(HotSpringBossLevel.class, "flame_death"));
		}
	}

	public static class Geyser implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail(this);
			GLog.n(Messages.get(HotSpringBossLevel.class, "geyser_death"));
		}
	}

	public static class FallingRock implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail(this);
			GLog.n(Messages.get(HotSpringBossLevel.class, "rock_death"));
		}
	}

	// ===================== 지형 설명 =====================

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get(HotSpringBossLevel.class, "spring_name");
			case Terrain.MINE_BOULDER:
				return Messages.get(HotSpringBossLevel.class, "rock_name");
			case Terrain.WALL_DECO:
				return Messages.get(HotSpringBossLevel.class, "bomb_wall_name");
			case Terrain.EMPTY_SP:
				return Messages.get(HotSpringBossLevel.class, "drill_name");
			case Terrain.EMPTY_DECO:
				return Messages.get(HotSpringBossLevel.class, "dug_name");
			default:
				return super.tileName( tile );
		}
	}

	@Override
	public String tileDesc( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get(HotSpringBossLevel.class, "spring_desc");
			case Terrain.MINE_BOULDER:
				return Messages.get(HotSpringBossLevel.class, "rock_desc");
			case Terrain.WALL:
				return Messages.get(HotSpringBossLevel.class, "wall_desc");
			case Terrain.WALL_DECO:
				return Messages.get(HotSpringBossLevel.class, "bomb_wall_desc");
			case Terrain.EMPTY_SP:
				return Messages.get(HotSpringBossLevel.class, "drill_desc");
			case Terrain.EMPTY_DECO:
				return Messages.get(HotSpringBossLevel.class, "dug_desc");
			case Terrain.ENTRANCE:
				return Messages.get(CavesLevel.class, "entrance_desc");
			case Terrain.EXIT:
				return Messages.get(CityLevel.class, "exit_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		//동굴 지역의 금맥 반짝임(WALL_DECO)은 쓰지 않는다. 이 층의 WALL_DECO는 폭탄 벽이다
		for (int c : bombWalls){
			visuals.add(new BombMark(c));
		}
		visuals.add(new BombRanges());
		return visuals;
	}

	//카스미 폭탄이 터질 5x5 범위를 텐구의 폭탄처럼 연기로 보여 준다
	private class BombRanges extends Group {
		private final java.util.HashMap<Integer, ArrayList<com.watabou.noosa.particles.Emitter>> shown = new java.util.HashMap<>();

		@Override
		public void update() {
			HashSet<Integer> live = new HashSet<>();
			for (int[] b : bombs.toArray(new int[0][])) live.add(b[0]);

			for (Integer c : new ArrayList<>(shown.keySet())){
				if (!live.contains(c)){
					for (com.watabou.noosa.particles.Emitter e : shown.remove(c)) e.killAndErase();
				}
			}
			for (int c : live){
				if (shown.containsKey(c)) continue;
				ArrayList<com.watabou.noosa.particles.Emitter> list = new ArrayList<>();
				for (int i = 0; i < length(); i++){
					if (distance(i, c) > 2 || solid[i]) continue;
					com.watabou.noosa.particles.Emitter e = new com.watabou.noosa.particles.Emitter();
					PointF p = DungeonTilemap.tileToWorld(i);
					e.pos(p.x, p.y, DungeonTilemap.SIZE, DungeonTilemap.SIZE);
					e.pour(SmokeParticle.FACTORY, 0.25f);
					add(e);
					list.add(e);
				}
				shown.put(c, list);
			}
			super.update();
		}
	}

	public boolean isBombWall(int c){
		return bombWalls.contains(c);
	}

	//폭탄 벽의 표식: 붉게 깜빡이는 심지 불빛과 튀는 불꽃
	private static class BombMark extends Group {

		private final int pos;
		private float delay = Random.Float(0.5f);
		private float blink = Random.Float(1f);
		private final PixelParticle light;

		public BombMark(int pos){
			super();
			this.pos = pos;
			PointF p = DungeonTilemap.tileToWorld(pos);
			light = new PixelParticle();
			light.color(0xFF2000);
			light.x = p.x + DungeonTilemap.SIZE/2f;
			light.y = p.y + DungeonTilemap.SIZE/2f;
			light.size(3);
			add(light);
		}

		@Override
		public void update() {
			if (!(Dungeon.level instanceof HotSpringBossLevel) || !((HotSpringBossLevel) Dungeon.level).isBombWall(pos)){
				killAndErase();
				return;
			}
			visible = pos < Dungeon.level.heroFOV.length && Dungeon.level.heroFOV[pos];
			if (!visible) return;

			super.update();

			blink += Game.elapsed;
			float phase = (blink % 1f);
			light.am = phase < 0.5f ? 1f : 0.35f;
			light.size(phase < 0.5f ? 3 : 2);

			if ((delay -= Game.elapsed) <= 0){
				delay = Random.Float(0.3f, 0.7f);
				PointF p = DungeonTilemap.tileToWorld(pos);
				Spark s = (Spark) recycle(Spark.class);
				s.reset(p.x + DungeonTilemap.SIZE/2f + Random.Float(-3, 3), p.y + DungeonTilemap.SIZE/2f + Random.Float(-3, 3));
			}
		}
	}

	public static final class Spark extends PixelParticle {
		public void reset(float x, float y){
			revive();
			this.x = x;
			this.y = y;
			color(Random.Int(2) == 0 ? 0xFF6010 : 0xFFC040);
			speed.set(Random.Float(-6, 6), Random.Float(-14, -6));
			left = lifespan = 0.5f;
		}

		@Override
		public void update() {
			super.update();
			float p = left / lifespan;
			am = p;
			size(p * 2);
		}
	}

	// ===================== 저장 =====================

	private static final String PHASE = "phase";
	private static final String STRIKES = "strikes";
	private static final String BOMBS = "bombs";
	private static final String VENTS = "vents";
	private static final String BOMB_WALLS = "bomb_walls";
	private static final String HAZARD_TURN = "hazard_turn";

	private static int[] flatten(ArrayList<int[]> list, int width){
		int[] flat = new int[list.size()*width];
		for (int i = 0; i < list.size(); i++){
			System.arraycopy(list.get(i), 0, flat, i*width, width);
		}
		return flat;
	}

	private static void unflatten(int[] flat, int width, ArrayList<int[]> into){
		into.clear();
		for (int i = 0; i + width - 1 < flat.length; i += width){
			int[] e = new int[width];
			System.arraycopy(flat, i, e, 0, width);
			into.add(e);
		}
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PHASE, phase);
		bundle.put(STRIKES, flatten(strikes, 4));
		bundle.put(BOMBS, flatten(bombs, 2));
		bundle.put(VENTS, flatten(vents, 2));
		int[] bw = new int[bombWalls.size()];
		int i = 0;
		for (int c : bombWalls) bw[i++] = c;
		bundle.put(BOMB_WALLS, bw);
		bundle.put(HAZARD_TURN, hazardTurn);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		phase = bundle.getInt(PHASE);
		if (bundle.contains(STRIKES)) unflatten(bundle.getIntArray(STRIKES), 4, strikes);
		if (bundle.contains(BOMBS)) unflatten(bundle.getIntArray(BOMBS), 2, bombs);
		if (bundle.contains(VENTS)) unflatten(bundle.getIntArray(VENTS), 2, vents);
		bombWalls.clear();
		if (bundle.contains(BOMB_WALLS)) for (int c : bundle.getIntArray(BOMB_WALLS)) bombWalls.add(c);
		hazardTurn = bundle.getInt(HAZARD_TURN);
	}
}
