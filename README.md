# KC Alerts

<img src="docs/icon.png" alt="KC Alerts icon" width="96">

A RuneLite plugin that pings you when your kill count lands on a fun number.

## Which numbers

- **Meme numbers**, from an editable list with optional labels. The defaults are:

  | KC | Label |
  |---|---|
  | 67 | ¯\\\_(o\_o)\_/¯ |
  | 69 | Nice |
  | 420 | Blaze it |
  | 666 | Spooky |
  | 777 | Jackpot |
  | 1337 | Leet |
  | 6969 | Double nice |
  | 8008 | Calculator |
  | 42069 | Legendary |

  Add your own as `number:label`, comma-separated, e.g. `99:Max level, 404:Drop not found`.
- **Matching digits**: Trips (222), Quads (5555), Quints (77777)... The minimum length is configurable;
  set it to 2 to include Dubs (11, 22, 33).
- **Straights**: 123, 1234, 987, 6543
- **Palindromes** (off by default): 1221, 12321
- **Round milestones** (off by default): every N kills
- **Agility laps** (off by default): apply all of the above to rooftop lap counts too

## How you're told

- **Pop-up**: the game's own notification pop-up, the same one the collection log uses. If another pop-up is
  already showing (say, a collection log drop on the same kill), KC Alerts waits its turn.
- **Chat message**: a highlighted `[KC Alerts]` line in the chatbox.
- **Desktop notification**: right-click the toggle to customise sound, flash and so on.
- **Heads-up one kill early** (off by default): tells you when your *next* kill will be special, so you can get
  your screenshot ready.

## How it works

It reads the game's own KC chat messages ("Your Zulrah kill count is: 420.") using the same pattern as
RuneLite's built-in Chat Commands plugin, so it works for bosses, raids, Barrows, Gauntlet, Wintertodt,
Tempoross and so on with nothing to set up.

## Development

- `./gradlew test` runs the unit tests.
- `./gradlew run` launches RuneLite in developer mode with the plugin loaded (or run `KcAlertsPluginTest.main()`
  from IntelliJ). To log in with a Jagex account, follow
  https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts
- In developer mode only, type `::kctest 69` (or `::kctest 222 Vorkath`) in chat to preview the alerts for that
  kill count without killing anything.
