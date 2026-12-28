package si.um.feri.vracko.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

import si.um.feri.vracko.SettingsState.NumOfDecksState;
import si.um.feri.vracko.BlackJackMiniGame;
import si.um.feri.vracko.common.GameManager;
import si.um.feri.vracko.config.GameConfig;
import si.um.feri.vracko.model.Chip;

public class SettingsScreen extends BaseScreen {
    private static final int MIN_CHIPS = Chip.SMALLEST_VALUE;
    private static final int MAX_CHIPS = 500;
    private static final int CHIPS_STEP = 10;
    private static final int MAX_VOLUME = 100;
    private static final int VOLUME_STEP = 5;

    private static final float TAB_WIDTH = 170f;
    private static final float TAB_HEIGHT = 46f;
    private static final float TAB_SPACING = 6f;
    private static final Color CLOSED_TAB_COLOR = new Color(0f, 0f, 0f, 0.2f);
    private static final float CLOSED_TAB_TEXT_ALPHA = 0.6f;
    private static final float SIDE_PADDING = 30f;
    private static final float CREDIT_DETAILS_SCALE = 0.85f;
    private static final float CREDIT_SPACING = 8f;
    private static final float LICENSE_SPACING = 22f;
    private static final float TEXT_SCALE = 1.1f;
    private static final float NAME_FIELD_HEIGHT = 70f;
    private static final float SLIDER_VALUE_WIDTH = 85f;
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
        Table tabs = new Table();
        tabs.defaults().size(TAB_WIDTH, TAB_HEIGHT).padRight(TAB_SPACING);
        ButtonGroup<TextButton> group = new ButtonGroup<>();
        // The stack keeps all panels the same size, so nothing moves when switching
        Stack panels = new Stack();
        addTab("Gameplay", createGameplayPanel(), tabs, group, panels);
        addTab("Sound", createSoundPanel(), tabs, group, panels);
        addTab("Credits", createCreditsPanel(), tabs, group, panels);

        Table content = new Table();
        content.add(tabs).left().row();
        content.add(panels);
        return createPanelScreen("Settings", content);
    }

    /** Adds a button that shows its panel and hides the others. The first tab starts open. */
    private void addTab(String name, Table panel, Table tabs, ButtonGroup<TextButton> group, Stack panels) {
        // The open tab has the color of the panel, so they look like one piece
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = skin.getFont("font");
        style.up = skin.newDrawable("white", CLOSED_TAB_COLOR);
        style.checked = skin.newDrawable("white", PANEL_COLOR);
        TextButton tab = new TextButton(name, style);
        tab.getLabel().setFontScale(TEXT_SCALE);
        tab.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                showTab(tab, panel);
            }
        });
        group.add(tab);
        tabs.add(tab);
        panels.add(panel);
        showTab(tab, panel);
    }

    private static void showTab(TextButton tab, Table panel) {
        panel.setVisible(tab.isChecked());
        tab.getLabel().getColor().a = tab.isChecked() ? 1f : CLOSED_TAB_TEXT_ALPHA;
    }

    /** One row per setting: name on the left, control on the right. */
    private Table createGameplayPanel() {
        Table panel = createPanel(SIDE_PADDING).top();
        addRow(panel, new Label("Your name", skin), createNameField()).width(GameConfig.settingsControlWidth).height(NAME_FIELD_HEIGHT);
        addRow(panel, new Label("Starting chips", skin), createChipsControl());
        addRow(panel, new Label("Number of decks", skin), createDecksControl());
        addSwitchRow(panel, "Dealer hits on soft 17", GameManager.DEALER_HIT_SOFT_17_ENABLED, GameManager.INSTANCE::setDealerHitSoft17);
        addSwitchRow(panel, "Dealer hole card (US rules)", GameManager.DEALER_HOLE_CARD_ENABLED, GameManager.INSTANCE::setDealerHoleCard);
        return panel;
    }

    private Table createSoundPanel() {
        Table panel = createPanel(SIDE_PADDING).top();
        addRow(panel, new Label("Volume", skin), createVolumeControl());
        addSwitchRow(panel, "Music", GameManager.MUSIC_ENABLED, this::setMusicEnabled);
        addSwitchRow(panel, "Sound effects", GameManager.SOUND_EFFECTS_ENABLED, GameManager.INSTANCE::setSoundEffectsState);
        return panel;
    }

    /** The music and the skin may only be used if their authors are credited. */
    private Table createCreditsPanel() {
        Table panel = createPanel(SIDE_PADDING).top();
        addCredit(panel, "Music", "incompetech.com", "https://incompetech.com",
            "\"Lobby Time\" and \"Airport Lounge\" by Kevin MacLeod, CC BY 4.0");
        addCredit(panel, "Buttons and menus", "ray3k.wordpress.com", "https://ray3k.wordpress.com/pixthulhu-ui-skin-for-libgdx/",
            "Pixthulhu UI by Raymond \"Raeleus\" Buckley, CC BY 4.0");
        addCredit(panel, "Cards, chips and their sounds", "kenney.nl", "https://kenney.nl",
            "Made by Kenney, CC0");
        Label license = createLink("CC BY 4.0: creativecommons.org/licenses/by/4.0", "https://creativecommons.org/licenses/by/4.0/");
        license.setFontScale(CREDIT_DETAILS_SCALE);
        panel.add(license).left().colspan(2).padTop(LICENSE_SPACING);
        return panel;
    }

    /** What it is and a link on the first line, the details on the second. */
    private void addCredit(Table panel, String name, String linkText, String url, String details) {
        Label nameLabel = new Label(name, skin);
        nameLabel.setColor(GameConfig.gold);
        Label detailsLabel = new Label(details, skin);
        detailsLabel.setFontScale(CREDIT_DETAILS_SCALE);

        panel.add(nameLabel).left().expandX().padTop(CREDIT_SPACING);
        panel.add(createLink(linkText, url)).right().padTop(CREDIT_SPACING).row();
        panel.add(detailsLabel).left().colspan(2).row();
    }

    private Label createLink(String text, String url) {
        Label link = new Label(text, skin);
        link.setColor(skin.getColor("field"));
        onClick(link, () -> Gdx.net.openURI(url));
        return link;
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
        return createSlider(MIN_CHIPS, MAX_CHIPS, CHIPS_STEP, GameManager.numOfChips, "", GameManager.INSTANCE::setNumOfChips);
    }

    private Actor createVolumeControl() {
        return createSlider(0, MAX_VOLUME, VOLUME_STEP, GameManager.INSTANCE.getVolume(), "%", volume -> {
            GameManager.INSTANCE.setVolume(volume);
            game.setVolume(volume);
        });
    }

    /** A slider with its value, followed by the unit, on the right. */
    private Actor createSlider(int min, int max, int step, int value, String unit, IntConsumer onChange) {
        Label valueLabel = new Label(value + unit, skin);
        valueLabel.setFontScale(TEXT_SCALE);
        valueLabel.setAlignment(Align.right);

        Slider slider = new Slider(min, max, step, false, skin);
        slider.setValue(value);
        slider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                int newValue = (int) slider.getValue();
                onChange.accept(newValue);
                valueLabel.setText(newValue + unit);
            }
        });

        Table control = new Table();
        // The knob sticks out half its width past each end of the track. The negative padding lines the track up
        // with the other controls; on the right that space stays free so the knob never covers the number
        float knobOverhang = slider.getStyle().knob.getMinWidth() / 2;
        control.add(slider).width(GameConfig.settingsControlWidth - SLIDER_VALUE_WIDTH + knobOverhang).padLeft(-knobOverhang);
        control.add(valueLabel).width(SLIDER_VALUE_WIDTH);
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
