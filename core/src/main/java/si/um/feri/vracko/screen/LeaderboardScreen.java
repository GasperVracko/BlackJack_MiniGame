package si.um.feri.vracko.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import si.um.feri.vracko.BlackJackMiniGame;
import si.um.feri.vracko.assets.AssetDescriptors;
import si.um.feri.vracko.assets.RegionNames;
import si.um.feri.vracko.config.GameConfig;
import si.um.feri.vracko.common.GameManager;
import si.um.feri.vracko.common.SoftScaleViewport;
import si.um.feri.vracko.model.Player;

import java.util.Comparator;
import java.util.List;

public class LeaderboardScreen extends ScreenAdapter {
    private static final float COLUMN_PAD = 12f;
    private static final float RANK_WIDTH = 70f;
    private static final float NAME_WIDTH = 440f;
    private static final float SCORE_WIDTH = 170f;
    private static final float LIST_WIDTH = COLUMN_PAD * 2 + RANK_WIDTH + NAME_WIDTH + SCORE_WIDTH;
    private static final float SCROLLBAR_WIDTH = 14f;

    private static final Color HEADER_COLOR = new Color(0.506f, 0.937f, 0.914f, 1f);
    private static final Color OWN_ROW_COLOR = new Color(0.29f, 0.55f, 0.545f, 0.45f);
    /** Gold, silver and bronze. */
    private static final Color[] MEDAL_COLORS = {
        new Color(1f, 0.82f, 0.25f, 1f),
        new Color(0.75f, 0.8f, 0.86f, 1f),
        new Color(0.9f, 0.58f, 0.32f, 1f)
    };

    private final BlackJackMiniGame game;
    private final AssetManager assetManager;
    private TextureAtlas gameplayAtlas;
    private SoftScaleViewport viewport;
    private Stage stage;
    private Skin skin;
    private Actor root;
    private final List<Player> players;

    public LeaderboardScreen(BlackJackMiniGame game) {
        this.game = game;
        assetManager = game.getAssetManager();

        this.players = GameManager.getResults();

    }

    @Override
    public void show() {
        viewport = new SoftScaleViewport();
        stage = new Stage(viewport, game.getBatch());

        skin = assetManager.get(AssetDescriptors.UI_SKIN);
        gameplayAtlas = assetManager.get(AssetDescriptors.GAMEPLAY);

        players.sort(Comparator.comparingInt(Player::getScore).reversed());

        root = createUi();
        stage.addActor(root);
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        viewport.fill(root);
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        stage.dispose();
    }

    private Actor createUi() {
        Table rootTable = new Table();
        TextureRegion backgroundRegion = gameplayAtlas.findRegion(RegionNames.BACKGROUND);
        rootTable.setBackground(new TextureRegionDrawable(backgroundRegion));

        Label titleLabel = new Label("Leaderboard", skin);
        titleLabel.setFontScale(1.8f);
        rootTable.add(titleLabel).padBottom(5).row();

        Table panel = new Table();
        panel.setBackground(skin.newDrawable("white", new Color(0f, 0f, 0f, 0.45f)));
        panel.pad(8, 20, 8, 20);

        Table header = new Table();
        addColumns(header, "#", "Name", "Hands won", HEADER_COLOR);
        panel.add(header).left().height(GameConfig.leaderboardRowHeight).row();
        panel.add(new Image(skin.newDrawable("white", HEADER_COLOR))).growX().height(2).row();

        float listHeight = GameConfig.leaderboardRowHeight * GameConfig.leaderboardVisibleRows;
        if (players.isEmpty()) {
            panel.add(new Label("No results yet. Play a few hands!", skin)).height(listHeight);
        } else {
            ScrollPane scrollPane = createPlayerList();
            panel.add(scrollPane).width(LIST_WIDTH + SCROLLBAR_WIDTH).height(listHeight);
            // Without this the mouse wheel does nothing
            stage.setScrollFocus(scrollPane);
        }
        rootTable.add(panel).row();

        TextButton backButton = new TextButton("Back", skin);
        backButton.getLabel().setFontScale(GameConfig.menuButtonFontScale);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new MenuScreen(game));
            }
        });
        rootTable.add(backButton).width(GameConfig.menuBackButtonWidth).height(GameConfig.menuButtonHeight).padTop(8);

        return rootTable;
    }

    private ScrollPane createPlayerList() {
        Table list = new Table();
        list.top().left();

        int rank = 0;
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            // Players with the same score share a rank
            if (i == 0 || player.getScore() != players.get(i - 1).getScore()) {
                rank = i + 1;
            }

            Table row = new Table();
            if (player.getName().equals(GameManager.playerName)) {
                row.setBackground(skin.newDrawable("white", OWN_ROW_COLOR));
            }
            Color color = rank <= MEDAL_COLORS.length ? MEDAL_COLORS[rank - 1] : Color.WHITE;
            addColumns(row, String.valueOf(rank), player.getName(), String.valueOf(player.getScore()), color);
            list.add(row).height(GameConfig.leaderboardRowHeight).row();
        }

        BaseDrawable track = (BaseDrawable) skin.newDrawable("white", new Color(0f, 0f, 0f, 0.5f));
        BaseDrawable knob = (BaseDrawable) skin.newDrawable("white", HEADER_COLOR);
        track.setMinWidth(SCROLLBAR_WIDTH);
        knob.setMinWidth(SCROLLBAR_WIDTH);
        knob.setMinHeight(40);

        ScrollPane.ScrollPaneStyle style = new ScrollPane.ScrollPaneStyle();
        style.vScroll = track;
        style.vScrollKnob = knob;
        ScrollPane scrollPane = new ScrollPane(list, style) {
            @Override
            protected float getMouseWheelY() {
                return GameConfig.leaderboardRowHeight * 2; // whole rows, so the wheel never leaves one cut in half
            }
        };
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false);
        scrollPane.setOverscroll(false, false);
        return scrollPane;
    }

    /** The header and all rows use the same fixed widths, so the columns always line up. */
    private void addColumns(Table row, String rank, String name, String score, Color color) {
        Label rankLabel = new Label(rank, skin);
        Label nameLabel = new Label(name, skin);
        nameLabel.setEllipsis(true);
        Label scoreLabel = new Label(score, skin);
        scoreLabel.setAlignment(Align.right);
        rankLabel.setColor(color);
        nameLabel.setColor(color);
        scoreLabel.setColor(color);

        row.add(rankLabel).width(RANK_WIDTH).padLeft(COLUMN_PAD);
        row.add(nameLabel).width(NAME_WIDTH);
        row.add(scoreLabel).width(SCORE_WIDTH).padRight(COLUMN_PAD);
    }
}
