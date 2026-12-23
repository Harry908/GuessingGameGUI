# Number Guessing Game (Swing GUI)

A desktop version of the console number guessing game. The game rules are in
`src/GuessingGame.java` (unchanged from the homework). The window is in
`src/GuessingGameGUI.java`.

![A won game with confetti](demo/6-win.png)

More pictures are in the [Screenshots](#screenshots) section.

How it is built is explained in the [Technical Design Document](#technical-design-document) below.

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

## Make a portable version for Windows

This makes a folder with an `.exe` and its own copy of Java, so the player does not
need to install anything. It needs JDK 14 or newer for `jpackage`. Change the path
below if your JDK 17 is somewhere else. Run these commands in PowerShell, and delete
an old `dist` folder first.

```powershell
mkdir dist\classes, dist\jar
javac -encoding UTF-8 -d dist\classes src\*.java
jar cfe dist\jar\GuessingGame.jar GuessingGameGUI -C dist\classes .
& "C:\Program Files\Java\jdk-17.0.2\bin\jpackage.exe" --type app-image --name GuessingGame --app-version 1.0.0 --input dist\jar --main-jar GuessingGame.jar --main-class GuessingGameGUI --add-modules java.desktop --dest dist
Compress-Archive dist\GuessingGame dist\GuessingGame-1.0.0-windows.zip
```

Compile with JDK 8 if the `.jar` should also run on Java 8. To play, unzip the file
and open `GuessingGame.exe`. Keep the `app` and `runtime` folders next to it.

## How to play

1. On the setup screen, enter the maximum number (0 or more) and the number of
   guesses allowed (1 or more), then click Start Game or press Enter.
2. Type a guess and click Guess or press Enter. The hint, guess history, and
   guesses used and left are shown. Typing something that is not a whole number
   shows a message and does not use up a guess. A number outside the range is
   also not counted.
3. When the game ends, the result is shown (the answer is revealed on a loss).
   Click Play again to return to the setup screen, or Quit to close the program.

## Screenshots

All pictures are in the `demo` folder.

| Setup | Invalid setting |
|---|---|
| ![Setup screen](demo/1-setup.png) | ![Message for an invalid setting](demo/2-invalid-setting.png) |

| Getting warmer | Getting colder |
|---|---|
| ![Hint for a warmer guess](demo/3-warmer.png) | ![Hint for a colder guess](demo/4-colder.png) |

| Invalid guess | Loss |
|---|---|
| ![Message for an invalid guess](demo/5-invalid-guess.png) | ![Lost game with the answer shown](demo/7-loss.png) |

# Technical Design Document

## 1. Overview

The computer picks a secret number from 0 to a maximum chosen by the player. The
player has a limited number of guesses to find it. After each wrong guess the game
says if the guess was too high or too low, and if it was warmer or colder than the
guess before.

The rules come from a console homework project. This project adds a desktop window
without changing the rules class.

### Goals

- Keep the public behavior of `GuessingGame` unchanged.
- Never crash on bad input; show a clear message instead.
- Keep game rules, input handling and drawing in separate classes.
- Use only the Java 8 standard library.

### Out of scope

- Saving scores or settings after the program closes
- Several players or network play
- Languages other than English

## 2. Architecture

`GuessingGame` holds the rules and knows nothing about the window.
`GuessingGameGUI` reads input, calls the game, and tells the visual parts what to
show. The visual parts know nothing about the rules.

```mermaid
flowchart TD
    Player([Player]) --> GUI[GuessingGameGUI]
    GUI -->|"newGame, guess"| Game[GuessingGame]
    Game -->|"response text, getters"| GUI
    GUI --> Text["GradientLabel, AnnouncementLabel"]
    GUI --> Effects["HeatBar, ConfettiPane"]
    GUI --> History["GuessRecord, GuessRecordRenderer"]
    GUI --> Controls["RoundedTextField, ThinScrollBarUI"]
    GUI --> Glass["GlassPanel, GlassButton"]
    Glass --> Painter[GlassPainter]
    Painter -->|"blurred picture"| Wallpaper[WallpaperPanel]
```

| Class | Responsibility |
|---|---|
| `GuessingGame` | Secret number, guess checking, warmer or colder, game over |
| `GuessingGameGUI` | Builds both screens, checks input, handles events, contains `main` |
| `WallpaperPanel` | Draws the background and keeps a blurred copy of it |
| `GlassPainter` | Draws one piece of glass: blur, bent edge, tint, bright rim, shadow |
| `GlassPanel` | The large glass sheet behind each screen |
| `GlassButton` | Pill-shaped button with hover, pressed, focus and disabled looks |
| `RoundedTextField` | Text field with round ends and a focus outline |
| `ThinScrollBarUI` | Thin scroll bar for the guess history |
| `GradientLabel` | Title with slowly moving colors |
| `AnnouncementLabel` | The last guess in very large text, with the hint below it; it pops in or shakes |
| `GuessRecord` | The data of one history row |
| `GuessRecordRenderer` | Draws one history row in three columns |
| `HeatBar` | Cold to hot bar for the last guess |
| `ConfettiPane` | Confetti layer above the window after a win |

## 3. Screens

The two screens are cards in a `CardLayout`, placed on the `WallpaperPanel`.

```mermaid
stateDiagram-v2
    [*] --> Setup
    Setup --> Setup: invalid settings
    Setup --> Playing: Start Game
    Playing --> Playing: wrong or invalid guess
    Playing --> Won: correct guess
    Playing --> Lost: no guesses left
    Won --> Setup: Play again
    Lost --> Setup: Play again
```

Playing, Won and Lost are all shown on the game screen. Quit is available on both
screens and closes the program. Play again appears only after the game ends.

### Visual rules

- The last guess is the largest thing on the game screen. After a loss it is
  replaced by the answer.
- Blue always means cold and orange or red always means hot: in the title, the large
  number, the heat bar and the history.
- The history has fixed columns, so guesses are easy to compare. The newest is on top.
- Only the main action on a screen is a blue button.

## 4. Handling a guess

```mermaid
sequenceDiagram
    actor Player
    participant GUI as GuessingGameGUI
    participant Game as GuessingGame
    Player->>GUI: Enter key or Guess button
    GUI->>GUI: read the text as a whole number
    alt not a whole number
        GUI-->>Player: "Oops!" message, no guess used
    else whole number
        GUI->>Game: guess(number)
        Game-->>GUI: response text
        alt out of range, guess not counted
            GUI-->>Player: "Oops!" message, no guess used
        else counted
            GUI->>GUI: update history and counters
            GUI-->>Player: hint, win or loss
        end
    end
```

`guess` returns only text, so the GUI finds out what happened like this:

| Result | How the GUI knows |
|---|---|
| Out of range | `getNumGuessesTaken()` did not go up |
| Game ended | `isGameOver()` is true |
| Won | The game ended and the response starts with "Congratulation" |
| Warmer or colder | The response contains "Getting Warmer" or "Getting Colder" |

This means that changing the response text in `GuessingGame` also requires a change
in `GuessingGameGUI`.

## 5. Input rules

| Input | Allowed values | Reason |
|---|---|---|
| Maximum number | 0 to 1,000,000,000 | `Random.nextInt(max + 1)` fails for a negative maximum, and `max + 1` must fit in an `int` |
| Guesses allowed | 1 or more | `GuessingGame` would still accept one guess when given 0 |
| Guess | 0 to the maximum | Checked by `GuessingGame`; other numbers are not counted |

## 6. Heat bar

The differential is the distance between the guess and the answer.

```
heat = 1 - differential / max
```

The bar is empty at 0 and full at 1. Two details matter:

- `GuessingGame` does not update the differential on a correct guess, so the GUI
  uses 0 for a win.
- The exact differential is shown only after a loss. During the game it would give
  the answer away: "Too low" with a differential of 7 means the answer is the guess
  plus 7.

## 7. Drawing the glass

1. `WallpaperPanel` draws the background into a picture. It makes a blurred copy by
   shrinking the picture and enlarging it again.
2. `GlassPainter` finds where its component is on the wallpaper.
3. For each pixel it calculates the distance to the nearest edge. Near the edge it
   takes the color from further inside, which looks like a lens.
4. It mixes in the tint color and adds a bright line around the rim.

This work is done for every pixel, so the finished picture is kept. It is created
again only when the size, position, tint or wallpaper changes.

## 8. Animation

Animations use `javax.swing.Timer`, which runs on the Swing event thread, so no
extra threads or locks are needed.

| Animation | Runs |
|---|---|
| Title colors | All the time |
| Large number and hint pop or shake | 450 milliseconds after each message |
| Heat bar | Until it reaches the new value |
| Confetti | Until all pieces have fallen, or Play again is clicked |

`ConfettiPane` is the glass pane of the window, so it is above everything else. It
lets mouse clicks through to the buttons.

## 9. Design decisions

| Decision | Reason | Downside |
|---|---|---|
| Java Swing | Included in JDK 8, nothing to install | The glass look must be drawn by hand |
| New `GuessingGame` object for each game | The maximum can change, and its setter is private | None for a small object |
| Read results from the response text | `GuessingGame` stays unchanged | The GUI depends on the exact words |
| Keep finished glass pictures | Repainting stays fast during animations | Uses some memory for each glass component |

## 10. Testing

There are no automated tests in this project yet. Check these cases by hand after a
change:

| Case | Expected result |
|---|---|
| Letters in any field | "Oops!" message, no crash |
| Maximum of -3, or 0 guesses allowed | "Oops!" message, stays on setup |
| Guess of 99 with a maximum of 10 | "Oops!" message, no guess used |
| Maximum of 0, guess 0 | Win with confetti and a full heat bar |
| Use all guesses without finding the answer | Loss, the answer is shown, input is locked |
| Play again | Back to setup, and the next game starts empty |
| More guesses than fit in the history | The newest guess is on top, older ones can be scrolled |
| Maximum of 1,000,000,000 in the smallest window | All digits fit |

## 11. Known limits and possible next steps

- The first guess is compared with the maximum, because there is no earlier guess.
  It therefore usually says "Getting Warmer". This comes from `GuessingGame`.
- The fonts are Segoe UI and Segoe UI Black. Other systems use Java's default font.
- Possible next steps: automated tests for `GuessingGame`, saved best scores, and a
  setting to turn animations off.
