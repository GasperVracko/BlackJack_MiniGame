package si.um.feri.vracko.screen;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;

import java.util.function.Consumer;

import si.um.feri.vracko.SettingsState.NumOfDecksState;
import si.um.feri.vracko.BlackJackMiniGame;
import si.um.feri.vracko.common.GameManager;
import si.um.feri.vracko.config.GameConfig;
import si.um.feri.vracko.model.Chip;

public class SettingsScreen extends BaseScreen {
    private static final int MIN_CHIPS = Chip.SMALLEST_VALUE;
    private static final int MAX_CHIPS = 500;
    private static final int CHIPS_STEP = 10;

    private static final float SIDE_PADDING = 30f;
    private static final float TEXT_SCALE = 1.1f;
    private static final float NAME_FIELD_HEIGHT = 70f;
    private static final float CHIPS_VALUE_WIDTH = 65f;
    private static final float DECK_OPTION_SPACING = 24f;
    private static final float CHECKBOX_TEXT_SCALE = 0.7f;
    private static final float CHECKBOX_TEXT_SPACING = 6f;
    private static final float CHECKBOX_WIDTH = 40f;
    private static final float CHECKBOX_HEIGHT = 34f;

    public SettingsScreen(BlackJackMiniGame game) {
        super(game);
    }

    @Override
    protected Actor createUi() {
        // One row per setting: name on the left, control on the right. Everything fits without scrolling.
        Table panel = createPanel(SIDE_PADDING);

        addRow(panel, new Label("Your name", skin), createNameField()).width(GameConfig.settingsControlWidth).height(NAME_FIELD_HEIGHT);
        addRow(panel, new Label("Starting chips", skin), createChipsControl());
        addRow(panel, new Label("Number of decks", skin), createDecksControl());
        addSwitchRow(panel, "Dealer hits on soft 17", GameManager.DEALER_HIT_SOFT_17_ENABLED, GameManager.INSTANCE::setDealerHitSoft17);
        addSwitchRow(panel, "Dealer hole card (US rules)", GameManager.DEALER_HOLE_CARD_ENABLED, GameManager.INSTANCE::setDealerHoleCard);
        addSwitchRow(panel, "Music", GameManager.MUSIC_ENABLED, this::setMusicEnabled);
        addSwitchRow(panel, "Sound effects", GameManager.SOUND_EFFECTS_ENABLED, GameManager.INSTANCE::setSoundEffectsState);

        return createPanelScreen("Settings", panel);
    }

    private void setMusicEnabled(boolean enabled) {
        GameManager.INSTANCE.setMusicState(enabled);
        if (enabled) {
            game.playMenuMusic();
        } else {
            game.stopMusic();
        }
    }

    private Cell<Actor> addRow(Table panel, Label nameLabel, Actor control) {
        nameLabel.setFontScale(TEXT_SCALE);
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
        onClick(nameLabel, checkBox::toggle);
        addRow(panel, nameLabel, checkBox);
    }

    private CheckBox createCheckBox(String text) {
        CheckBox checkBox = new CheckBox(text, skin);
        checkBox.getLabel().setFontScale(CHECKBOX_TEXT_SCALE);
        checkBox.getLabelCell().padLeft(CHECKBOX_TEXT_SPACING);
        checkBox.getImage().setScaling(Scaling.fit);
        checkBox.getImageCell().size(CHECKBOX_WIDTH, CHECKBOX_HEIGHT);
        return checkBox;
    }

    private Actor createNameField() {
        TextField nameField = new TextField(GameManager.playerName, skin);
        nameField.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String name = nameField.getText();
                GameManager.INSTANCE.setName(name.isEmpty() ? GameManager.DEFAULT_NAME : name);
            }
        });
        return nameField;
    }

    private Actor createChipsControl() {
        Label valueLabel = new Label(String.valueOf(GameManager.numOfChips), skin);
        valueLabel.setFontScale(TEXT_SCALE);
        valueLabel.setAlignment(Align.right);

        Slider slider = new Slider(MIN_CHIPS, MAX_CHIPS, CHIPS_STEP, false, skin);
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
        control.add(slider).width(GameConfig.settingsControlWidth - CHIPS_VALUE_WIDTH + knobOverhang).padLeft(-knobOverhang);
        control.add(valueLabel).width(CHIPS_VALUE_WIDTH);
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
            control.add(checkBox).padRight(DECK_OPTION_SPACING);
        }
        return control;
    }
}
