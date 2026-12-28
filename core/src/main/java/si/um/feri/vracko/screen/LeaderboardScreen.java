package si.um.feri.vracko.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable;
import com.badlogic.gdx.utils.Align;
import si.um.feri.vracko.BlackJackMiniGame;
import si.um.feri.vracko.config.GameConfig;
import si.um.feri.vracko.common.GameManager;
import si.um.feri.vracko.model.Player;

import java.util.Comparator;
import java.util.List;

public class LeaderboardScreen extends BaseScreen {
    private static final float COLUMN_PAD = 12f;
    private static final float RANK_WIDTH = 70f;
    private static final float NAME_WIDTH = 440f;
    private static final float SCORE_WIDTH = 170f;
    private static final float LIST_WIDTH = COLUMN_PAD * 2 + RANK_WIDTH + NAME_WIDTH + SCORE_WIDTH;
    private static final float SIDE_PADDING = 20f;
    private static final float HEADER_LINE_HEIGHT = 2f;
    private static final float SCROLLBAR_WIDTH = 14f;
    private static final float SCROLLBAR_KNOB_MIN_HEIGHT = 40f;
    private static final int ROWS_PER_WHEEL_STEP = 2;

    private static final Color HEADER_COLOR = new Color(0.506f, 0.937f, 0.914f, 1f);
    private static final Color OWN_ROW_COLOR = new Color(0.29f, 0.55f, 0.545f, 0.45f);
    private static final Color SCROLLBAR_TRACK_COLOR = new Color(0f, 0f, 0f, 0.5f);
    /** Gold, silver and bronze. */
    private static final Color[] MEDAL_COLORS = {
        GameConfig.gold,
        new Color(0.75f, 0.8f, 0.86f, 1f),
        new Color(0.9f, 0.58f, 0.32f, 1f)
    };

    private final List<Player> players = GameManager.getResults();

    public LeaderboardScreen(BlackJackMiniGame game) {
        super(game);
        players.sort(Comparator.comparingInt(Player::getScore).reversed());
    }

    @Override
    protected Actor createUi() {
        Table panel = createPanel(SIDE_PADDING);
        Table header = new Table();
        addColumns(header, "#", "Name", "Hands won", HEADER_COLOR);
        panel.add(header).left().height(GameConfig.leaderboardRowHeight).row();
        panel.add(new Image(skin.newDrawable("white", HEADER_COLOR))).growX().height(HEADER_LINE_HEIGHT).row();

        float listHeight = GameConfig.leaderboardRowHeight * GameConfig.leaderboardVisibleRows;
        if (players.isEmpty()) {
            panel.add(new Label("No results yet. Play a few hands!", skin)).height(listHeight);
        } else {
            ScrollPane scrollPane = createPlayerList();
            panel.add(scrollPane).width(LIST_WIDTH + SCROLLBAR_WIDTH).height(listHeight);
            // Without this the mouse wheel does nothing
            stage.setScrollFocus(scrollPane);
        }

        return createPanelScreen("Leaderboard", panel);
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

        BaseDrawable track = (BaseDrawable) skin.newDrawable("white", SCROLLBAR_TRACK_COLOR);
        BaseDrawable knob = (BaseDrawable) skin.newDrawable("white", HEADER_COLOR);
        track.setMinWidth(SCROLLBAR_WIDTH);
        knob.setMinWidth(SCROLLBAR_WIDTH);
        knob.setMinHeight(SCROLLBAR_KNOB_MIN_HEIGHT);

        ScrollPane.ScrollPaneStyle style = new ScrollPane.ScrollPaneStyle();
        style.vScroll = track;
        style.vScrollKnob = knob;
        ScrollPane scrollPane = new ScrollPane(list, style) {
            @Override
            protected float getMouseWheelY() {
                return GameConfig.leaderboardRowHeight * ROWS_PER_WHEEL_STEP; // whole rows, so the wheel never leaves one cut in half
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
