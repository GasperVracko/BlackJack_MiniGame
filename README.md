# BlackJack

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

## Gameplay

1. **Start of the game**: The player receives two cards, both face up. The dealer receives only one card, which is face up.
2. **Player decisions**:
    - **"Hit"**: The player takes another card.
    - **"Stand"**: The player keeps their current total.
    - **"Split"**: If the player has two equal cards, they can split them into two separate hands.
    - **"Double Down"**: The player doubles their bet and takes only one more card.
3. **Dealer rules**: The dealer must draw cards until reaching or exceeding a total of 17.
4. **End of the game**:
    - The player wins if their total is higher than the dealer's (while staying ≤ 21) or if the dealer goes over 21.
    - The player loses if they go over 21 or if the dealer has a higher total.
    - The result is a push (tie) if both have the same total.
---

## Game Mechanics

- **Cards**: The game uses a standard 52-card deck. Card values are as follows:
    - Number cards (2–10): their face value.
    - Face cards (J, Q, K): worth 10.
    - Ace (A): worth 1 or 11, whichever is better for the player or dealer.
- **Bets**: The player bets virtual chips, which are added or removed depending on the outcome of the game.
- **Scoring**: The program automatically calculates totals and checks the state of the game.
---

## Game Elements

- **User interface**: A simple and intuitive display of cards, totals and available moves (Hit, Stand, Split, Double Down).
- **Dealer**: Simulated by a computer algorithm that follows strict card-drawing rules.
- **Player**: Can adapt their strategy using different moves.
