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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LockedFloor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DrillRig;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Kasumi;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Megu;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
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
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * 15층 보스전: 게헨나 온천개발부(카스미, 메구)의 불법 온천 굴착 현장.
 *
 * 1페이즈: 카스미는 위쪽 지휘 바위 턱(공격 불가)에서 발파 지점을 지시하고, 메구가 아래에서 싸운다.
 *          메구의 체력이 일정 구간에 닿을 때마다 굴착기가 가동되고, 가동 중에는 메구가 피해를 받지 않는다.
 * 2페이즈: 마지막 굴착기가 부서지면 중앙 굴착공이 터져 간헐천이 생기고, 카스미가 내려와 둘이 함께 싸운다.
 * 3페이즈: 한 명이 쓰러지면 남은 한 명이 폭주한다.
 *
 * 모든 패턴 공격은 열차 보스처럼 바닥에 예고를 표시한 뒤 명중하며, 두 보스의 공격은 서로에게도 맞는다.
 */
public class HotSpringBossLevel extends Level {

	{
		color1 = 0x534f3e;
		color2 = 0xb9d661;
	}

	public static final int WIDTH = 31;
	public static final int HEIGHT = 33;

	//주요 구역 (x, y 좌표는 포함 범위). 굴착 현장(ARENA) 안의 암반은 발파로 무너진다
	public static final int ARENA_LEFT = 2, ARENA_RIGHT = 28, ARENA_TOP = 8, ARENA_BOTTOM = 28;
	public static final int LEDGE_LEFT = 9, LEDGE_RIGHT = 21, LEDGE_TOP = 5, LEDGE_BOTTOM = 6;
	public static final int BARRIER_Y = 7;
	public static final int GATE_Y = 4, GATE_LEFT = 14, GATE_RIGHT = 16;
	public static final int CENTER_X = 15, CENTER_Y = 16;

	//처음에 열려 있는 좁은 동굴 (타원)
	private static final int CAVE_CX = 15, CAVE_CY = 15;
	private static final float CAVE_RX = 5.5f, CAVE_RY = 4.5f;

	//영웅이 이 줄보다 위로 올라오면 전투가 시작된다
	private static final int SEAL_Y = 20;

	//굴착기는 처음에 암반 속 작은 공간에 묻혀 있고, 가동될 때 발파로 길이 뚫린다
	public static final int[] RIG_X = {5, 25, 5, 25};
	public static final int[] RIG_Y = {11, 11, 24, 24};

	//페이즈
	public static final int PHASE_NONE = 0;
	public static final int PHASE_1 = 1;
	public static final int PHASE_2 = 2;
	public static final int PHASE_3 = 3;
	public static final int PHASE_DONE = 4;

	public int phase = PHASE_NONE;

	//예고 공격 종류
	public static final int BLAST        = 1; //폭약 폭발 (3x3의 바깥 칸)
	public static final int BLAST_CENTER = 2; //폭약 폭발의 중심 칸. 터진 자리에 온천 웅덩이가 생긴다
	public static final int FLAME        = 3; //메구의 화염방사
	public static final int GEYSER       = 4; //간헐천 분출
	public static final int ROCK         = 5; //카스미 폭주 때의 낙석
	public static final int DIG          = 6; //카스미의 굴착 계획도, 땅굴에서 튀어나올 때의 충격

	//예고 공격을 한 쪽 (자기 공격에는 맞지 않고, 다른 보스에게는 맞는다)
	public static final int OWNER_NONE   = 0;
	public static final int OWNER_MEGU   = 1;
	public static final int OWNER_KASUMI = 2;

	public static final int BLAST_COLOR  = 0xFF7A00;
	public static final int FLAME_COLOR  = 0xFF2A10;
	public static final int GEYSER_COLOR = 0x60C8FF;
	public static final int ROCK_COLOR   = 0xC08040;
	public static final int DIG_COLOR    = 0xFFE020;

	//{칸, 남은 턴, 종류, 주인}
	private ArrayList<int[]> strikes = new ArrayList<>();
	private int hazardTurn = 0;
	private int geyserTimer = 0;
	private int lastBicker = -100;
	private static final int BICKER_COOLDOWN = 6;

	private static final int GEYSER_PERIOD = 5;

	@Override
	public void playLevelMusic() {
		if (locked){
			if (BossHealthBar.isBleeding()){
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
		return CENTER_X + (HEIGHT-3)*WIDTH;
	}

	public static int exitCell(){
		return CENTER_X + WIDTH;
	}

	public boolean insideArena(int c){
		if (c < 0 || c >= length()) return false;
		int x = c % width(), y = c / width();
		return x >= ARENA_LEFT && x <= ARENA_RIGHT && y >= ARENA_TOP && y <= ARENA_BOTTOM;
	}

	public boolean onLedge(int c){
		int x = c % width(), y = c / width();
		return x >= LEDGE_LEFT && x <= LEDGE_RIGHT && y >= LEDGE_TOP && y <= LEDGE_BOTTOM;
	}

	public static boolean isRigCell(int c){
		for (int i = 0; i < RIG_X.length; i++){
			if (c == RIG_X[i] + RIG_Y[i]*WIDTH) return true;
		}
		return false;
	}

	private boolean nearRig(int c){
		for (int i = 0; i < RIG_X.length; i++){
			if (distance(c, cell(RIG_X[i], RIG_Y[i])) <= 1) return true;
		}
		return false;
	}

	private boolean gateClosed(){
		return map[cell(CENTER_X, GATE_Y)] == Terrain.STATUE;
	}

	@Override
	protected boolean build() {

		setSize(WIDTH, HEIGHT);

		Painter.fill(this, 0, 0, WIDTH, HEIGHT, Terrain.WALL);

		//출구 방
		Painter.fill(this, GATE_LEFT-1, 1, 5, 3, Terrain.EMPTY);
		Painter.set(this, exitCell(), Terrain.EXIT);
		transitions.add(new LevelTransition(this, exitCell(), LevelTransition.Type.REGULAR_EXIT));

		//출구를 막고 있는 낙석 (승리하면 무너진다)
		Painter.fill(this, GATE_LEFT, GATE_Y, GATE_RIGHT-GATE_LEFT+1, 1, Terrain.STATUE);

		//카스미의 지휘 바위 턱과 그 아래 바위 줄 (양 끝의 비탈은 2페이즈에 열린다)
		Painter.fill(this, LEDGE_LEFT, LEDGE_TOP, LEDGE_RIGHT-LEDGE_LEFT+1, LEDGE_BOTTOM-LEDGE_TOP+1, Terrain.EMPTY_SP);
		Painter.fill(this, LEDGE_LEFT, BARRIER_Y, LEDGE_RIGHT-LEDGE_LEFT+1, 1, Terrain.STATUE);

		//처음에는 좁은 동굴만 열려 있다. 가장자리는 거칠게 깎는다
		boolean[] rough = Patch.generate(width, height, 0.55f, 3, true);
		for (int c = 0; c < length(); c++){
			if (!insideArena(c)) continue;
			float d = ellipse(c, CAVE_CX, CAVE_CY, CAVE_RX, CAVE_RY);
			if (d < 0.55f || (d < 1.35f && rough[c])){
				map[c] = Terrain.EMPTY;
			}
		}

		//카스미가 내려다보는 바위 턱 앞의 좁은 목
		Painter.fill(this, CENTER_X-2, ARENA_TOP, 5, CAVE_CY - ARENA_TOP - 3, Terrain.EMPTY);
		if (Random.Int(2) == 0) Painter.set(this, CENTER_X-2, ARENA_TOP, Terrain.WALL);
		if (Random.Int(2) == 0) Painter.set(this, CENTER_X+2, ARENA_TOP, Terrain.WALL);

		//입구에서 동굴까지 구불구불한 2칸 굴
		int tx = CENTER_X;
		for (int y = ARENA_BOTTOM; y >= CAVE_CY; y--){
			Painter.set(this, tx, y, Terrain.EMPTY);
			Painter.set(this, tx-1, y, Terrain.EMPTY);
			if (y % 2 == 0) tx = Math.max(CENTER_X-2, Math.min(CENTER_X+3, tx + Random.IntRange(-1, 1)));
		}

		//입구 통로
		Painter.fill(this, CENTER_X-1, ARENA_BOTTOM+1, 3, HEIGHT-3-ARENA_BOTTOM-1, Terrain.EMPTY);
		Painter.set(this, entranceCell(), Terrain.ENTRANCE);
		transitions.add(new LevelTransition(this, entranceCell(), LevelTransition.Type.REGULAR_ENTRANCE));

		//암반 속에 묻힌 굴착기 자리
		for (int i = 0; i < RIG_X.length; i++){
			Painter.fill(this, RIG_X[i]-1, RIG_Y[i]-1, 3, 3, Terrain.EMPTY);
		}

		//동굴 안의 장애물: 바위 더미와 튀어나온 암벽
		ArrayList<Integer> caveCells = new ArrayList<>();
		for (int c = 0; c < length(); c++){
			if (insideArena(c) && map[c] == Terrain.EMPTY && !nearRig(c)
					&& ellipse(c, CAVE_CX, CAVE_CY, CAVE_RX, CAVE_RY) < 1.4f
					&& distance(c, cell(CENTER_X, CENTER_Y)) > 1
					&& distance(c, cell(CENTER_X, CENTER_Y-2)) > 1){
				caveCells.add(c);
			}
		}
		for (int i = 0; i < 3 && !caveCells.isEmpty(); i++){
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
			if (insideArena(c) && map[c] == Terrain.EMPTY && patch[c] && !nearRig(c)){
				map[c] = Terrain.WATER;
			}
		}

		new CavesPainter().paint(this, null);

		//도색 과정에서 바뀌면 안 되는 칸을 다시 정리한다
		for (int i = 0; i < RIG_X.length; i++){
			for (int n : PathFinder.NEIGHBOURS9){
				map[cell(RIG_X[i], RIG_Y[i]) + n] = Terrain.EMPTY;
			}
		}
		map[cell(CENTER_X, CENTER_Y)] = Terrain.EMPTY_DECO;
		map[cell(CENTER_X, CENTER_Y-2)] = Terrain.EMPTY;

		//입구에서 닿지 않는 동굴 조각은 메우고, 동굴의 핵심 지점에 닿을 수 있는지 확인한다
		boolean[] pass = new boolean[length];
		for (int i = 0; i < length; i++){
			pass[i] = (Terrain.flags[map[i]] & Terrain.PASSABLE) != 0;
		}
		PathFinder.buildDistanceMap(entranceCell(), pass);
		int[] required = {cell(CENTER_X, CENTER_Y), cell(CENTER_X, CENTER_Y-2), cell(CENTER_X, ARENA_TOP)};
		for (int c : required){
			if (PathFinder.distance[c] == Integer.MAX_VALUE) return false;
		}
		for (int c = 0; c < length(); c++){
			if (insideArena(c) && pass[c] && !nearRig(c) && PathFinder.distance[c] == Integer.MAX_VALUE){
				map[c] = Terrain.WALL;
			}
		}
		return true;
	}

	//타원 중심으로부터의 정규화된 거리 제곱 (1 미만이면 타원 안)
	private float ellipse(int c, int cx, int cy, float rx, float ry){
		float dx = (c % width() - cx) / rx;
		float dy = (c / width() - cy) / ry;
		return dx*dx + dy*dy;
	}

	//발파로 무너뜨릴 수 있는 칸: 굴착 현장 안의 암벽과 바위
	public boolean isDiggable(int c){
		if (!insideArena(c)) return false;
		int t = map[c];
		return t == Terrain.WALL || t == Terrain.WALL_DECO || t == Terrain.MINE_BOULDER || t == Terrain.STATUE;
	}

	private boolean isRockWall(int c){
		return insideArena(c) && (map[c] == Terrain.WALL || map[c] == Terrain.WALL_DECO);
	}

	@Override
	protected void createMobs() {
		for (int i = 0; i < RIG_X.length; i++){
			DrillRig rig = new DrillRig();
			rig.pos = cell(RIG_X[i], RIG_Y[i]);
			mobs.add(rig);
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
		if (nearRig(cell)) return false;
		return super.setCellToWater(includeTraps, cell);
	}

	@Override
	public boolean invalidHeroPos(int tile) {
		//출구가 막혀 있는 동안에는 바위 턱 위와 출구 방으로 이동(순간이동 등)할 수 없다
		if (gateClosed() && tile / width() <= BARRIER_Y){
			return true;
		}
		return super.invalidHeroPos(tile);
	}

	@Override
	public void occupyCell(Char ch) {
		if (ch == Dungeon.hero && !locked && phase == PHASE_NONE && insideArena(ch.pos)
				&& ch.pos / width() <= SEAL_Y){
			seal();
		}
		super.occupyCell(ch);
	}

	@Override
	public void seal() {
		super.seal();
		Statistics.qualifiedForBossChallengeBadge = true;
		phase = PHASE_1;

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
		megu.pos = cell(CENTER_X, CENTER_Y - 2);
		if (Actor.findChar(megu.pos) != null || !passable[megu.pos]) megu.pos = cell(CENTER_X+1, CENTER_Y-2);
		GameScene.add(megu);

		Kasumi kasumi = new Kasumi();
		kasumi.pos = cell(CENTER_X, LEDGE_TOP);
		GameScene.add(kasumi);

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

		for (int x = GATE_LEFT; x <= GATE_RIGHT; x++){
			int c = cell(x, GATE_Y);
			set(c, Terrain.EMPTY_SP);
			GameScene.updateMap(c);
			if (heroFOV[c]) CellEmitter.get(c).burst(BlastParticle.FACTORY, 10);
		}
		openRamps();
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

	private void openRamps(){
		for (int c : new int[]{cell(LEDGE_LEFT, BARRIER_Y), cell(LEDGE_RIGHT, BARRIER_Y)}){
			if (map[c] == Terrain.STATUE){
				set(c, Terrain.EMPTY_SP);
				if (heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(Speck.ROCK), 6);
			}
			//비탈 아래의 암반도 뚫어 동굴과 잇는다
			for (int below = c + width(); insideArena(below) && !passable[below]; below += width()){
				set(below, Terrain.EMPTY_DECO);
				markDiscoverable(below);
				if (heroFOV[below]) CellEmitter.get(below).burst(Speck.factory(Speck.ROCK), 4);
			}
		}
		GameScene.updateMap();
	}

	// ===================== 동굴 확장 =====================

	//발파의 충격으로 타원 범위의 암반이 무너진다. 일부는 기둥이나 바위 더미로 남는다
	private void collapse(int cx, int cy, float rx, float ry, float pillarFill, String msgKey){
		boolean[] rough = Patch.generate(width, height, 0.5f, 3, true);
		boolean[] pillars = Patch.generate(width, height, pillarFill, 2, true);

		ArrayList<Integer> opened = new ArrayList<>();
		for (int c = 0; c < length(); c++){
			if (!isRockWall(c)) continue;
			float d = ellipse(c, cx, cy, rx, ry);
			if (!(d < 0.7f || (d < 1.25f && rough[c]))) continue;
			if (d > 0.15f && pillars[c]) continue;
			opened.add(c);
		}
		if (opened.isEmpty()) return;

		ArrayList<Integer> boulders = new ArrayList<>();
		for (int c : opened){
			markDiscoverable(c);
			if (!nearRig(c) && Random.Int(10) == 0){
				set(c, Terrain.MINE_BOULDER);
				boulders.add(c);
			} else {
				set(c, Random.Int(4) == 0 ? Terrain.EMPTY_DECO : Terrain.EMPTY);
			}
		}

		//영웅이 갈 수 없는 조각이 생기면 바위 더미를 치우고, 그래도 막힌 조각은 다시 메운다
		if (!unreachableOpened(opened).isEmpty()){
			for (int c : boulders) set(c, Terrain.EMPTY);
			for (int c : unreachableOpened(opened)) set(c, Terrain.WALL);
		}

		for (int c : opened){
			if (heroFOV[c] && Random.Int(3) == 0) CellEmitter.get(c).burst(Speck.factory(Speck.ROCK), 3);
		}
		GameScene.updateMap();
		Dungeon.observe();
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
		PixelScene.shake(4, 1f);
		GLog.w(Messages.get(this, msgKey));
	}

	private ArrayList<Integer> unreachableOpened(ArrayList<Integer> opened){
		PathFinder.buildDistanceMap(Dungeon.hero.pos, passable);
		ArrayList<Integer> result = new ArrayList<>();
		for (int c : opened){
			if (passable[c] && PathFinder.distance[c] == Integer.MAX_VALUE) result.add(c);
		}
		return result;
	}

	//가동된 굴착기까지 암반을 뚫는 발파 예고. 굴착기 쪽에서 동굴 중앙으로 구불구불하게 판다
	private void digTunnelTo(DrillRig rig){
		int x = rig.pos % width(), y = rig.pos / width();
		int tx = CAVE_CX, ty = CAVE_CY;
		boolean any = false;
		for (int step = 0; step < 40 && (x != tx || y != ty); step++){
			boolean moveX = x != tx && (y == ty || Random.Int(2) == 0);
			if (moveX) x += Integer.signum(tx - x); else y += Integer.signum(ty - y);
			int c = cell(x, y);
			if (distance(c, rig.pos) <= 1) continue;
			if (passable[c] && !nearRig(c)) break;
			addStrike(c, 2, DIG, OWNER_NONE);
			//절반 정도는 옆 칸도 함께 파서 굴을 넓힌다
			if (Random.Int(2) == 0){
				int side = moveX ? c + width()*(Random.Int(2) == 0 ? 1 : -1) : c + (Random.Int(2) == 0 ? 1 : -1);
				if (!nearRig(side)) addStrike(side, 2, DIG, OWNER_NONE);
			}
			any = true;
		}
		if (any) yellAs("kasumi", "tunnel");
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

	//메구의 체력이 구간에 닿으면 굴착기 하나를 가동한다. 영웅에게서 가장 가까운 굴착기는 고르지 않는다
	public void activateRig(){
		ArrayList<DrillRig> rigs = new ArrayList<>();
		for (Mob m : mobs){
			if (m instanceof DrillRig && m.alignment == Char.Alignment.NEUTRAL){
				rigs.add((DrillRig) m);
			}
		}
		DrillRig chosen = null;
		if (rigs.size() == 1){
			chosen = rigs.get(0);
		} else if (!rigs.isEmpty()) {
			DrillRig closest = null;
			for (DrillRig r : rigs){
				if (closest == null || trueDistance(r.pos, Dungeon.hero.pos) < trueDistance(closest.pos, Dungeon.hero.pos)){
					closest = r;
				}
			}
			rigs.remove(closest);
			chosen = Random.element(rigs);
		}
		yellAs("kasumi", "rig_on");
		if (chosen != null){
			chosen.activate();
			digTunnelTo(chosen);
		}
	}

	//가동 중인 굴착기가 부서졌다
	public void rigDestroyed(DrillRig rig){
		//부서진 자리에 온천이 솟는다
		for (int n : PathFinder.NEIGHBOURS9){
			int c = rig.pos + n;
			if (n != 0) makeSpring(c);
		}
		if (heroFOV[rig.pos]) CellEmitter.get(rig.pos).burst(Speck.factory(Speck.STEAM), 12);

		Megu megu = megu();
		if (megu == null) return;
		megu.loseCharge();
		if (megu.rigsActivated >= megu.totalRigs() && phase == PHASE_1){
			startPhase2();
		}
	}

	//2페이즈: 중앙 굴착공이 터지고 카스미가 내려온다
	private void startPhase2(){
		phase = PHASE_2;
		geyserTimer = 0;
		int center = cell(CENTER_X, CENTER_Y);
		for (int n : PathFinder.NEIGHBOURS9){
			makeSpring(center + n);
			if (heroFOV[center+n]) CellEmitter.get(center + n).burst(Speck.factory(Speck.STEAM), 8);
		}
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		collapse(CENTER_X, CENTER_Y, 10.5f, 8f, 0.15f, "collapse_2");
		openRamps();
		Dungeon.observe();

		yellAs("megu", "phase2_megu");
		Kasumi k = kasumi();
		if (k != null) k.descend();
		BossHealthBar.bleed(true);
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

	//보스 한 명이 쓰러졌다
	public void bossDown(Mob boss){
		Megu megu = megu();
		Kasumi kasumi = kasumi();
		if ((megu != null && megu != boss) || (kasumi != null && kasumi != boss)){
			collapse(CENTER_X, CENTER_Y + 2, 14.5f, 12f, 0.22f, "collapse_3");
		}
		if (megu != null && megu != boss){
			phase = PHASE_3;
			BossHealthBar.assignBoss(megu);
			BossHealthBar.bleed(true);
			megu.enrage();
		} else if (kasumi != null && kasumi != boss){
			phase = PHASE_3;
			BossHealthBar.assignBoss(kasumi);
			BossHealthBar.bleed(true);
			kasumi.enrage();
		} else {
			finishFight(boss.pos);
		}
	}

	private void finishFight(int lastPos){
		if (phase == PHASE_DONE) return;
		phase = PHASE_DONE;
		clearStrikes();

		unseal();
		GameScene.bossSlain();

		//땅이 갈라지며 동굴에 진짜 온천이 솟는다
		for (int c = 0; c < length(); c++){
			if (insideArena(c) && map[c] == Terrain.EMPTY_DECO && Random.Int(3) == 0) makeSpring(c);
		}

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

		yellAs("megu", "victory_megu");
		yellAs("kasumi", "victory_kasumi");
		GLog.p(Messages.get(this, "victory"));
	}

	//온천 웅덩이를 만든다 (빈 바닥만)
	public void makeSpring(int c){
		if (!insideArena(c) || nearRig(c)) return;
		int t = map[c];
		if (t == Terrain.EMPTY || t == Terrain.EMPTY_DECO || t == Terrain.EMPTY_SP || t == Terrain.GRASS
				|| t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS || t == Terrain.EMBERS){
			set(c, Terrain.WATER);
			GameScene.updateMap(c);
		}
	}

	//폭약에 휘말린 암벽과 바위 더미는 무너져 길이 된다
	private boolean breakRock(int c){
		if (!isDiggable(c)) return false;
		set(c, Terrain.EMPTY_DECO);
		markDiscoverable(c);
		if (heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(Speck.ROCK), 4);
		return true;
	}

	//무너진 칸과 그 주변을 시야로 밝힐 수 있게 한다 (곡괭이로 캔 칸과 같은 처리)
	private void markDiscoverable(int c){
		for (int n : PathFinder.NEIGHBOURS9){
			if (c + n >= 0 && c + n < length()) discoverable[c + n] = true;
		}
	}

	// ===================== 예고 공격 =====================

	public void addStrike(int cell, int turns, int type, int owner){
		if (cell < 0 || cell >= length()) return;
		if (!insideArena(cell)) return;
		//암벽과 바위는 폭발에 휘말리면 무너지므로 표시한다
		if (solid[cell] && !(isDiggable(cell) && (type == BLAST || type == BLAST_CENTER || type == DIG))) return;
		for (int[] s : strikes){
			if (s[0] == cell && s[1] == turns && s[2] == type) return;
		}
		strikes.add(new int[]{cell, turns, type, owner});
		GameScene.targetedCell(cell, strikeColor(type), turns);
	}

	public void addBlast(int center, int turns, int owner){
		for (int n : PathFinder.NEIGHBOURS9){
			addStrike(center + n, turns, n == 0 ? BLAST_CENTER : BLAST, owner);
		}
	}

	private static int strikeColor(int type){
		switch (type){
			case BLAST: case BLAST_CENTER: return BLAST_COLOR;
			case FLAME: return FLAME_COLOR;
			case GEYSER: return GEYSER_COLOR;
			case ROCK: return ROCK_COLOR;
			case DIG: default: return DIG_COLOR;
		}
	}

	public boolean hasPendingStrikes(){
		return !strikes.isEmpty();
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
		if (megu() == null && kasumi() == null){
			finishFight(Dungeon.hero.pos);
			return;
		}

		hazardTurn++;
		resolveStrikes();

		//온천 웅덩이에 서 있으면 몸이 풀린다: 잠긴 층에서도 자연 회복이 이어지고, 2턴마다 체력 1 회복
		Hero hero = Dungeon.hero;
		if (map[hero.pos] == Terrain.WATER && !hero.flying){
			LockedFloor lock = hero.buff(LockedFloor.class);
			if (lock != null) lock.addTime(1.5f);
			if (hazardTurn % 2 == 0 && hero.HP < hero.HT){
				hero.HP = Math.min(hero.HT, hero.HP + 1);
				hero.sprite.emitter().burst(Speck.factory(Speck.STEAM), 2);
			}
		}

		//2페이즈부터 간헐천이 터진다
		if (phase >= PHASE_2){
			geyserTimer++;
			if (geyserTimer >= GEYSER_PERIOD){
				geyserTimer = 0;
				ArrayList<Integer> pools = new ArrayList<>();
				for (int c = 0; c < length(); c++){
					if (insideArena(c) && map[c] == Terrain.WATER && distance(c, hero.pos) <= 6) pools.add(c);
				}
				int count = Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 4 : 3;
				for (int i = 0; i < count && !pools.isEmpty(); i++){
					int c = pools.remove(Random.Int(pools.size()));
					addStrike(c, 1, GEYSER, OWNER_NONE);
					for (int n : PathFinder.NEIGHBOURS4){
						addStrike(c + n, 1, GEYSER, OWNER_NONE);
					}
				}
				Sample.INSTANCE.play(Assets.Sounds.GAS, 0.6f, 0.7f);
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

		HashSet<Char> hit = new HashSet<>();
		boolean blast = false, flame = false, geyser = false, rock = false, broke = false;

		for (int[] s : firing){
			int c = s[0], type = s[2], owner = s[3];
			boolean seen = heroFOV[c];
			switch (type){
				case BLAST: case BLAST_CENTER: case DIG:
					blast = true;
					if (seen){
						CellEmitter.center(c).burst(BlastParticle.FACTORY, type == BLAST_CENTER ? 8 : 4);
						CellEmitter.get(c).burst(SmokeParticle.FACTORY, 2);
					}
					if (breakRock(c)) broke = true;
					break;
				case FLAME:
					flame = true;
					if (seen) CellEmitter.get(c).burst(FlameParticle.FACTORY, 6);
					break;
				case GEYSER:
					geyser = true;
					if (seen) CellEmitter.get(c).burst(Speck.factory(Speck.STEAM), 6);
					break;
				case ROCK:
					rock = true;
					if (seen){
						CellEmitter.get(c - width()).start(Speck.factory(Speck.ROCK), 0.07f, 6);
						CellEmitter.get(c).burst(Speck.factory(Speck.DUST), 3);
					}
					break;
			}
			hitChar(Actor.findChar(c), type, owner, hit);
			//폭약이 터진 자리 절반 정도에 온천이 솟는다
			if (type == BLAST_CENTER && Random.Int(2) == 0) makeSpring(c);
		}

		if (broke){
			GameScene.updateMap();
			Dungeon.observe();
		}
		if (blast){
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			PixelScene.shake(2, 0.3f);
		}
		if (flame) Sample.INSTANCE.play(Assets.Sounds.BURNING);
		if (geyser) Sample.INSTANCE.play(Assets.Sounds.WATER, 1f, 0.6f);
		if (rock){
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			PixelScene.shake(3, 0.5f);
		}
	}

	//예고 공격에 맞으면 보스 점수 200점 감점. 카스미의 발파(발파 지시, 연쇄 발파, 굴착 계획도, 땅굴)에 맞으면 보스 도전 배지를 받을 수 없다
	public static final int HIT_SCORE_PENALTY = 200;

	private float damageMulti(){
		return Dungeon.isChallenged(Challenges.STRONGER_BOSSES) ? 1.25f : 1f;
	}

	public void hitChar(Char ch, int type, int owner, HashSet<Char> hit){
		if (ch == null || !ch.isAlive() || hit.contains(ch)) return;
		if (owner == OWNER_MEGU && ch instanceof Megu) return;
		if (owner == OWNER_KASUMI && ch instanceof Kasumi) return;
		hit.add(ch);

		//굴착기: 보스들의 공격에도 부서진다
		if (ch instanceof DrillRig){
			if (owner == OWNER_NONE) return;
			ch.damage(type == FLAME ? Random.NormalIntRange(10, 16) : Random.NormalIntRange(15, 25), new FriendlyFire());
			return;
		}

		//아군 공격: 같은 편끼리 맞으면 큰 피해를 받고, 둘이 1턴 동안 말다툼하며 멈춘다
		if (ch instanceof Megu || ch instanceof Kasumi){
			if (owner == OWNER_NONE && type == GEYSER){
				ch.damage(Random.NormalIntRange(6, 11), new Geyser());
				return;
			}
			ch.damage(Random.NormalIntRange(8, 14), new FriendlyFire());
			//말다툼은 너무 자주 일어나지 않도록 6턴에 한 번까지만
			if (owner != OWNER_NONE && hazardTurn - lastBicker >= BICKER_COOLDOWN){
				lastBicker = hazardTurn;
				startBicker(ch instanceof Megu);
			}
			return;
		}

		int dmg;
		Object src;
		switch (type){
			case BLAST: case BLAST_CENTER: case DIG: default:
				dmg = Random.NormalIntRange(8, 14);
				src = new Explosion();
				break;
			case FLAME:
				dmg = Random.NormalIntRange(6, 12);
				src = new Flame();
				break;
			case GEYSER:
				dmg = Random.NormalIntRange(6, 11);
				src = new Geyser();
				break;
			case ROCK:
				dmg = Random.NormalIntRange(8, 14);
				src = new FallingRock();
				break;
		}
		dmg = Math.round(dmg * damageMulti());
		dmg -= ch.drRoll();
		if (dmg > 0) ch.damage(dmg, src);
		if (type == FLAME && ch.isAlive() && !water[ch.pos]){
			Buff.affect(ch, Burning.class).reignite(ch, 4f);
		}

		if (ch == Dungeon.hero){
			Statistics.bossScores[2] -= HIT_SCORE_PENALTY;
			Statistics.scoreAlert(-HIT_SCORE_PENALTY, "boss");
			if (owner == OWNER_KASUMI) Statistics.qualifiedForBossChallengeBadge = false;
			Dungeon.hero.interrupt();
		}
	}

	//meguWasHit: 카스미의 발파에 메구가 맞았으면 true, 메구의 공격에 카스미가 맞았으면 false
	private void startBicker(boolean meguWasHit){
		Megu megu = megu();
		Kasumi kasumi = kasumi();
		if (megu != null) megu.bicker();
		if (kasumi != null) kasumi.bicker();
		if (meguWasHit){
			yellAs("megu", "ff_megu_hit");
			yellAs("kasumi", "ff_megu_hit_reply");
		} else {
			yellAs("kasumi", "ff_kasumi_hit");
			yellAs("megu", "ff_kasumi_hit_reply");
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

	//두 보스끼리, 또는 굴착기가 보스의 공격에 맞았을 때의 출처
	public static class FriendlyFire {}

	// ===================== 지형 설명 =====================

	@Override
	public String tileName( int tile ) {
		switch (tile) {
			case Terrain.WATER:
				return Messages.get(HotSpringBossLevel.class, "spring_name");
			case Terrain.STATUE: case Terrain.MINE_BOULDER:
				return Messages.get(HotSpringBossLevel.class, "rock_name");
			case Terrain.EMPTY_SP:
				return Messages.get(HotSpringBossLevel.class, "ledge_name");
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
			case Terrain.STATUE: case Terrain.MINE_BOULDER:
				return Messages.get(HotSpringBossLevel.class, "rock_desc");
			case Terrain.WALL: case Terrain.WALL_DECO:
				return Messages.get(HotSpringBossLevel.class, "wall_desc");
			case Terrain.EMPTY_SP:
				return Messages.get(HotSpringBossLevel.class, "ledge_desc");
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
		CavesLevel.addCavesVisuals(this, visuals);
		return visuals;
	}

	// ===================== 저장 =====================

	private static final String PHASE = "phase";
	private static final String STRIKES = "strikes";
	private static final String HAZARD_TURN = "hazard_turn";
	private static final String GEYSER_TIMER = "geyser_timer";
	private static final String LAST_BICKER = "last_bicker";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PHASE, phase);
		int[] flat = new int[strikes.size()*4];
		for (int i = 0; i < strikes.size(); i++){
			System.arraycopy(strikes.get(i), 0, flat, i*4, 4);
		}
		bundle.put(STRIKES, flat);
		bundle.put(HAZARD_TURN, hazardTurn);
		bundle.put(GEYSER_TIMER, geyserTimer);
		bundle.put(LAST_BICKER, lastBicker);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		phase = bundle.getInt(PHASE);
		strikes.clear();
		if (bundle.contains(STRIKES)){
			int[] flat = bundle.getIntArray(STRIKES);
			for (int i = 0; i + 3 < flat.length; i += 4){
				strikes.add(new int[]{flat[i], flat[i+1], flat[i+2], flat[i+3]});
			}
		}
		hazardTurn = bundle.getInt(HAZARD_TURN);
		geyserTimer = bundle.getInt(GEYSER_TIMER);
		lastBicker = bundle.contains(LAST_BICKER) ? bundle.getInt(LAST_BICKER) : -100;
	}

	//불러온 뒤 남아 있던 예고 공격을 다시 표시한다
	public void showPendingStrikes(){
		for (int[] s : strikes){
			GameScene.targetedCell(s[0], strikeColor(s[2]), s[1]);
		}
	}
}
