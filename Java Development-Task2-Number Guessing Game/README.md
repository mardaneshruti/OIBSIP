# Number Guessing Game

A console-based number guessing game written in Java. The computer picks a random number, and you try to guess it within a limited number of attempts. The game has three difficulty levels and keeps a scoreboard across rounds.

## Features

- **Three difficulty levels**: each has its own number range and attempt limit
- **Hints after each guess**: the game tells you if your guess is "Too High!" or "Too Low!"
- **Attempt counter**: shows the current attempt and how many are left
- **Input validation**: rejects non-numeric input and numbers outside the allowed range
- **Scoreboard**: keeps a history of every round and your total wins
- **Multiple rounds**: play as many rounds as you like in one session

## Difficulty Levels

| Level  | Number Range | Attempts |
|--------|--------------|----------|
| Easy   | 1 – 50       | 10       |
| Medium | 1 – 100      | 7        |
| Hard   | 1 – 200      | 5        |

## Requirements

- Java Development Kit (JDK) 8 or later

## How to Run

1. Save the code as `NumberGuessingGame.java`.
2. Open a terminal in the folder that contains the file.
3. Compile it:
   ```bash
   javac NumberGuessingGame.java
   ```
4. Run it:
   ```bash
   java NumberGuessingGame
   ```

## How to Play

1. Choose a difficulty by entering `1`, `2` or `3`.
2. Enter your guess when prompted.
3. Use the "Too High!" / "Too Low!" hints to narrow down the number.
4. The round ends when you guess correctly or run out of attempts.
5. Check the scoreboard, then type `yes`/`y` to play again or `no`/`n` to quit.

## Sample Output

```
=== NUMBER GUESSING GAME ===

--- Round 1 ---
Choose difficulty:
  1. Easy   (1-50,  10 attempts)
  2. Medium (1-100,  7 attempts)
  3. Hard   (1-200,  5 attempts)
Enter 1, 2 or 3: 2

I am thinking of a number between 1 and 100.
You have 7 attempts.

Attempt 1 of 7 (7 left)
Enter your guess (1-100): 50
Too High!

Attempt 2 of 7 (6 left)
Enter your guess (1-100): 25
Too Low!

Attempt 3 of 7 (5 left)
Enter your guess (1-100): 37
Correct!

>> Round 1 - guessed in 3 attempts

===== SCOREBOARD =====
Round 1 - guessed in 3 attempts
Won 1 of 1 rounds
======================

Play again? (yes/no): no

Thanks for playing. Bye!
```

## Code Structure

| Method | Description |
|--------|-------------|
| `main(String[] args)` | Runs the game loop: difficulty selection, guessing, round results, scoreboard and replay prompt. |
| `readInt(String prompt, int min, int max)` | Keeps asking until the user enters a whole number between `min` and `max`. |
| `askYesNo(String prompt)` | Keeps asking until the user types `yes`/`y` or `no`/`n`. |

### Key Classes Used

- `java.util.Scanner`: reads user input from the console
- `java.util.Random`: generates the secret number
- `java.util.ArrayList` / `java.util.List`: stores the round history for the scoreboard

## Tip

A good strategy is to always guess the middle of the remaining range (binary search). With it, you can find any number from 1 to 100 in at most 7 guesses.
