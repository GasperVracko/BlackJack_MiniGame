package si.um.feri.vracko.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;

import si.um.feri.vracko.BlackJackMiniGame;
import si.um.feri.vracko.assets.AssetDescriptors;
import si.um.feri.vracko.assets.RegionNames;
import si.um.feri.vracko.common.SoftScaleViewport;
import si.um.feri.vracko.config.GameConfig;

/** What all screens share: the stage, resizing, cleaning up and the common UI pieces. */
abstract class BaseScreen extends ScreenAdapter {
    protected static final Color PANEL_COLOR = new Color(0f, 0f, 0f, 0.45f);
    private static final float PANEL_PADDING = 8f;
    private static final float PANEL_TITLE_SPACING = 5f;

    protected final BlackJackMiniGame game;
    protected SoftScaleViewport viewport;
    protected Stage stage;
    protected Skin skin;
    protected TextureAtlas atlas;
    private Actor root;

    protected BaseScreen(BlackJackMiniGame game) {
        this.game = game;
    }

    /** Creates the actor that fills the whole window. */
    protected abstract Actor createUi();

    @Override
    public void show() {
        viewport = new SoftScaleViewport();
        stage = new Stage(viewport, game.getBatch());
        skin = game.getAssetManager().get(AssetDescriptors.UI_SKIN);
        atlas = game.getAssetManager().get(AssetDescriptors.GAMEPLAY);

        root = createUi();
        stage.addActor(root);
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        viewport.fill(root);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0f, 0f, 0f, 0f);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        stage.dispose();
    }

    protected TextureRegionDrawable drawable(String regionName) {
        return new TextureRegionDrawable(atlas.findRegion(regionName));
    }

    protected Table createBackgroundTable() {
        Table table = new Table();
        table.setBackground(drawable(RegionNames.BACKGROUND));
        return table;
    }

    /** The dark box behind the settings and the leaderboard. */
    protected Table createPanel(float sidePadding) {
        Table panel = new Table();
        panel.setBackground(skin.newDrawable("white", PANEL_COLOR));
        panel.pad(PANEL_PADDING, sidePadding, PANEL_PADDING, sidePadding);
        return panel;
    }

    protected Label createTitle(String text) {
        Label title = new Label(text, skin);
        title.setFontScale(GameConfig.titleFontScale);
        return title;
    }

    protected TextButton createButton(String text, float fontScale, Runnable action) {
        TextButton button = new TextButton(text, skin);
        button.getLabel().setFontScale(fontScale);
        onClick(button, action);
        return button;
    }

    protected Cell<TextButton> addMenuButton(Table table, String text, Runnable action) {
        return table.add(createButton(text, GameConfig.menuButtonFontScale, action))
            .size(GameConfig.menuButtonWidth, GameConfig.menuButtonHeight);
    }

    /** A whole screen with a title, the content and a Back button, one below the other. */
    protected Table createPanelScreen(String title, Table content) {
        Table table = createBackgroundTable();
        table.add(createTitle(title)).padBottom(PANEL_TITLE_SPACING).row();
        table.add(content).row();
        addMenuButton(table, "Back", this::openMenu).width(GameConfig.menuBackButtonWidth).padTop(PANEL_PADDING);
        return table;
    }

    protected void openMenu() {
        game.setScreen(new MenuScreen(game));
    }

    protected static void onClick(Actor actor, Runnable action) {
        actor.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        });
    }
}
