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
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Kasumi;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Megu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SmokeParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.GoldOre;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.LloydsBeacon;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;
import com.watabou.utils.SparseArray;

import java.util.ArrayList;

/**
 * 15층 보스전: 게헨나 온천개발부 카스미 & 메구의 터널 발파.
 *
 * 전투 구역은 가로 15칸, 세로 7칸. 카스미가 BLAST_PERIOD턴마다 맨 오른쪽 벽 한 줄을 발파하면
 * 지형 전체가 왼쪽으로 한 칸 밀려나고, 보스가 아닌 캐릭터도 서 있던 땅과 함께 왼쪽으로 밀린다.
 * 오른쪽 끝에는 새 암벽이 들어오고, 밀려난 지형은 왼쪽 안개 속으로 사라진다.
 * 그 뒤 왼쪽 1~3번째 줄에 낙석이 떨어진다.
 * rushEvery()번 발파할 때마다 rushTurns()턴 동안 매 턴 발파하고 (연속 발파),
 * sweepPeriod()턴마다 가로줄을 한 줄씩 차례로 발파한다.
 */
public class HotSpringBossLevel extends Level {

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;

		//좁은 터널 전체가 한눈에 보이도록
		if (!Dungeon.isChallenged(Challenges.DARKNESS)) viewDistance = 16;
	}

	public static final int WIDTH = 22;
	public static final int HEIGHT = 9;

	//전투 구역 (양 끝 포함)
	public static final int ARENA_LEFT = 4, ARENA_RIGHT = 18, ARENA_TOP = 1, ARENA_BOTTOM = 7;
	public static final int MID_Y = 4;
	//전투 전 대기 공간: 전투 구역 왼쪽의 3x3 빈 공간, 가운데에 올라가는 계단이 있다
	//영웅이 이곳을 나가 전투 구역에 들어서면 전투가 시작되고, 이곳은 벽으로 막힌다
	public static final int LOBBY_LEFT = 1, LOBBY_RIGHT = ARENA_LEFT - 1, LOBBY_TOP = MID_Y - 1, LOBBY_BOTTOM = MID_Y + 1;
	//출구 공간: 맨 오른쪽 암벽 자리부터의 3x3 공간, 가운데에 내려가는 계단이 있다. 전투가 끝나야 열린다
	public static final int EXIT_ROOM_LEFT = ARENA_RIGHT, EXIT_ROOM_RIGHT = ARENA_RIGHT + 2;

	public static final int PHASE_NONE  = 0;
	public static final int PHASE_FIGHT = 1;
	public static final int PHASE_DONE  = 2;
	private int phase = PHASE_NONE;

	//발파 주기(턴), 새 암벽의 장식 벽 비율, 발파 때 아이템/바위가 나올 확률, 왼쪽 낙석 확률
	public static final int BLAST_PERIOD = 4;
	//새 암벽 7칸 중 한 칸이 장식 벽이 될 확률 (장식 벽을 발파하면 그 자리에 금화가 떨어진다)
	private static final float DECO_CHANCE = 0.2f;
	//위아래 벽 줄의 칸 하나가 장식 벽이 될 확률 (이 벽은 발파되지 않으므로 금은 나오지 않는다)
	private static final float BORDER_DECO_CHANCE = 0.15f;
	private static final float ROCK_CHANCE = 1f;
	private static final float[] FALL_CHANCE = {1f, 0.5f, 1/3f}; //왼쪽 1, 2, 3번째 줄

	public static final int ROCK_COLOR  = 0xC08040;
	public static final int BLAST_COLOR = 0xFF7A00;
	public static final int FLAME_COLOR = 0xFF2A10;

	private int cycle = 0;
	private ArrayList<Integer> pendingFalls = new ArrayList<>();
	//물이 생긴 뒤 지난 턴 수. WATER_STABLE_TURNS턴이 지나면 매 턴 EVAPORATE_CHANCE 확률로 증발한다
	private int[] waterAge = new int[0];
	public static final int WATER_STABLE_TURNS = 4;
	private static final float EVAPORATE_CHANCE = 1/3f;

	private int[] waterAge(){
		if (waterAge.length != length()) waterAge = new int[length()];
		return waterAge;
	}

	// ===================== 좌표 =====================

	public int cell(int x, int y){
		return x + y*width();
	}

	//전투 구역의 n번째 세로줄 (왼쪽부터 1)
	public static int colX(int n){
		return ARENA_LEFT + n - 1;
	}

	public static int entranceCell(){
		return (LOBBY_LEFT + LOBBY_RIGHT)/2 + MID_Y*WIDTH;
	}

	public boolean inLobby(int c){
		if (c < 0 || c >= length()) return false;
		int x = c % width(), y = c / width();
		return x >= LOBBY_LEFT && x <= LOBBY_RIGHT && y >= LOBBY_TOP && y <= LOBBY_BOTTOM;
	}

	//대기 공간을 바닥으로 깔고 가운데에 계단을 둔다
	private void openLobby(){
		for (int c = 0; c < length(); c++){
			if (inLobby(c)) set(c, Terrain.EMPTY);
		}
		set(entranceCell(), Terrain.ENTRANCE);
	}

	public static int exitCell(){
		return (EXIT_ROOM_LEFT + EXIT_ROOM_RIGHT)/2 + MID_Y*WIDTH;
	}

	//출구 공간 (맨 오른쪽 암벽의 가운데 3칸 포함)
	public boolean inExitRoom(int c){
		if (c < 0 || c >= length()) return false;
		int x = c % width(), y = c / width();
		return x >= ARENA_RIGHT && x <= EXIT_ROOM_RIGHT && y >= LOBBY_TOP && y <= LOBBY_BOTTOM;
	}

	public static int kasumiCell(){
		return colX(13) + MID_Y*WIDTH;
	}

	public boolean inArena(int c){
		if (c < 0 || c >= length()) return false;
		int x = c % width(), y = c / width();
		return x >= ARENA_LEFT && x <= ARENA_RIGHT && y >= ARENA_TOP && y <= ARENA_BOTTOM;
	}

	public int arenaCol(int c){
		return c % width() - ARENA_LEFT + 1;
	}

	//전투 중 전투 구역 왼쪽의 줄(대기 공간 포함)은 지나갈 수 없고 안개로 덮인다
	//밀려난 지형은 전투 구역 바로 왼쪽 줄(FOG_EDGE_X)을 지나 사라진다
	public static final int FOG_COLS = ARENA_LEFT;
	public static final int FOG_EDGE_X = ARENA_LEFT - 1;

	public boolean inFogEdge(int c){
		if (c < 0 || c >= length()) return false;
		int x = c % width(), y = c / width();
		return x == FOG_EDGE_X && y >= ARENA_TOP && y <= ARENA_BOTTOM;
	}

	private void applyFogEdge(){
		if (phase != PHASE_FIGHT) return;
		for (int x = 0; x < FOG_COLS; x++){
			for (int y = 0; y < height(); y++){
				int c = cell(x, y);
				passable[c] = false;
				avoid[c] = false;
				discoverable[c] = false;
				visited[c] = mapped[c] = false;
			}
		}
	}

	@Override
	public void buildFlagMaps() {
		super.buildFlagMaps();
		applyFogEdge();
	}

	@Override
	public void cleanWalls() {
		super.cleanWalls();
		applyFogEdge();
	}

	public boolean fighting(){
		return phase == PHASE_FIGHT;
	}

	// ===================== 기본 =====================

	@Override
	public void playLevelMusic() {
		if (locked){
			Music.INSTANCE.play(Assets.Music.CAVES_BOSS, true);
		} else if (phase == PHASE_NONE){
			Music.INSTANCE.end();
		} else {
			Music.INSTANCE.playTracks(CavesLevel.CAVES_TRACK_LIST, CavesLevel.CAVES_TRACK_CHANCES, false);
		}
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_HOTSPRING;
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		visuals.add( new GoldVeins() );
		return visuals;
	}

	//금맥(WALL_DECO) 반짝임. 지형이 밀리면서 금맥 칸이 계속 바뀌므로
	//칸마다 고정된 Vein 대신 매 프레임 현재 지도의 WALL_DECO 칸에서 파티클을 만든다
	private static class GoldVeins extends Group {

		//칸 하나에서 파티클이 나오는 평균 간격(초), 동굴층 Vein과 비슷하게 맞춤
		private static final float AVG_DELAY = 0.5f;

		@Override
		public void update() {
			super.update();
			Level level = Dungeon.level;
			if (level == null) return;
			float chance = Game.elapsed / AVG_DELAY;
			for (int i = 0; i < level.length(); i++) {
				if (level.map[i] != Terrain.WALL_DECO) continue;
				if (i >= level.heroFOV.length || !level.heroFOV[i]) continue;
				if (Random.Float() >= chance) continue;
				PointF p = DungeonTilemap.tileToWorld( i );
				((CavesLevel.Sparkle)recycle( CavesLevel.Sparkle.class )).reset(
						p.x + Random.Float( DungeonTilemap.SIZE ),
						p.y + Random.Float( DungeonTilemap.SIZE ) );
			}
		}
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_HOTSPRING;
	}

	// ===================== 지형 생성 =====================

	@Override
	protected boolean build() {
		setSize(WIDTH, HEIGHT);

		Painter.fill(this, 0, 0, WIDTH, HEIGHT, Terrain.WALL);
		for (int x = ARENA_LEFT; x < ARENA_RIGHT; x++){
			for (int y = ARENA_TOP; y <= ARENA_BOTTOM; y++){
				map[cell(x, y)] = Random.Int(6) == 0 ? Terrain.EMPTY_DECO : Terrain.EMPTY;
			}
		}
		fillWallColumn(map);
		for (int x = 1; x < WIDTH; x++) fillBorderWalls(map, x);
		placeStartWater();

		for (int c = 0; c < length(); c++){
			if (inLobby(c)) map[c] = Terrain.EMPTY;
		}
		map[entranceCell()] = Terrain.ENTRANCE;
		transitions.add(new LevelTransition(this, entranceCell(), LevelTransition.Type.REGULAR_ENTRANCE));
		//출구는 전투가 끝나면 맨 오른쪽 암벽 뒤의 출구 공간에 열린다
		transitions.add(new LevelTransition(this, exitCell(), LevelTransition.Type.REGULAR_EXIT));
		return true;
	}

	//시작 지점에서 메구 바로 앞까지 구불구불 이어지는 물길을 하나 깔고, 작은 물웅덩이를 몇 개 흩뿌린다
	//(물 위에서는 메구의 화염에 피해를 입지 않으므로, 처음부터 피할 길이 하나는 있다)
	private void placeStartWater(){
		int y = MID_Y;
		int endX = colX(Megu.HOME_COL) - 1;
		for (int x = ARENA_LEFT; x <= endX; x++){
			map[cell(x, y)] = Terrain.WATER;
			if (x == endX) break;
			int ny = y + Random.IntRange(-1, 1);
			ny = Math.max(ARENA_TOP, Math.min(ARENA_BOTTOM, ny));
			if (ny != y){
				//대각선으로만 이어지지 않도록 꺾이는 칸도 채운다
				map[cell(x, ny)] = Terrain.WATER;
				y = ny;
			}
		}
		map[cell(endX, MID_Y)] = Terrain.WATER;
		for (int yy = Math.min(y, MID_Y); yy <= Math.max(y, MID_Y); yy++){
			map[cell(endX, yy)] = Terrain.WATER;
		}

		int pools = Random.IntRange(2, 4);
		for (int i = 0; i < pools; i++){
			int px = Random.IntRange(ARENA_LEFT + 1, ARENA_RIGHT - 3);
			int py = Random.IntRange(ARENA_TOP, ARENA_BOTTOM);
			for (int n : PathFinder.NEIGHBOURS9){
				int c = cell(px, py) + n;
				if (inArena(c) && c % width() < ARENA_RIGHT && Random.Int(3) > 0) map[c] = Terrain.WATER;
			}
		}

		//처음 깔린 물은 START_WATER_STABLE_TURNS턴 동안 증발하지 않는다
		int[] age = waterAge();
		for (int c = 0; c < length(); c++){
			if (map[c] == Terrain.WATER) age[c] = WATER_STABLE_TURNS - START_WATER_STABLE_TURNS;
		}
	}

	public static final int START_WATER_STABLE_TURNS = 6;

	//맨 오른쪽 줄을 새 암벽으로 채운다 (DECO_CHANCE 확률로 한 칸이 장식 벽이 된다)
	private void fillWallColumn(int[] m){
		for (int y = ARENA_TOP; y <= ARENA_BOTTOM; y++){
			m[cell(ARENA_RIGHT, y)] = Terrain.WALL;
		}
		if (Random.Float() < DECO_CHANCE){
			m[cell(ARENA_RIGHT, Random.IntRange(ARENA_TOP, ARENA_BOTTOM))] = Terrain.WALL_DECO;
		}
	}

	//위아래 벽 줄의 x열을 새 벽으로 채운다 (각 칸이 BORDER_DECO_CHANCE 확률로 장식 벽이 된다)
	//맨 왼쪽(x=0) 벽은 건드리지 않는다
	private void fillBorderWalls(int[] m, int x){
		m[cell(x, 0)] = Random.Float() < BORDER_DECO_CHANCE ? Terrain.WALL_DECO : Terrain.WALL;
		m[cell(x, HEIGHT - 1)] = Random.Float() < BORDER_DECO_CHANCE ? Terrain.WALL_DECO : Terrain.WALL;
	}

	@Override
	protected void createMobs() {
	}

	@Override
	protected void createItems() {
		Random.pushGenerator(Random.Long());
			ArrayList<Item> bonesItems = Bones.get();
			if (bonesItems != null) {
				int pos;
				do {
					pos = randomRespawnCell(null);
				} while (pos == entrance() || pos == -1);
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
			if (passable[cell] && Actor.findChar(cell) == null){
				candidates.add(cell);
			}
		}
		return candidates.isEmpty() ? -1 : Random.element(candidates);
	}

	@Override
	public void occupyCell(Char ch) {
		if (ch == Dungeon.hero && !locked && phase == PHASE_NONE && inArena(ch.pos)){
			seal();
		}
		super.occupyCell(ch);

	}

	// ===================== 전투 시작과 끝 =====================

	//전투 시작 전에 바닥에 떨어져 있던 아이템. 전투가 끝나면 올라가는 계단 주변에 다시 떨어뜨린다
	private ArrayList<Item> storedItems = new ArrayList<>();

	//바닥의 아이템을 모두 보관한다. 불이 붙은 폭탄은 그대로 남아서 터진다
	private void storeItems(){
		for (Heap heap : new ArrayList<>(heaps.valueList())){
			ArrayList<Item> lit = new ArrayList<>();
			for (Item item : heap.items){
				if (item instanceof Bomb && ((Bomb) item).fuse != null) lit.add(item);
				else storedItems.add(item);
			}
			if (lit.isEmpty()){
				heap.destroy();
			} else if (lit.size() < heap.items.size()){
				heap.items.retainAll(lit);
				if (heap.sprite != null) heap.sprite.view(heap).place(heap.pos);
			}
		}
	}

	private void returnStoredItems(){
		//아이템이 떨어지면서 식물을 밟지 않도록, 가능하면 식물이 없는 칸을 고른다
		ArrayList<Integer> cells = new ArrayList<>();
		for (int i : PathFinder.NEIGHBOURS8){
			if (plants.get(entrance() + i) == null) cells.add(entrance() + i);
		}
		for (Item item : storedItems){
			int cell = cells.isEmpty() ? entrance() + PathFinder.NEIGHBOURS8[Random.Int(8)] : Random.element(cells);
			drop(item, cell);
		}
		storedItems.clear();
	}

	@Override
	public ArrayList<Item> getItemsToPreserveFromSealedResurrect() {
		ArrayList<Item> items = super.getItemsToPreserveFromSealedResurrect();
		items.addAll(storedItems);
		return items;
	}

	@Override
	public void seal() {
		super.seal();
		Statistics.qualifiedForBossChallengeBadge = true;
		phase = PHASE_FIGHT;
		cycle = 0;

		int entrance = entrance();
		storeItems();
		//대기 공간이 무너져 막힌다. 그 안의 캐릭터와 남은 아이템(불이 붙은 폭탄)은 전투 구역 입구로 옮긴다
		for (int c = 0; c < length(); c++){
			if (!inLobby(c)) continue;
			set(c, Terrain.WALL);
			Heap heap = heaps.get(c);
			if (heap != null){
				int n = cell(ARENA_LEFT, MID_Y);
				while (!heap.isEmpty()) drop(heap.pickUp(), n).seen = heap.seen;
				heap.destroy();
			}
			Char ch = Actor.findChar(c);
			if (ch != null) {
				int n = nearestFree(cell(ARENA_LEFT, MID_Y), ARENA_LEFT);
				ch.pos = n;
				if (ch.sprite != null) ch.sprite.place(n);
			}
		}

		applyFogEdge();
		GameScene.updateMap();
		Dungeon.observe();

		CellEmitter.get(entrance).start(Speck.factory(Speck.ROCK), 0.07f, 10);
		PixelScene.shake(3, 0.7f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);

		Kasumi kasumi = new Kasumi();
		kasumi.state = kasumi.HUNTING;
		kasumi.pos = kasumiCell();
		GameScene.add(kasumi);
		kasumi.updateGuardVisual();

		Megu megu = new Megu();
		megu.state = megu.HUNTING;
		megu.pos = cell(colX(Megu.HOME_COL), MID_Y);
		GameScene.add(megu);
		megu.notice();
		BossHealthBar.assignBoss(megu);

		yellAs("kasumi", "intro_kasumi");
		yellAs("megu", "intro_megu");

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

		//안개 줄을 원래의 벽으로 되돌린다
		for (int x = 0; x < FOG_COLS; x++){
			for (int y = 0; y < height(); y++){
				int c = cell(x, y);
				set(c, Terrain.WALL);
				discoverable[c] = true;
			}
		}
		openLobby();
		int inside = cell(ARENA_LEFT, MID_Y);
		if (solid[inside]) set(inside, Terrain.EMPTY);
		GameScene.updateMap();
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

	//바위를 지나갈 수 있다고 치고 영웅에서 target까지의 최단 경로를 찾아, 그 경로 위의 바위를 부순다
	private void clearPathTo(int target){
		if (Dungeon.hero == null) return;
		boolean[] pass = passable.clone();
		for (int c = 0; c < length(); c++){
			if (map[c] == Terrain.MINE_BOULDER) pass[c] = true;
		}
		pass[target] = true;
		PathFinder.Path path = PathFinder.find(Dungeon.hero.pos, target, pass);
		if (path == null) return;
		for (int c : path){
			if (map[c] == Terrain.MINE_BOULDER){
				set(c, Terrain.EMPTY_DECO);
				CellEmitter.get(c).burst(Speck.factory(Speck.ROCK), 6);
			}
		}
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

	public void meguDown(){
		Kasumi k = kasumi();
		if (k != null){
			BossHealthBar.assignBoss(k);
			yellAs("kasumi", "megu_down");
			k.updateGuardVisual();
		}
		startSolo(k);
	}

	public void kasumiDown(int lastPos){
		if (phase == PHASE_DONE) return;
		phase = PHASE_DONE;
		clearMarkers();
		clearBombs();
		pendingFalls.clear();

		//출구가 열린다: 맨 오른쪽 암벽의 가운데 3칸이 무너지고, 그 뒤의 출구 공간과 내려가는 계단이 드러난다
		for (int c = 0; c < length(); c++){
			if (inExitRoom(c)) set(c, Terrain.EMPTY);
		}
		set(exitCell(), Terrain.EXIT);
		//처음에 벽 속이던 칸은 탐색할 수 없게 되어 있으므로, 출구 공간과 그 둘레 벽을 다시 탐색할 수 있게 한다
		for (int c = 0; c < length(); c++){
			if (!inExitRoom(c)) continue;
			for (int n : PathFinder.NEIGHBOURS9){
				if (c + n >= 0 && c + n < length()) discoverable[c + n] = true;
			}
		}
		for (int y = LOBBY_TOP; y <= LOBBY_BOTTOM; y++){
			CellEmitter.get(cell(ARENA_RIGHT, y)).burst(Speck.factory(Speck.ROCK), 10);
		}
		GameScene.updateMap();

		unseal();
		//영웅이 양쪽 계단에 갈 수 있도록, 가는 길을 막고 있는 바위만 부순다
		clearPathTo(entrance());
		clearPathTo(exitCell());
		returnStoredItems();
		GameScene.updateMap();
		Dungeon.observe();
		GameScene.bossSlain();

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

		GLog.i(Messages.get(this, "victory"));
	}

	// ===================== 카스미의 발파 주기 =====================

	//카스미가 매 턴 부른다.
	//1턴째에 왼쪽 낙석을 예고하고 (첫 발파 주기에는 예고하지 않는다), 발파 1턴 전에 맨 오른쪽 줄을 표시하고,
	//BLAST_PERIOD턴째에 발파 -> 지형 이동 (캐릭터도 함께 밀린다) -> 왼쪽 낙석 순서로 처리한다
	public void kasumiTurn(Kasumi kasumi){
		if (phase != PHASE_FIGHT) return;

		//메구가 쓰러진 뒤에는 행동 양식이 바뀐다
		if (!solo && megu() == null) startSolo(kasumi);
		if (solo){
			soloTurn(kasumi);
			return;
		}

		//가로줄 발파: sweepPeriod()턴마다, 영웅이 있는 쪽 끝 줄부터 한 줄씩 차례로 터진다
		if (pendingSweep) tickSweepLead();
		if (sweepIndex >= 0){
			sweepRow(sweepRows[sweepIndex]);
			markSweepRow(sweepIndex + 1, 1);
			sweepIndex++;
			if (sweepIndex >= sweepRows.length) sweepIndex = -1;
		}
		sweepCd--;
		if (sweepCd <= 0 && sweepIndex < 0){
			sweepCd = sweepPeriod();
			startSweep(kasumi);
		}

		//연속 발파: rushTurns()턴 동안 매 턴 벽을 파고, 지형 이동과 왼쪽 낙석도 매 턴 일어난다
		if (rushTurns > 0){
			rushTurns--;
			blastRightColumn(kasumi);
			scroll(true);
			leftRockfall();
			//다음 턴에도 연속 발파이면 바로 다음 낙석을 예고한다
			if (rushTurns > 0){
				telegraph(1);
				markBlastColumn();
			}
			else cycle = 0;
			return;
		}

		cycle++;
		//전투가 시작되자마자 입구 쪽에 낙석이 떨어지지 않도록, 왼쪽 낙석은 첫 발파 이후 주기부터 예고한다
		if (cycle == 1 && blastCount > 0){
			telegraph(BLAST_PERIOD - 1);
		} else if (cycle == BLAST_PERIOD - 1){
			markBlastColumn();
		} else if (cycle >= BLAST_PERIOD){
			cycle = 0;
			blastRightColumn(kasumi);
			//캐릭터도 지형과 함께 왼쪽으로 밀린 뒤에 왼쪽 낙석이 떨어진다 (예고 표시는 화면 기준이다)
			scroll(true);
			leftRockfall();
			blastCount++;
			if (blastCount % rushEvery() == 0){
				rushTurns = rushTurns();
				telegraph(1);
				markBlastColumn();
				yellAs("kasumi", "rush");
				if (kasumi != null && kasumi.sprite != null){
					kasumi.sprite.showStatus(CharSprite.WARNING, Messages.get(this, "rush_status"));
				}
			}
		}
	}


	// ===================== 메구가 쓰러진 뒤의 카스미 =====================
	//발파(페이즈별 SOLO_DIG_TURNS턴, 매 턴 발파 -> 지형 이동 -> 왼쪽 낙석) -> 터널 전체 낙석 -> soloRestTurns()턴 휴식을 반복한다
	//페이즈는 카스미의 체력 33% 구간마다 바뀌고, 페이즈가 오를수록 발파가 길어지고 터널 전체 낙석이 많아진다
	//발파를 bombEvery()번 할 때마다 파낸 줄 7칸 중 한 곳에 폭탄을 던진다 (bombFuseMin()~bombFuseMax()턴 카운트다운 뒤 반경 BOMB_RADIUS 폭발)

	//보스 강화 도전에서는 발파가 2턴 길어진다
	public static final int[] SOLO_DIG_TURNS = {8, 10, 12};
	public static final int STRONG_EXTRA_DIG = 2;
	//보스 강화 도전에서는 6턴
	public static int soloRestTurns(){ return strong() ? 6 : 8; }
	public static int bombEvery(){ return strong() ? 4 : 5; }
	public static int bombFuseMin(){ return strong() ? 3 : 4; }
	public static int bombFuseMax(){ return strong() ? 6 : 8; }
	public static final int BOMB_RADIUS = 2;

	private static final int SOLO_DIG  = 0;
	private static final int SOLO_REST = 1;

	private boolean solo = false;
	private int soloState = SOLO_DIG;
	private int soloTurns = 0;
	private int soloDigs = 0;

	//카스미의 페이즈 (1~3). 체력 33% 구간마다 오른다
	private static int kasumiPhase(Kasumi k){
		if (k == null) return 1;
		if (k.HP * 3 > k.HT * 2) return 1;
		if (k.HP * 3 > k.HT) return 2;
		return 3;
	}

	private void startSolo(Kasumi k){
		if (solo || phase != PHASE_FIGHT) return;
		solo = true;
		//메구와 함께 쓰던 패턴은 모두 멈춘다
		clearMarkers();
		pendingFalls.clear();
		pendingSweep = false;
		sweepIndex = -1;
		rushTurns = 0;
		cycle = 0;
		soloDigs = 0;
		startSoloDig(k);
	}

	private void startSoloDig(Kasumi k){
		soloState = SOLO_DIG;
		soloTurns = SOLO_DIG_TURNS[kasumiPhase(k) - 1] + (strong() ? STRONG_EXTRA_DIG : 0);
		telegraph(1);
		markBlastColumn();
		markDigBlast();
		yellAs("kasumi", "solo_dig");
		if (k != null && k.sprite != null){
			k.sprite.showStatus(CharSprite.WARNING, Messages.get(this, "rush_status"));
		}
	}

	private void soloTurn(Kasumi k){
		if (soloState == SOLO_DIG){
			soloTurns--;
			blastRightColumn(k);
			digBlast();
			scroll(true);
			leftRockfall();
			soloDigs++;
			if (soloDigs % bombEvery() == 0) throwBomb(k);
			if (soloTurns > 0){
				telegraph(1);
				markBlastColumn();
				markDigBlast();
			} else {
				tunnelRockfall(k);
				soloState = SOLO_REST;
				soloTurns = soloRestTurns();
			}
		} else {
			soloTurns--;
			if (soloTurns <= 0) startSoloDig(k);
		}
	}

	//지오맨서처럼 영웅 주변일수록 높은 확률로 터널 전체에 낙석이 떨어진다. 영웅 바로 옆 한 칸은 안전하다
	//페이즈가 오를수록 먼 곳에도 잘 떨어진다
	private void tunnelRockfall(Kasumi k){
		Char hero = Dungeon.hero;
		if (k == null || hero == null || !hero.isAlive()) return;
		int center = hero.pos;
		int spread = kasumiPhase(k);

		int safe = -1;
		ArrayList<Integer> safeCands = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8){
			int c = center + n;
			if (inArena(c) && !solid[c] && Actor.findChar(c) == null) safeCands.add(c);
		}
		if (!safeCands.isEmpty()) safe = Random.element(safeCands);

		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < length(); c++){
			if (!inArena(c) || solid[c] || c == safe) continue;
			Char ch = Actor.findChar(c);
			if (ch != null && isBoss(ch)) continue;
			if (Random.Int(1 + distance(center, c) / spread) == 0) cells.add(c);
		}
		if (cells.isEmpty()) return;

		//이동이나 공격이 느린 영웅을 지나치게 벌하지 않도록 (지오맨서와 같다)
		float delay = com.watabou.utils.GameMath.gate(Actor.TICK, (int)Math.ceil(hero.cooldown()), 3*Actor.TICK);
		for (int c : cells) GameScene.targetedCell(c, ROCK_COLOR, delay);
		Buff.append(k, TunnelRockFall.class, delay).setRockPositions(cells);
		yellAs("kasumi", "solo_quake");
		k.swingAt(center);
		PixelScene.shake(1, 0.5f);
	}

	//낙석에 깔린 아이템은 (폭탄 포함) 모두 사라진다
	private static void crushItems(int cell){
		Level l = Dungeon.level;
		Heap h = l.heaps.get(cell);
		if (h == null) return;
		h.destroy();
		if (l instanceof HotSpringBossLevel) ((HotSpringBossLevel) l).refreshBombSmoke();
	}

	public static class TunnelRockFall extends com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DelayedRockFall {
		@Override
		public void affectChar(Char ch) {
			crushItems(ch.pos);
			if (isBoss(ch)) return;
			int dmg = Math.round(Random.NormalIntRange(6, 12) * damageMulti());
			ch.damage(dmg, new FallingRock());
			if (ch == Dungeon.hero){
				Dungeon.hero.interrupt();
				hitPenalty();
			}
			if (ch.isAlive()) Buff.prolong(ch, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis.class, 3);
		}

		@Override
		public void affectCell(int cell) {
			crushItems(cell);
			Level l = Dungeon.level;
			//전투가 끝난 뒤에 떨어지는 낙석은 바위를 남기지 않는다
			if (l instanceof HotSpringBossLevel && ((HotSpringBossLevel) l).fighting()
					&& ((HotSpringBossLevel) l).inArena(cell)
					&& !l.solid[cell] && Random.Int(3) == 0){
				Level.set(cell, Terrain.MINE_BOULDER);
				GameScene.updateMap(cell);
			}
		}
	}

	//방금 파낸 줄(지형 이동 뒤에는 맨 오른쪽에서 한 칸 왼쪽) 7칸 중 한 곳에 폭탄을 던진다
	//발파할 때 파내는 암벽 바로 앞, 걸을 수 있는 맨 오른쪽 줄 전체가 폭발에 휘말린다
	private void markDigBlast(){
		for (int y = ARENA_TOP; y <= ARENA_BOTTOM; y++){
			GameScene.targetedCell(cell(ARENA_RIGHT - 1, y), BLAST_COLOR, 1);
		}
	}

	private void digBlast(){
		for (int y = ARENA_TOP; y <= ARENA_BOTTOM; y++){
			int c = cell(ARENA_RIGHT - 1, y);
			clearMarker(c);
			if (heroFOV[c]){
				CellEmitter.center(c).burst(BlastParticle.FACTORY, 10);
				CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
			}
			Char ch = Actor.findChar(c);
			if (ch != null && ch.isAlive() && !isBoss(ch)){
				int dmg = Math.round(Random.NormalIntRange(DIG_BLAST_MIN, DIG_BLAST_MAX) * damageMulti()) - ch.drRoll();
				if (dmg > 0) ch.damage(dmg, new Explosion());
				if (ch == Dungeon.hero){
					Dungeon.hero.interrupt();
					hitPenalty();
				}
			}
		}
	}

	public static final int DIG_BLAST_MIN = 10, DIG_BLAST_MAX = 18;

	private void throwBomb(Kasumi k){
		ArrayList<Integer> cands = new ArrayList<>();
		for (int y = ARENA_TOP; y <= ARENA_BOTTOM; y++){
			int c = cell(ARENA_RIGHT - 1, y);
			if (!solid[c]) cands.add(c);
		}
		if (cands.isEmpty()) return;
		int c = Random.element(cands);
		KasumiBomb b = new KasumiBomb();
		b.timer = Random.IntRange(bombFuseMin(), bombFuseMax());
		Heap h = drop(b, c);
		if (h.sprite != null) h.sprite.drop(c);
		showBombCount(c, b.timer);
		refreshBombSmoke();
		if (k != null) k.swingAt(c);
		yellAs("kasumi", "bomb");
	}

	//폭탄 폭발: 반경 BOMB_RADIUS 안의 보스가 아닌 캐릭터는 피해를 입고, 바위는 모두 부서진다
	public void bombBlast(int center){
		boolean any = false;
		for (int c = 0; c < length(); c++){
			if (!inArena(c) || distance(center, c) > BOMB_RADIUS) continue;
			if (heroFOV[c]){
				CellEmitter.center(c).burst(BlastParticle.FACTORY, 10);
				CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
			}
			if (map[c] == Terrain.MINE_BOULDER){
				set(c, Terrain.EMPTY_DECO);
				GameScene.updateMap(c);
				any = true;
			}
			Char ch = Actor.findChar(c);
			if (ch != null && ch.isAlive() && !isBoss(ch)){
				int dmg = Math.round(Random.NormalIntRange(12, 20) * damageMulti()) - ch.drRoll();
				if (dmg > 0) ch.damage(dmg, new Explosion());
				if (ch == Dungeon.hero){
					Dungeon.hero.interrupt();
					hitPenalty();
				}
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		PixelScene.shake(3, 0.5f);
		if (any) Dungeon.observe();
	}

	//카스미의 폭탄. 텐구의 폭탄처럼 카운트다운 뒤에 터진다. 지형과 함께 밀리고, 주울 수 없다
	public static class KasumiBomb extends Item {

		{
			image = com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.TENGU_BOMB;
			unique = true;
		}

		public int timer = 4;

		@Override
		public boolean doPickUp(Hero hero, int pos) {
			GLog.w(Messages.get(KasumiBomb.class, "too_hot"));
			return false;
		}

		@Override
		public boolean isUpgradable() {
			return false;
		}

		@Override
		public boolean isIdentified() {
			return true;
		}

		@Override
		public com.watabou.noosa.particles.Emitter emitter() {
			com.watabou.noosa.particles.Emitter emitter = new com.watabou.noosa.particles.Emitter();
			emitter.pos(7.5f, 3.5f);
			emitter.fillTarget = false;
			emitter.pour(SmokeParticle.SPEW, 0.05f);
			return emitter;
		}

		private static final String TIMER = "timer";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(TIMER, timer);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			timer = bundle.getInt(TIMER);
		}
	}

	private void showBombCount(int pos, int n){
		PointF p = DungeonTilemap.raisedTileCenterToWorld(pos);
		FloatingText.show(p.x, p.y, pos, n + "...", CharSprite.WARNING);
	}

	//매 턴 폭탄의 카운트다운을 줄이고, 0이 되면 터뜨린다
	private void tickBombs(){
		boolean changed = false;
		for (Heap h : new ArrayList<>(heaps.valueList())){
			for (Item it : h.items.toArray(new Item[0])){
				if (!(it instanceof KasumiBomb)) continue;
				KasumiBomb b = (KasumiBomb) it;
				b.timer--;
				changed = true;
				if (b.timer > 0){
					showBombCount(h.pos, b.timer);
				} else {
					int pos = h.pos;
					h.remove(b);
					bombBlast(pos);
				}
			}
		}
		if (changed || !bombSmoke.isEmpty()) refreshBombSmoke();
	}

	//폭발 범위를 연기로 표시한다 (폭탄이 지형과 함께 밀리면 다시 그린다)
	private static final ArrayList<com.watabou.noosa.particles.Emitter> bombSmoke = new ArrayList<>();

	private void refreshBombSmoke(){
		for (com.watabou.noosa.particles.Emitter e : bombSmoke) e.on = false;
		bombSmoke.clear();
		if (phase != PHASE_FIGHT) return;
		for (Heap h : heaps.valueList()){
			boolean bomb = false;
			for (Item it : h.items) if (it instanceof KasumiBomb) bomb = true;
			if (!bomb) continue;
			for (int c = 0; c < length(); c++){
				if (!inArena(c) || distance(h.pos, c) > BOMB_RADIUS) continue;
				if (map[c] == Terrain.WALL || map[c] == Terrain.WALL_DECO) continue;
				com.watabou.noosa.particles.Emitter e = CellEmitter.get(c);
				e.pour(SmokeParticle.FACTORY, 0.25f);
				bombSmoke.add(e);
			}
		}
	}

	//남은 폭탄을 모두 치운다
	private void clearBombs(){
		for (Heap h : new ArrayList<>(heaps.valueList())){
			for (Item it : h.items.toArray(new Item[0])){
				if (it instanceof KasumiBomb) h.remove(it);
			}
		}
		refreshBombSmoke();
	}

	//rushEvery()번 발파할 때마다 rushTurns()턴 동안 연속 발파
	//보스 강화 도전에서는 6번마다, 2턴 더 길게
	public static int rushEvery(){ return strong() ? 6 : 8; }
	public static int rushTurns(){ return strong() ? 10 : 8; }
	private int blastCount = 0;
	private int rushTurns = 0;

	// ===================== 가로줄 발파 =====================

	//보스 강화 도전에서는 12턴마다
	public static int sweepPeriod(){ return strong() ? 12 : 16; }
	//카스미가 외친 뒤 첫 줄이 터지기까지의 카스미 턴 수 (표시는 터지기 1턴 전에만, 그 뒤로는 한 턴에 한 줄)
	private static final int SWEEP_LEAD = 2;
	private int sweepCd = sweepPeriod();
	private int sweepIndex = -1;
	private int sweepWait = 0;
	private int[] sweepRows = new int[0];

	private void startSweep(Kasumi kasumi){
		Char hero = Dungeon.hero;
		int hy = hero != null ? hero.pos / width() : MID_Y;
		boolean fromTop = hy < MID_Y || (hy == MID_Y && Random.Int(2) == 0);
		int n = ARENA_BOTTOM - ARENA_TOP + 1;
		sweepRows = new int[n];
		for (int i = 0; i < n; i++){
			sweepRows[i] = fromTop ? ARENA_TOP + i : ARENA_BOTTOM - i;
		}
		sweepWait = SWEEP_LEAD - 1;
		sweepIndex = -1;
		//첫 줄은 터지기 1턴 전에만 표시한다
		if (sweepWait <= 0) markSweepRow(0, 1);
		pendingSweep = true;
		yellAs("kasumi", "sweep");
		if (kasumi != null) kasumi.swingAt(cell(ARENA_LEFT, sweepRows[0]));
	}

	private boolean pendingSweep = false;

	//예고 뒤 기다리는 턴을 세다가 첫 줄부터 터뜨리기 시작한다
	private void tickSweepLead(){
		if (!pendingSweep) return;
		if (sweepWait > 0){
			sweepWait--;
			//다음 턴에 첫 줄이 터지므로, 이제 표시한다
			if (sweepWait == 0) markSweepRow(0, 1);
			return;
		}
		pendingSweep = false;
		sweepIndex = 0;
	}

	private void markSweepRow(int i, int delay){
		if (i < 0 || i >= sweepRows.length) return;
		for (int x = ARENA_LEFT; x < ARENA_RIGHT; x++){
			GameScene.targetedCell(cell(x, sweepRows[i]), BLAST_COLOR, delay);
		}
	}

	private void sweepRow(int y){
		boolean any = false;
		for (int x = ARENA_LEFT; x < ARENA_RIGHT; x++){
			int c = cell(x, y);
			clearMarker(c);
			if (heroFOV[c]) CellEmitter.center(c).burst(BlastParticle.FACTORY, 8);
			//바위는 부서지고 그 자리에서 간헐천이 터진다
			if (map[c] == Terrain.MINE_BOULDER){
				set(c, Terrain.EMPTY_DECO);
				GameScene.updateMap(c);
				eruptGeyser(c);
				any = true;
			}
			Char ch = Actor.findChar(c);
			if (ch != null && ch.isAlive() && !isBoss(ch)){
				int dmg = Math.round(Random.NormalIntRange(10, 18) * damageMulti()) - ch.drRoll();
				if (dmg > 0) ch.damage(dmg, new Explosion());
				if (ch == Dungeon.hero){
					Dungeon.hero.interrupt();
					hitPenalty();
				}
			}
		}
		Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.7f);
		PixelScene.shake(1, 0.3f);
		if (any) Dungeon.observe();
	}

	// ===================== 발파와 낙석 =====================

	//왼쪽 1~3번째 줄에서 FALL_CHANCE 확률로 낙석이 떨어질 칸을 정하고 표시한다
	private void telegraph(float delay){
		pendingFalls.clear();
		for (int i = 0; i < FALL_CHANCE.length; i++){
			int x = colX(i + 1);
			for (int y = ARENA_TOP; y <= ARENA_BOTTOM; y++){
				if (Random.Float() < FALL_CHANCE[i]) pendingFalls.add(cell(x, y));
			}
		}
		for (int c : pendingFalls) GameScene.targetedCell(c, ROCK_COLOR, delay);
	}

	//카스미가 파낼 맨 오른쪽 줄은 파기 1턴 전에만 표시한다
	private void markBlastColumn(){
		for (int y = ARENA_TOP; y <= ARENA_BOTTOM; y++){
			GameScene.targetedCell(cell(ARENA_RIGHT, y), BLAST_COLOR, 1);
		}
	}

	private void clearMarkers(){
		synchronized (TargetedCell.cells){
			for (TargetedCell c : TargetedCell.cells.valueList()){
				c.time = 0;
			}
		}
	}

	private void clearMarker(int c){
		synchronized (TargetedCell.cells){
			TargetedCell tc = TargetedCell.cells.get(c);
			if (tc != null) tc.time = 0;
		}
	}

	//맨 오른쪽 줄 7칸을 모두 터뜨린다. ROCK_CHANCE 확률로 그중 한 곳에 바위가 떨어지고, 장식 벽이 있던 자리에는 환금용 아이템이 나온다
	private void blastRightColumn(Kasumi kasumi){
		ArrayList<Integer> col = new ArrayList<>();
		ArrayList<Integer> deco = new ArrayList<>();
		for (int y = ARENA_TOP; y <= ARENA_BOTTOM; y++){
			int c = cell(ARENA_RIGHT, y);
			if (map[c] == Terrain.WALL_DECO) deco.add(c);
			else col.add(c);
			set(c, Terrain.EMPTY_DECO);
			clearMarker(c);
			CellEmitter.center(c).burst(BlastParticle.FACTORY, 12);
			CellEmitter.get(c).burst(SmokeParticle.FACTORY, 4);
		}
		Random.shuffle(col);
		//ROCK_CHANCE 확률로 한 곳에 바위가 떨어진다 (장식 벽 자리는 피한다)
		int rocks = Random.Float() < ROCK_CHANCE ? Math.min(1, col.size()) : 0;
		for (int i = 0; i < rocks; i++){
			set(col.get(i), Terrain.MINE_BOULDER);
			CellEmitter.get(col.get(i)).burst(Speck.factory(Speck.ROCK), 6);
		}
		//장식 벽이 있던 자리에는 금화가 떨어진다
		for (int c : deco){
			drop(sellItem(), c).sprite.drop(c);
		}
		if (kasumi != null && kasumi.sprite != null) kasumi.swingAt(cell(ARENA_RIGHT, MID_Y));
		Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.8f);
		PixelScene.shake(2, 0.4f);
	}

	//환금용 아이템 (임시: 금화)
	private Item sellItem(){
		return new GoldOre();
	}

	//예고된 왼쪽 칸에 낙석. 깔린 캐릭터는 피해를 입고 4번째 줄로 튕겨 나오며, 깔린 아이템은 사라지고, 그 자리에는 바위가 남는다
	private void leftRockfall(){
		boolean any = false;
		for (int c : pendingFalls){
			clearMarker(c);
			if (!inArena(c) || solid[c]) continue;
			any = true;
			if (heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(Speck.ROCK), 6);
			crushItems(c);
			Char ch = Actor.findChar(c);
			if (ch != null && !isBoss(ch)){
				int dmg = Math.round(Random.NormalIntRange(6, 12) * damageMulti());
				ch.damage(dmg, new FallingRock());
				if (ch == Dungeon.hero){
					Dungeon.hero.interrupt();
					hitPenalty();
				}
				if (ch.isAlive()) bounce(ch, colX(4));
			}
			//낙석이 떨어진 자리에는 바위가 남는다 (아직 누가 서 있다면 남기지 않는다)
			if (Actor.findChar(c) == null){
				set(c, Terrain.MINE_BOULDER);
				GameScene.updateMap(c);
			}
		}
		pendingFalls.clear();
		if (any) Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.7f);
		refreshBombSmoke();
	}

	//지형이 밀려나는 연출 시간 (초). 지형 밀림과 함께 밀리는 캐릭터가 같은 속도로 미끄러진다
	public static final float SLIDE_TIME = 0.25f;

	//튕겨 나가는 효과 대신, 지형과 같은 속도로 일정하게 미끄러진다
	//(영웅이나 그 캐릭터가 이동 중이면 이동 애니메이션이 끝난 뒤에 미끄러진다)
	private void slideChar(Char ch, int from, int to){
		if (ch.sprite == null || ch.sprite.parent == null) return;
		final CharSprite s = ch.sprite;
		//이전 미끄러짐이 아직 남아 있으면 지금 위치에서 이어서 미끄러진다
		SlideTweener.cancel(s);
		if (!s.isMoving && (Dungeon.hero == null || Dungeon.hero.sprite == null || !Dungeon.hero.sprite.isMoving)){
			s.point(s.worldToCamera(from));
		}
		s.parent.add(new SlideTweener(s, s.worldToCamera(to), SLIDE_TIME));
	}

	public static class SlideTweener extends com.watabou.noosa.tweeners.Tweener {
		private final CharSprite sprite;
		private final PointF dest;
		private PointF start = null;

		//진행 중인 미끄러짐 (낙석에 튕겨 나갈 때 취소하기 위해)
		private static final java.util.ArrayList<SlideTweener> active = new java.util.ArrayList<>();

		public SlideTweener(CharSprite sprite, PointF dest, float time){
			super(sprite, time);
			this.sprite = sprite;
			this.dest = dest;
			active.add(this);
		}

		//해당 스프라이트의 미끄러짐을 모두 취소한다
		public static void cancel(CharSprite sprite){
			for (SlideTweener t : active.toArray(new SlideTweener[0])){
				if (t.sprite == sprite){
					t.killAndErase();
					active.remove(t);
				}
			}
		}

		@Override
		public void killAndErase() {
			active.remove(this);
			super.killAndErase();
		}

		@Override
		public void update() {
			//미끄러지는 도중에 새로 이동하기 시작하면, 이동 애니메이션에 맡기고 그만둔다
			if (start != null && sprite.isMoving){
				killAndErase();
				return;
			}
			if (sprite.isMoving) return;
			if (Dungeon.hero != null && Dungeon.hero.sprite != null && Dungeon.hero.sprite.isMoving) return;
			if (start == null) start = new PointF(sprite.x, sprite.y);
			super.update();
		}

		@Override
		protected void onComplete() {
			super.onComplete();
			active.remove(this);
			if (!sprite.isMoving && sprite.ch != null) sprite.place(sprite.ch.pos);
		}

		@Override
		protected void updateValues(float progress) {
			if (start == null) return;
			sprite.x = start.x + (dest.x - start.x) * progress;
			sprite.y = start.y + (dest.y - start.y) * progress;
		}
	}

	private void crush(Char ch){
		if (heroFOV[ch.pos]) CellEmitter.get(ch.pos).burst(Speck.factory(Speck.ROCK), 6);
		int dmg = Math.round(Random.NormalIntRange(6, 12) * damageMulti());
		ch.damage(dmg, new FallingRock());
		if (ch == Dungeon.hero){
			Dungeon.hero.interrupt();
			hitPenalty();
		}
		if (ch.isAlive()) bounce(ch, colX(4));
	}

	private void bounce(Char ch, int x){
		int to = nearestFree(cell(x, ch.pos / width()), x);
		if (to == -1 || to == ch.pos) return;
		int from = ch.pos;
		ch.pos = to;
		//밀림 연출이 남아 있으면 취소하고, 평소처럼 튕겨 나간다
		if (ch.sprite != null) SlideTweener.cancel(ch.sprite);
		Actor.add(new Pushing(ch, from, to));
		occupyCell(ch);
		if (ch == Dungeon.hero) Dungeon.observe();
	}

	//target에서 가까운, 비어 있는 통행 가능 칸 (minX 이상). 없으면 -1
	private int nearestFree(int target, int minX){
		int best = -1, bestD = Integer.MAX_VALUE;
		for (int c = 0; c < length(); c++){
			if (!inArena(c) || c % width() < minX || !passable[c] || Actor.findChar(c) != null) continue;
			int d = distance(c, target) * 10 + Math.abs(c % width() - target % width());
			if (d < bestD){
				bestD = d;
				best = c;
			}
		}
		return best;
	}

	// ===================== 지형 이동 =====================

	//칸별 타일 변형(alt) 선택값. 지형과 함께 밀리고 저장된다
	private int[] tileVar;

	private int[] tileVariance(){
		if (tileVar == null || tileVar.length != length()){
			tileVar = new int[length()];
			byte[] base = com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTileSheet.tileVariance;
			for (int i = 0; i < tileVar.length; i++){
				tileVar[i] = (base != null && base.length == tileVar.length) ? base[i] : Random.Int(100);
			}
		}
		return tileVar;
	}

	public int tileVariance(int pos){
		if (tileVar == null || pos < 0 || pos >= tileVar.length) return -1;
		return tileVar[pos];
	}

	//지형 전체가 왼쪽으로 한 칸 밀린다. carry가 켜져 있으면 보스가 아닌 캐릭터도 함께 밀린다 (지금은 발파할 때마다 켠다)
	//보스는 화면상 제자리에 있으므로 지형 기준으로는 오른쪽으로 한 칸 나아간다
	private void scroll(boolean carry){
		//메구가 예고해 둔 화염방사는 캐릭터가 밀리기 전에 먼저 터진다 (영웅 이동 -> 메구 공격 -> 왼쪽으로 밀림)
		if (carry){
			Megu m = megu();
			if (m != null) m.fireBeforeScroll(this);
		}
		int w = width();
		//전투 구역 왼쪽의 안개 줄까지 함께 밀어서, 지형이 안개 속으로 자연스럽게 사라지게 한다
		for (int y = ARENA_TOP; y <= ARENA_BOTTOM; y++){
			for (int x = FOG_EDGE_X; x < ARENA_RIGHT; x++){
				map[cell(x, y)] = map[cell(x + 1, y)];
			}
		}
		fillWallColumn(map);
		//위아래 벽 줄도 함께 밀어서, 장식 벽이 지형과 같이 흘러가게 한다
		for (int x = 1; x < w - 1; x++){
			map[cell(x, 0)] = map[cell(x + 1, 0)];
			map[cell(x, HEIGHT - 1)] = map[cell(x + 1, HEIGHT - 1)];
		}
		fillBorderWalls(map, w - 1);
		for (int c = 0; c < length(); c++){
			int x = c % w;
			if (inArena(c) || inFogEdge(c) || (x >= 1 && (c < w || c >= length() - w))) set(c, map[c]);
		}
		//타일의 변형(alt) 선택값도 지형과 함께 밀려야, 밀린 타일의 모양이 바뀌지 않는다
		//화면 전체가 한 칸 미끄러지므로, 위아래 벽 줄과 오른쪽 끝 벽까지 모든 줄의 값을 함께 민다
		int[] var = tileVariance();
		for (int y = 0; y < height(); y++){
			for (int x = 1; x < width() - 1; x++){
				var[cell(x, y)] = var[cell(x + 1, y)];
			}
			var[cell(width() - 1, y)] = Random.Int(100);
		}
		int[] age = waterAge();
		for (int y = ARENA_TOP; y <= ARENA_BOTTOM; y++){
			for (int x = FOG_EDGE_X; x < ARENA_RIGHT; x++){
				age[cell(x, y)] = age[cell(x + 1, y)];
			}
			age[cell(ARENA_RIGHT, y)] = 0;
		}

		//바닥의 아이템과 식물도 지형과 함께 밀린다. 왼쪽 끝 밖으로 밀려난 것은 사라진다
		SparseArray<Heap> moved = new SparseArray<>();
		for (Heap h : new ArrayList<>(heaps.valueList())){
			if (!inArena(h.pos)) { moved.put(h.pos, h); continue; }
			if (h.pos % w == ARENA_LEFT){
				if (h.sprite != null) h.sprite.kill();
				h.items.clear();
				continue;
			}
			h.pos -= 1;
			moved.put(h.pos, h);
			if (h.sprite != null) h.sprite.place(h.pos);
		}
		heaps.clear();
		for (Heap h : moved.valueList()) heaps.put(h.pos, h);

		SparseArray<Plant> plantsMoved = new SparseArray<>();
		for (Plant p : plants.valueList()){
			if (!inArena(p.pos)) { plantsMoved.put(p.pos, p); continue; }
			if (p.pos % w == ARENA_LEFT) continue;
			p.pos -= 1;
			plantsMoved.put(p.pos, p);
		}
		plants.clear();
		for (Plant p : plantsMoved.valueList()) plants.put(p.pos, p);

		//불, 가스 등도 함께 밀린다
		for (Blob b : blobs.values()){
			if (b.volume <= 0 || b.cur == null) continue;
			for (int y = ARENA_TOP; y <= ARENA_BOTTOM; y++){
				for (int x = ARENA_LEFT; x < ARENA_RIGHT; x++){
					b.cur[cell(x, y)] = b.cur[cell(x + 1, y)];
				}
				b.cur[cell(ARENA_RIGHT, y)] = 0;
			}
			//Blob.evolve는 area 바깥 한 칸까지 훑으므로, area가 맵 가장자리(0줄, 마지막 줄)에 닿으면 배열 밖을 읽는다
			//기존 범위는 그대로 두고 전투 구역만 덧붙인다 (훑는 범위가 x 3~19, y 0~8로 맵 안에 머문다)
			b.area.union(ARENA_LEFT, ARENA_TOP);
			b.area.union(ARENA_RIGHT, ARENA_BOTTOM);
		}

		//보스가 아닌 캐릭터도 서 있던 땅과 함께 왼쪽으로 밀린다
		//맨 왼쪽 줄에서 밀려나면 무너지는 바위에 깔려 4번째 줄로 튕겨 나온다
		if (carry){
			ArrayList<Char> carried = new ArrayList<>();
			for (Char ch : Actor.chars()){
				if (ch.isAlive() && !isBoss(ch) && inArena(ch.pos)) carried.add(ch);
			}
			java.util.Collections.sort(carried, new java.util.Comparator<Char>() {
				@Override
				public int compare(Char a, Char b) {
					return (a.pos % width()) - (b.pos % width());
				}
			});
			for (Char ch : carried){
				if (ch.pos % w == ARENA_LEFT){
					crush(ch);
					continue;
				}
				int to = ch.pos - 1;
				if (Actor.findChar(to) != null || !passable[to]) continue;
				int from = ch.pos;
				ch.pos = to;
				slideChar(ch, from, to);
				occupyCell(ch);
			}
			if (Dungeon.hero != null) Dungeon.hero.interrupt();
		}

		//밀려온 바위가 캐릭터 자리를 덮쳤다: 보스는 그대로 부수고, 다른 캐릭터는 왼쪽으로 밀려난다
		for (Char ch : Actor.chars().toArray(new Char[0])){
			if (!inArena(ch.pos) || !solid[ch.pos]) continue;
			if (isBoss(ch)){
				set(ch.pos, Terrain.EMPTY_DECO);
				CellEmitter.get(ch.pos).burst(Speck.factory(Speck.ROCK), 4);
			} else {
				int to = ch.pos - 1;
				if (!inArena(to) || !passable[to] || Actor.findChar(to) != null){
					to = nearestFree(ch.pos, ARENA_LEFT);
				}
				if (to != -1){
					int from = ch.pos;
					ch.pos = to;
					slideChar(ch, from, to);
					occupyCell(ch);
				}
			}
		}

		for (int c = 0; c < length(); c++){
			if (inArena(c) || inArena(c - 1) || inArena(c + 1)){
				visited[c] = mapped[c] = discoverable[c] = true;
			}
		}
		applyFogEdge();

		GameScene.updateMap();
		GameScene.slideTerrain(DungeonTilemap.SIZE, SLIDE_TIME);
		refreshBombSmoke();
		Dungeon.observe();
		Sample.INSTANCE.play(Assets.Sounds.ROCKS, 0.5f, 0.8f);
	}

	// ===================== 채굴과 간헐천 =====================

	//영웅이 곡괭이로 바위를 캐냈다: 그 자리에서도 간헐천이 터진다
	public void heroMined(int c){
		if (phase != PHASE_FIGHT) return;
		eruptGeyser(c);
		Dungeon.observe();
	}

	//메구가 바위를 캐냈다: 그 자리에서 간헐천이 터져 주위를 물로 뒤덮는다
	public void meguMined(int c){
		set(c, Terrain.EMPTY_DECO);
		GameScene.updateMap(c);
		eruptGeyser(c);
		Dungeon.observe();
	}

	private void eruptGeyser(int c){
		if (heroFOV[c]){
			Splash.at(DungeonTilemap.tileCenterToWorld(c), -PointF.PI/2, PointF.PI/2, 0x5bc1e3, 100, 0.01f);
		}
		Sample.INSTANCE.play(Assets.Sounds.GAS, 1f, 0.75f);

		Blob fire = blobs.get(Fire.class);
		//주위 3x3만 물로 덮는다
		for (int n : PathFinder.NEIGHBOURS9){
			int i = c + n;
			if (!inArena(i) || solid[i]) continue;
			{
				setCellToWater(true, i);
				if (map[i] == Terrain.WATER) waterAge()[i] = 0;
				if (fire != null) fire.clear(i);
			}
		}
		GameScene.updateMap();
	}

	// ===================== 매 턴 처리 (물의 증발) =====================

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
		if (phase != PHASE_FIGHT) return;
		if (Dungeon.hero == null || !Dungeon.hero.isAlive()) return;

		if (kasumi() == null){
			kasumiDown(Dungeon.hero.pos);
			return;
		}

		tickBombs();


		//물은 WATER_STABLE_TURNS턴 동안 그대로 있다가, 그 뒤로는 매 턴 EVAPORATE_CHANCE 확률로 증발한다
		int[] age = waterAge();
		boolean dried = false;
		for (int c = 0; c < length(); c++){
			if (!inArena(c) || map[c] != Terrain.WATER){
				age[c] = 0;
				continue;
			}
			age[c]++;
			if (age[c] > WATER_STABLE_TURNS && Random.Float() < EVAPORATE_CHANCE){
				set(c, Terrain.EMPTY);
				age[c] = 0;
				dried = true;
				if (heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(Speck.STEAM), 3);
			}
		}
		if (dried){
			GameScene.updateMap();
			Dungeon.observe();
		}
	}

	// ===================== 기타 =====================

	public static boolean isBoss(Char ch){
		return ch instanceof Megu || ch instanceof Kasumi;
	}

	//낙석, 가로줄 발파, 폭탄, 발파에 휘말렸다: 보스 점수 300점 감점, 완벽한 승리 뱃지 자격을 잃는다
	public static void hitPenalty(){
		Statistics.qualifiedForBossChallengeBadge = false;
		Statistics.scoreAlert(-300, "boss");
		Statistics.bossScores[2] -= 300;
	}

	public static boolean strong(){
		return Dungeon.isChallenged(Challenges.STRONGER_BOSSES);
	}

	public static float damageMulti(){
		return Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 1.25f : 1f;
	}

	//speaker: "kasumi" 또는 "megu"
	public static void yellAs(String speaker, String key){
		GLog.newLine();
		GLog.n("%s: \"%s\" ", Messages.get(HotSpringBossLevel.class, "speaker_" + speaker), Messages.get(HotSpringBossLevel.class, key));
	}

	public static class Flame implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail(this);
			GLog.n(Messages.get(HotSpringBossLevel.class, "flame_death"));
		}
	}

	public static class Explosion implements Hero.Doom {
		@Override
		public void onDeath() {
			Dungeon.fail(this);
			GLog.n(Messages.get(HotSpringBossLevel.class, "explosion_death"));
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
			case Terrain.WALL:
				return Messages.get(HotSpringBossLevel.class, "wall_name");
			case Terrain.WALL_DECO:
				return Messages.get(HotSpringBossLevel.class, "wall_deco_name");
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
				return Messages.get(HotSpringBossLevel.class, "wall_deco_desc");
			case Terrain.ENTRANCE:
				return Messages.get(CavesLevel.class, "entrance_desc");
			case Terrain.EXIT:
				return Messages.get(CityLevel.class, "exit_desc");
			default:
				return super.tileDesc( tile );
		}
	}

	// ===================== 저장 =====================

	private static final String PHASE = "phase";
	private static final String CYCLE = "cycle";
	private static final String FALLS = "falls";
	private static final String SWEEP_CD = "sweep_cd";
	private static final String BLAST_COUNT = "blast_count";
	private static final String RUSH_TURNS_KEY = "rush_turns";
	private static final String SWEEP_INDEX = "sweep_index";
	private static final String SWEEP_WAIT = "sweep_wait";
	private static final String SWEEP_ROWS = "sweep_rows";
	private static final String SWEEP_PENDING = "sweep_pending";
	private static final String WATER_AGE = "water_age";
	private static final String TILE_VAR = "tile_var";
	private static final String SOLO = "solo";
	private static final String SOLO_STATE = "solo_state";
	private static final String SOLO_TURNS = "solo_turns";
	private static final String SOLO_DIGS = "solo_digs";
	private static final String STORED_ITEMS = "stored_items";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PHASE, phase);
		bundle.put(CYCLE, cycle);
		int[] f = new int[pendingFalls.size()];
		for (int i = 0; i < f.length; i++) f[i] = pendingFalls.get(i);
		bundle.put(FALLS, f);
		bundle.put(SWEEP_CD, sweepCd);
		bundle.put(BLAST_COUNT, blastCount);
		bundle.put(RUSH_TURNS_KEY, rushTurns);
		bundle.put(SWEEP_INDEX, sweepIndex);
		bundle.put(SWEEP_WAIT, sweepWait);
		bundle.put(SWEEP_ROWS, sweepRows);
		bundle.put(SWEEP_PENDING, pendingSweep);
		bundle.put(WATER_AGE, waterAge());
		if (tileVar != null) bundle.put(TILE_VAR, tileVar);
		bundle.put(SOLO, solo);
		bundle.put(SOLO_STATE, soloState);
		bundle.put(SOLO_TURNS, soloTurns);
		bundle.put(SOLO_DIGS, soloDigs);
		bundle.put(STORED_ITEMS, storedItems);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		phase = bundle.getInt(PHASE);
		cycle = bundle.getInt(CYCLE);
		pendingFalls.clear();
		if (bundle.contains(FALLS)) for (int c : bundle.getIntArray(FALLS)) pendingFalls.add(c);
		if (bundle.contains(SWEEP_CD)){
			sweepCd = bundle.getInt(SWEEP_CD);
			blastCount = bundle.getInt(BLAST_COUNT);
			rushTurns = bundle.getInt(RUSH_TURNS_KEY);
			sweepIndex = bundle.getInt(SWEEP_INDEX);
			sweepWait = bundle.getInt(SWEEP_WAIT);
			sweepRows = bundle.getIntArray(SWEEP_ROWS);
			pendingSweep = bundle.getBoolean(SWEEP_PENDING);
		}
		if (bundle.contains(WATER_AGE)) waterAge = bundle.getIntArray(WATER_AGE);
		if (bundle.contains(TILE_VAR)) tileVar = bundle.getIntArray(TILE_VAR);
		solo = bundle.getBoolean(SOLO);
		soloState = bundle.getInt(SOLO_STATE);
		soloTurns = bundle.getInt(SOLO_TURNS);
		soloDigs = bundle.getInt(SOLO_DIGS);
		storedItems.clear();
		if (bundle.contains(STORED_ITEMS)){
			for (Bundlable item : bundle.getCollection(STORED_ITEMS)) storedItems.add((Item) item);
		}
		//super에서 플래그를 만들 때는 아직 phase가 복원되지 않았으므로, 전장의 안개를 다시 적용한다
		applyFogEdge();
	}
}
