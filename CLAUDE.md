# CLAUDE.md

Java Swing arcade game. No build tool, no dependencies, no package declarations.

## Layout

- `src/Main.java`: creates the window and starts the game loop.
- `src/GamePanel.java`: game states (title, level select, play, pause, won, lost, game over), input, simulation, HUD and menus. Buttons are registered in immediate mode during `paintComponent` via `reg()`/`button()`.
- `src/Level.java`: level data and generation. `Level.make(n)` retries with a new salt until `minWindow()` finds enough working aim angles for both characters across the target's full motion range.
- `src/Painter.java`: all drawing (scenes, targets, the two characters, aim arrow). Static methods only.
- `dist/PissGame.jar`: committed build. `dist/exe/` is git-ignored (121 MB jpackage output).

## Build and run

```
javac -d out src/*.java
java -cp out Main
```

Jar: `jar cfm dist/PissGame.jar manifest.txt -C out .` with `Main-Class: Main` in the manifest. `jar` and `jpackage` are not on PATH here; use `C:/Program Files/Java/jdk-25.0.2/bin/`. Exe: `jpackage --type app-image --name PissGame --input dist --main-jar PissGame.jar --main-class Main --dest dist/exe` (delete `dist/exe` first).

## Conventions

- Playing field is 900x600 (`Level.W`, `Level.H`). Physics is in pixels and seconds; `Level.GRAVITY` is 900.
- Level difficulty is a function of the level index in `Level.build`. Keep all 12 levels winnable: after changing any level number, run `Level.make` for every index and confirm it returns quickly.
- The character's stream origin comes from `Level.originX/originY(female)`. Change those together with the drawing in `Painter.person`.
- Progress and character choice are saved with `java.util.prefs` (keys `unlocked`, `female`).
- Controls: mouse aims, hold left click or Space to pee, Esc pauses.

## Testing

No test suite. To check visuals without a window, paint `GamePanel` into a `BufferedImage` in a throwaway class and write a PNG. Keep such scratch code in `out_test/` (git-ignored), not in `src/`.

## Git

`main` is the default branch. Rebuild `dist/PissGame.jar` when source changes so the committed jar matches.
