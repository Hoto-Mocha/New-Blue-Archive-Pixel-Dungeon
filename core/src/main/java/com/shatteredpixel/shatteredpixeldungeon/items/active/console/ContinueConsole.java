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

package com.shatteredpixel.shatteredpixeldungeon.items.active.console;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.console.fantasy.FantasyConsoleContent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.console.fighter.FighterConsoleContent;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.console.sandbox.SandboxConsoleContent;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndYuzuConsole;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndYuzuFighterConsole;

public class ContinueConsole extends Console {
    {
        image = ItemSpriteSheet.CONTINUE_CONSOLE;
    }

    @Override
    public void showWindow(Hero hero) {
        if (hero.buff(FighterConsoleContent.FighterConsoleBuff.class) != null) {
            GameScene.show(new WndYuzuFighterConsole(new FighterConsole(), hero, false));
            detach(hero.belongings.backpack);
            return;
        } else if (hero.buff(FantasyConsoleContent.FantasyConsoleBuff.class) != null) {
            GameScene.show(new WndYuzuConsole(new FantasyConsole(), hero, false));
            detach(hero.belongings.backpack);
            return;
        } else if (hero.buff(SandboxConsoleContent.SandboxConsoleBuff.class) != null) {
            GameScene.show(new WndYuzuConsole(new SandboxConsole(), hero, false));
            detach(hero.belongings.backpack);
            return;
        }

        hero.yellW("no_active_console");
    }

    @Override
    public int value() {
        return 50/5;
    }
}
