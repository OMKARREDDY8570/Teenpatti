# Royal Cards game rules

## Fair offline play
All matches are local entertainment games against clearly labelled AI opponents. No cash, withdrawals, cash prizes, or cash-convertible rewards are part of the game. Cards are shuffled locally with Java SecureRandom and Fisher–Yates.

## Indian 13-card Rummy
- Each player receives 13 cards.
- One card is placed face-up to begin the discard pile; the remaining cards form the closed deck.
- The face-up card's rank is the wild rank for the round; printed jokers are wild as well.
- A turn consists of drawing one card from the closed deck or discard pile, then discarding one card.
- A valid declaration must use all 13 cards, contain at least two sequences, and include at least one pure sequence. Remaining cards must form valid sequences or sets.
- A pure sequence has at least three consecutive natural cards of one suit and contains no joker.
- An impure sequence may use wild jokers to fill missing ranks.
- A set contains three or four cards of the same rank with different suits; wild jokers may fill missing suits.
- Ace can be low (A-2-3) or high (Q-K-A), not wrap around.
- Printed and rank jokers have zero deadwood points. Ace and face cards count as 10; number cards count at face value.
- Invalid declarations do not win and are rejected by the rules validator.

## Teen Patti
The current Classic Teen Patti engine is being replaced with a turn-based rules implementation. Until the full betting, sideshow, table and variation tests are complete, this document does not claim production-ready Teen Patti support.
