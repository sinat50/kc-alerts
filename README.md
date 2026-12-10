# KC Alerts

A RuneLite plugin that pings you when your kill count lands on a fun number.

- **Meme numbers** (editable list with labels): 67 "¯\_(o_o)_/¯", 69 "Nice", 420 "Blaze it", 666, 777, 1337, 6969, 8008, 42069
- **Repdigits**: 111, 222, 5555... (minimum length configurable; set it to 2 to include 11, 22, 33)
- **Straights**: 123, 1234, 987, 6543
- **Palindromes** (off by default): 1221, 12321
- **Round milestones** (off by default): every N kills
- **Agility laps** (off by default): apply all of the above to rooftop lap counts too

Alerts go to the chatbox and/or a RuneLite desktop notification (right-click the toggle to customise sound/flash).
There's also an optional (off by default) heads-up one kill *before* a special number so you can get your screenshot ready.

## How it works

It reads the game's own KC chat messages ("Your Zulrah kill count is: 420.") using the same pattern as
RuneLite's built-in Chat Commands plugin, so it works for bosses, raids, Barrows, Gauntlet, Wintertodt,
Tempoross and so on with nothing to set up.

## Development

- `./gradlew test` runs the unit tests.
- `./gradlew run` launches RuneLite in developer mode with the plugin loaded (or run `KcAlertsPluginTest.main()`
  from IntelliJ). To log in with a Jagex account, follow
  https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts

## Publishing to the Plugin Hub

Push this to a public GitHub repo, then open a PR on
[runelite/plugin-hub](https://github.com/runelite/plugin-hub) adding a file under `plugins/` with your repo URL
and commit hash.
