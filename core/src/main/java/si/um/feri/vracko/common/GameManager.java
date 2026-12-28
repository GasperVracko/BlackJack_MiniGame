package si.um.feri.vracko.common;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import si.um.feri.vracko.SettingsState.NumOfDecksState;
import si.um.feri.vracko.BlackJackMiniGame;
import si.um.feri.vracko.model.Player;

public class GameManager {

    public static final GameManager INSTANCE = new GameManager();
    public static final String DEFAULT_NAME = "Player";
    private static final int DEFAULT_CHIPS = 250;
    private static final int DEFAULT_VOLUME = 100;
    private static final String INIT_DECK_NUM = "initDeckNum";
    private static final String VOLUME = "volume";
    private static final String MUSIC_STATE = "musicState";
    private static final String SOUND_EFFECTS_STATE = "soundEffectsState";
    private static final String DEALER_HIT_SOFT_17 = "dealerHitSoft17";
    private static final String DEALER_HOLE_CARD = "dealerHoleCard";
    private static final String RESULTS_FILE = "results.json";
    private static final String NAME = "nameState";
    private static final String NUM_OF_CHIPS = "numOfChips";
    private static int volume;
    public static boolean MUSIC_ENABLED;
    public static boolean SOUND_EFFECTS_ENABLED;
    public static boolean DEALER_HIT_SOFT_17_ENABLED;
    public static boolean DEALER_HOLE_CARD_ENABLED;
    public static String playerName;
    public static int numOfChips;
    private static NumOfDecksState initDeckNum;
    private final Preferences PREFS;
    private static List<Player> results;

    private GameManager() {
        PREFS = Gdx.app.getPreferences(BlackJackMiniGame.class.getSimpleName());
        int deckNum = PREFS.getInteger(INIT_DECK_NUM, NumOfDecksState.SIX.getValue());
        initDeckNum = NumOfDecksState.fromValue(deckNum);
        volume = PREFS.getInteger(VOLUME, DEFAULT_VOLUME);
        MUSIC_ENABLED = PREFS.getBoolean(MUSIC_STATE, true);
        SOUND_EFFECTS_ENABLED = PREFS.getBoolean(SOUND_EFFECTS_STATE, true);
        DEALER_HIT_SOFT_17_ENABLED = PREFS.getBoolean(DEALER_HIT_SOFT_17, false);
        DEALER_HOLE_CARD_ENABLED = PREFS.getBoolean(DEALER_HOLE_CARD, false);
        playerName = PREFS.getString(NAME, DEFAULT_NAME);
        numOfChips = PREFS.getInteger(NUM_OF_CHIPS, DEFAULT_CHIPS);
        loadResults();
    }

    public NumOfDecksState getInitDeckNum() {
        return initDeckNum;
    }

    public void setInitDeckNum(NumOfDecksState state) {
        initDeckNum = state;
        PREFS.putInteger(INIT_DECK_NUM, state.getValue()).flush();
    }

    /** Volume of the music and the sound effects, in percent. */
    public int getVolume() {
        return volume;
    }

    public void setVolume(int percent) {
        volume = percent;
        PREFS.putInteger(VOLUME, percent).flush();
    }

    public void setMusicState(boolean state) {
        MUSIC_ENABLED = state;
        PREFS.putBoolean(MUSIC_STATE, state).flush();
    }

    public void setSoundEffectsState(boolean state) {
        SOUND_EFFECTS_ENABLED = state;
        PREFS.putBoolean(SOUND_EFFECTS_STATE, state).flush();
    }

    public void setDealerHitSoft17(boolean state) {
        DEALER_HIT_SOFT_17_ENABLED = state;
        PREFS.putBoolean(DEALER_HIT_SOFT_17, state).flush();
    }

    public void setDealerHoleCard(boolean state) {
        DEALER_HOLE_CARD_ENABLED = state;
        PREFS.putBoolean(DEALER_HOLE_CARD, state).flush();
    }

    public void setName(String name) {
        playerName = name;
        PREFS.putString(NAME, name).flush();
    }

    public void setNumOfChips(int chips) {
        numOfChips = chips;
        PREFS.putInteger(NUM_OF_CHIPS, chips).flush();
    }

    /** Adds the wins to the player's score on the leaderboard. */
    public static void addWins(String name, int wins) {
        Player player = findPlayer(name);
        if (player == null) {
            results.add(new Player(name, wins));
        } else {
            player.setScore(player.getScore() + wins);
        }
        saveResults();
    }

    private static Player findPlayer(String name) {
        for (Player player : results) {
            if (player.getName().equals(name)) {
                return player;
            }
        }
        return null;
    }

    public static List<Player> getResults() {
        return results;
    }

    private static void loadResults() {
        FileHandle file = Gdx.files.local(RESULTS_FILE);
        // On the first run, no results have been saved yet
        Player[] saved = file.exists() ? createJson().fromJson(Player[].class, file) : null;
        results = saved != null ? new ArrayList<>(Arrays.asList(saved)) : new ArrayList<>();
    }

    private static void saveResults() {
        Gdx.files.local(RESULTS_FILE).writeString(createJson().toJson(results), false);
    }

    private static Json createJson() {
        Json json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        return json;
    }
}
