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
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.ScreenUtils;

import java.util.function.Consumer;

import si.um.feri.vracko.SettingsState.NumOfDecksState;
import si.um.feri.vracko.assets.AssetDescriptors;
import si.um.feri.vracko.assets.RegionNames;
import si.um.feri.vracko.BlackJackMiniGame;
import si.um.feri.vracko.common.GameManager;
import si.um.feri.vracko.common.SoftScaleViewport;
import si.um.feri.vracko.config.GameConfig;

public class SettingsScreen extends ScreenAdapter {

    private final BlackJackMiniGame game;
    private final AssetManager assetManager;
    private TextureAtlas gameplayAtlas;
    private SoftScaleViewport viewport;
    private Stage stage;
    private Skin skin;
    private Actor root;

    public SettingsScreen(BlackJackMiniGame game) {
        this.game = game;
        assetManager = game.getAssetManager();
    }

    @Override
    public void show() {
        viewport = new SoftScaleViewport();
        stage = new Stage(viewport, game.getBatch());

        gameplayAtlas = assetManager.get(AssetDescriptors.GAMEPLAY);
        skin = assetManager.get(AssetDescriptors.UI_SKIN);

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

        if (GameManager.MUSIC_ENABLED){
            game.menuMusic.play();
        } else {
            game.menuMusic.stop();
        }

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

    private Actor createUi() {
        Table rootTable = new Table();
        TextureRegion backgroundRegion = gameplayAtlas.findRegion(RegionNames.BACKGROUND);
        rootTable.setBackground(new TextureRegionDrawable(backgroundRegion));

        Label titleLabel = new Label("Settings", skin);
        titleLabel.setFontScale(1.8f);
        rootTable.add(titleLabel).padBottom(5).row();

        // One row per setting: name on the left, control on the right. Everything fits without scrolling.
        Table panel = new Table();
        panel.setBackground(skin.newDrawable("white", new Color(0f, 0f, 0f, 0.45f)));
        panel.pad(8, 30, 8, 30);

        addRow(panel, new Label("Your name", skin), createNameField()).width(GameConfig.settingsControlWidth).height(70);
        addRow(panel, new Label("Starting chips", skin), createChipsControl());
        addRow(panel, new Label("Number of decks", skin), createDecksControl());
        addSwitchRow(panel, "Dealer hits on soft 17", GameManager.DEALER_HIT_SOFT_17_ENABLED, GameManager.INSTANCE::setDealerHitSoft17);
        addSwitchRow(panel, "Dealer hole card (US rules)", GameManager.DEALER_HOLE_CARD_ENABLED, GameManager.INSTANCE::setDealerHoleCard);
        addSwitchRow(panel, "Music", GameManager.MUSIC_ENABLED, GameManager.INSTANCE::setMusicState);
        addSwitchRow(panel, "Sound effects", GameManager.SOUND_EFFECTS_ENABLED, GameManager.INSTANCE::setSoundEffectsState);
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

    private Cell<Actor> addRow(Table panel, Label nameLabel, Actor control) {
        nameLabel.setFontScale(1.1f);
        panel.add(nameLabel).left().width(GameConfig.settingsLabelWidth).height(GameConfig.settingsRowHeight);
        Cell<Actor> controlCell = panel.add(control).left();
        panel.row();
        return controlCell;
    }

    /** An on/off setting. Clicking its name works too. */
    private void addSwitchRow(Table panel, String name, boolean enabled, Consumer<Boolean> onChange) {
        CheckBox checkBox = createCheckBox(enabled ? "On" : "Off");
        checkBox.setChecked(enabled);
        checkBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                checkBox.setText(checkBox.isChecked() ? "On" : "Off");
                onChange.accept(checkBox.isChecked());
            }
        });

        Label nameLabel = new Label(name, skin);
        nameLabel.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                checkBox.toggle();
            }
        });
        addRow(panel, nameLabel, checkBox);
    }

    private CheckBox createCheckBox(String text) {
        CheckBox checkBox = new CheckBox(text, skin);
        checkBox.getLabel().setFontScale(0.7f);
        checkBox.getLabelCell().padLeft(6);
        checkBox.getImage().setScaling(Scaling.fit);
        checkBox.getImageCell().size(40, 34);
        return checkBox;
    }

    private Actor createNameField() {
        TextField nameField = new TextField(GameManager.playerName, skin);
        nameField.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String name = nameField.getText();
                GameManager.INSTANCE.setName(name.isEmpty() ? "Player" : name);
            }
        });
        return nameField;
    }

    private Actor createChipsControl() {
        Label valueLabel = new Label(String.valueOf(GameManager.numOfChips), skin);
        valueLabel.setFontScale(1.1f);
        valueLabel.setAlignment(Align.right);

        Slider slider = new Slider(10, 500, 10, false, skin);
        slider.setValue(GameManager.numOfChips);
        slider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                int chips = (int) slider.getValue();
                GameManager.INSTANCE.setNumOfChips(chips);
                valueLabel.setText(String.valueOf(chips));
            }
        });

        Table control = new Table();
        // The knob sticks out half its width past each end of the track. The negative padding lines the track up
        // with the other controls; on the right that space stays free so the knob never covers the number
        float knobOverhang = slider.getStyle().knob.getMinWidth() / 2;
        float valueWidth = 65;
        control.add(slider).width(GameConfig.settingsControlWidth - valueWidth + knobOverhang).padLeft(-knobOverhang);
        control.add(valueLabel).width(valueWidth);
        return control;
    }

    private Actor createDecksControl() {
        Table control = new Table();
        ButtonGroup<CheckBox> group = new ButtonGroup<>();
        for (NumOfDecksState state : NumOfDecksState.values()) {
            CheckBox checkBox = createCheckBox(String.valueOf(state.getValue()));
            group.add(checkBox);
            checkBox.setChecked(state == GameManager.INSTANCE.getInitDeckNum());
            checkBox.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (checkBox.isChecked()) {
                        GameManager.INSTANCE.setInitDeckNum(state);
                    }
                }
            });
            control.add(checkBox).padRight(24);
        }
        return control;
    }
}
