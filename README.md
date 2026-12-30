# Nicer Hitsplats

A RuneLite plugin that replaces the damage numbers with clean, animated ones.

![The four presets and the side panel, drawn on a mock scene](docs/presets.png)

- **Floating** numbers that pop in, rise and fade, or **Pill** badges that stay put
- Colours for damage to monsters, damage to players, max hits, misses and heals
- Bigger max hits, and numbers that grow with the damage
- Outlines and icons for the attack style a player used: red sword for melee, green bow for ranged, blue hat for magic
- Icons for misses, heals, poison, burn and other special hits
- Icons for special attacks, cannons and thralls
- A side panel with four presets and a live preview that follows your settings
- Settings for size, icons, outlines, how numbers appear and move, how long they stay, and every colour
- Ways to tidy up busy fights: hide misses, hide or shrink small hits, and hide, shrink or fade other players' hits

## Running it from source

You need a Java JDK, version 11 to 23. In this folder, run `gradlew.bat run` on Windows or `./gradlew run` on Mac and
Linux. That starts RuneLite with the plugin loaded. If you use a Jagex account, first follow
[Using Jagex Accounts](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts).

## Using it with RuneMod

RuneMod has its own copy of RuneLite. On Windows, with RuneMod installed, run `gradlew.bat runWithRuneMod` to start that
copy with this plugin added. Turn on **RuneMod** in the plugin list, which turns 117 HD off, as only one can draw the game.

After a RuneLite update, start RuneMod from its own launcher once first, so that it downloads its new copy.

## Using it with Hitsplat Customizer

Hitsplat Customizer hides everything the game draws above characters, so Nicer Hitsplats leaves them alone by default.
To use both, turn on **Show when overheads are hidden** here. In Hitsplat Customizer, turn on **Hide NPC hits**,
**Hide other players' hits** and **Hide hits on my player**, so that numbers aren't drawn twice.

## If the numbers look blurry

Stretched Mode enlarges the whole interface. If you use it with 117 HD or the GPU plugin, set that plugin's
**UI scaling mode** to Hybrid or Nearest.

## How it works

RuneLite has no way to turn hitsplats off without also losing health bars and overhead prayers. The plugin copies the
pixels where a hitsplat is about to be drawn, puts them back once the game has drawn it, then draws its own number.

The API doesn't say where each hitsplat is, so `ActorSplats` follows the game's own four-position layout. If edges of
the originals show, raise **Cleanup margin** in the settings. If bits of health bars go missing, lower it.

The API doesn't say what caused a hit either. `AttackTracker` notes each player's attacks, using your experience drops,
spell animations and the accuracy bonuses of the weapon held, and `AttackLog` matches hits to them by when they should
land. Cannonballs are projectiles of their own, thralls are NPCs that attack, and special attacks use up special attack
energy. That makes the match a good guess rather than a certainty: a small hit of yours that lands together with a
thrall's can swap icons with it. Only your own special attacks can be seen. Monsters' attacks give no such clues, so their
hits have no outline.
