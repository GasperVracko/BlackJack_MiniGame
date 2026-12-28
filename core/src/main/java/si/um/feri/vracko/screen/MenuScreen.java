package si.um.feri.vracko.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;

import si.um.feri.vracko.BlackJackMiniGame;
import si.um.feri.vracko.config.GameConfig;

public class MenuScreen extends BaseScreen {

    public MenuScreen(BlackJackMiniGame game) {
        super(game);
    }

    @Override
    public void show() {
        super.show();
        game.playMenuMusic();
    }

    @Override
    protected Actor createUi() {
        Table table = createBackgroundTable();
        table.add(createTitle("BlackJack")).padBottom(20).row();

        addMenuButton(table, "Play", () -> game.setScreen(new GameScreen(game))).padBottom(GameConfig.menuButtonSpacing).row();
        addMenuButton(table, "Leaderboard", () -> game.setScreen(new LeaderboardScreen(game))).padBottom(GameConfig.menuButtonSpacing).row();
        addMenuButton(table, "Settings", () -> game.setScreen(new SettingsScreen(game))).padBottom(GameConfig.menuButtonSpacing).row();
        addMenuButton(table, "Quit", () -> Gdx.app.exit());
        return table;
    }
}
