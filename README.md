# Skirmish — Card Game Collection

**Version 2.3 · Android · Free · No Ads · No In-App Purchases**

Skirmish is an independent collection of eight card games by Lockrion. Play an original tactical card battle or enjoy seven classic games against computer opponents, including offline play.

## Features

- Eight games in one app, all unlocked.
- Normal and Compact layouts, with individual game modules that can be shown or hidden.
- A shared trophy counter for victories across all eight games, stored locally and preserved during compatible app updates.
- Sound and music controls, in-app rules and multilingual interface.
- No ads, purchases or real-money wagering.

## Games

| Game | Gameplay |
| --- | --- |
| **Skirmish** | Original tactical card battle for 2–5 players. Collect 5,000 Credits to win a match. |
| **Durak** | Classic attack-and-defense game for 2–4 players, with 36- or 52-card decks. |
| **Blackjack 21** | Beat the dealer without going over 21. Reach 5,000 Credits. |
| **Texas Hold'em** | Heads-up poker against a computer opponent. Win all 5,000 chips. |
| **Bridge 101** | Match ranks or suits, use special card effects and avoid elimination above 101 points. Exactly 101 resets the score to zero. |
| **Hearts** | Four-player trick-taking game. Avoid penalty cards or Shoot the Moon. The lowest score wins the match. |
| **Thousand (1000)** | Three-player trick-taking game with bidding, a 24-card deck, marriages and the 880-point barrel. Reach 1,000 points to win. |
| **Solitaire** | Classic Klondike with automatic completion when all remaining cards can be moved to the foundations. |

## Original Skirmish Rules

- 151 unique cards: 128 fighters from eight factions and 23 neutral creatures.
- Each player starts with seven cards. The active deck contains 21 cards per player.
- Beat an attack with a stronger card of the same faction, a stronger neutral card or a trump. Only a higher trump can beat a trump.
- Throw in cards matching a faction on the table, up to five attacks and five defenses per bout.
- A successful defense discards the table; a failed defense adds the table cards to the defender's hand. Players replenish their hands to seven cards when possible.
- A player holding 14 or more cards loses the round; rivals earn Credits equal to the Power of the cards in their own hands.
- The first player to empty their hand wins the round and earns the combined Power of their rivals' remaining cards.
- The match goal is 5,000 Credits.

## Testing

The automated regression suite covers all eight games, including 10,000 Skirmish rounds, 1,000 completed Thousand rounds, ten complete Thousand matches, special card effects in Bridge, Solitaire auto-finish, card conservation and trophy/settings storage logic.

Build and run the tests using JDK 17:

```bash
./gradlew :shared:testDebugUnitTest :androidApp:assembleDebug
```

Android debug build and unit tests passed on December 26, 2026.

## Download & Support

- Website: [lockrion.com/skirmish](https://lockrion.com/skirmish/)
- Support: [support@lockrion.com](mailto:support@lockrion.com)

© 2026 Lockrion.
