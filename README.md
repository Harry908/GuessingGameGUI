# Number Guessing Game (Swing GUI)

A desktop version of the console number guessing game. The game rules are in
`src/GuessingGame.java` (unchanged from the homework). The window is in
`src/GuessingGameGUI.java`.

The liquid glass look is drawn with plain Swing:

- `WallpaperPanel` draws the colorful background and a blurred copy of it.
- `GlassPainter` draws one piece of glass: blur, bent edge, tint, and bright rim.
- `GlassPanel` and `GlassButton` use `GlassPainter` as their background.
- `RoundedTextField` and `ThinScrollBarUI` match the same style.
- `GradientLabel` draws the titles with slowly moving colors.
- `AnnouncementLabel` shows the hints and results, which pop in or shake.
- `HeatBar` shows how close the last guess was, from cold to hot.
- `ConfettiPane` drops confetti over the window after a win.

Requirements: JDK 8 or newer. No other libraries.

## Compile

The output folder must exist first (JDK 8 does not create it).

```
mkdir out
javac -d out src/*.java
```

## Run

```
java -cp out GuessingGameGUI
```

## How to play

1. On the setup screen, enter the maximum number (0 or more) and the number of
   guesses allowed (1 or more), then click Start Game or press Enter.
2. Type a guess and click Guess or press Enter. The hint, guess history, and
   guesses used and left are shown. Typing something that is not a whole number
   shows a message and does not use up a guess. A number outside the range is
   also not counted.
3. When the game ends, the result is shown (the answer is revealed on a loss).
   Click Play again to return to the setup screen, or Quit to close the program.
