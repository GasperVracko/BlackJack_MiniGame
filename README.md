# BlackJack

A small blackjack game for the desktop, written in Java with [libGDX](https://libgdx.com/). Bet your chips, beat the dealer and collect wins for the leaderboard.

![A split hand at the blackjack table](docs/screenshot.png)

## Installation and Running

**Requirements:** JDK 17 or 21 (newer versions, e.g. 24 or 25, are not supported) and an internet connection for the first run, when Gradle downloads everything it needs. The Android SDK is not required for the desktop version.

1. Download the project:

   ```
   git clone https://github.com/GasperVracko/BlackJack_MiniGame.git
   cd BlackJack_MiniGame
   ```

2. Run the game:

   - macOS / Linux: `./gradlew lwjgl3:run`
   - Windows: `gradlew.bat lwjgl3:run`

The first run may take a few minutes.

**IntelliJ IDEA:** open the project folder, wait for the Gradle sync to finish, then select the **Desktop** configuration and click Run.

---

## How to Play

1. **Bet**: click the 10, 25, 50, 100 and 500 chips to build your bet. Click the pile on the table to take back the last chip. **Rebet** places the same chips as in the last round. The bet is locked once you press **Deal**.
2. **Deal**: you get two cards face up, and the dealer gets one.
3. **Play your hand**:
    - **Hit**: take another card.
    - **Stand**: keep your current total.
    - **Double**: double your bet and take exactly one more card. Only with your first two cards.
    - **Split**: if your first two cards have the same value, play them as two separate hands with equal bets. You can split once per round.

    Double and Split only appear if you have enough chips for the extra bet.
4. **Dealer's turn**: the dealer draws until reaching 17 or more.
5. **Result**: the hand closest to 21 without going over wins.

If you can't afford the smallest chip (10), the game is over and you can start a new one.

### Card values

- **2–10**: face value
- **J, Q, K**: 10
- **Ace**: 1 or 11, whichever is better for the hand

### Payouts

| Result | You get back |
|---|---|
| Blackjack (21 with your first two cards) | 2.5x your bet, rounded down |
| Win | 2x your bet |
| Push (tie) | Your bet |
| Loss | Nothing |

After a split, 21 with two cards counts as a normal win, unless both hands get it: then each pays 2.5x.

---

## Settings

The settings screen has three tabs: **Gameplay**, **Sound** and **Credits**.

| Setting | Options | Default |
|---|---|---|
| Your name | The name used on the leaderboard | Player |
| Starting chips | 10–500 | 250 |
| Number of decks | 4, 6 or 8 | 6 |
| Dealer hits on soft 17 | On: the dealer draws another card on a 17 that counts an ace as 11 | Off |
| Dealer hole card (US rules) | See below | Off |
| Volume | 0–100%, for both music and sound effects | 100% |
| Music, Sound effects | On or off | On |

**European rules (default):** the dealer has only one card until you finish your hand.

**US rules:** the dealer also gets a second card, face down. If the open card is an ace or worth 10, the dealer checks for a blackjack before you play. If there is one, the hand ends right away: you lose your bet, or get it back if you have a blackjack too.

---

## Leaderboard

The leaderboard counts the hands each player has won, added up across games under the name from Settings. Wins are saved when you leave the table, start a new game or close the window.

---

## Project Structure

- `core`: the game itself (screens, cards, settings)
- `lwjgl3`: the desktop launcher
- `android`: the Android launcher (not tested with the current version)
- `assets`: images, fonts and sounds

---

## Credits

- **Music**: "Lobby Time" and "Airport Lounge" by Kevin MacLeod ([incompetech.com](https://incompetech.com)), licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)
- **Buttons and menus**: [Pixthulhu UI](https://ray3k.wordpress.com/pixthulhu-ui-skin-for-libgdx/) by Raymond "Raeleus" Buckley, licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/)
- **Cards, chips and their sounds**: [Playing Cards Pack](https://kenney.nl/assets/playing-cards-pack), [Boardgame Pack](https://kenney.nl/assets/boardgame-pack) and [Casino Audio](https://kenney.nl/assets/casino-audio) by Kenney, CC0
