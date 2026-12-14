# piss-game

A Java (Swing) arcade game. Aim with the mouse, hold left click to go, and fill the target before your Patience or Bladder runs out.

## Run

Needs JDK 17+.

```
javac -d out src/*.java
java -cp out Main
```

Or run `dist/PissGame.jar` with `java -jar dist/PissGame.jar`.

## Controls

- Mouse: aim the arrow.
- Hold left click (or Space): go.
- Esc: pause menu (Resume, Restart, Level Select, Main Menu).

## Game

- Title screen with a male or female character.
- 12 levels across 4 settings (bathroom, night forest, desert, city alley). Later levels add smaller and moving targets, walls, wind and a shakier stream.
- Patience drains over time and faster when you miss. Bladder is limited. Run out of either and you lose a life (3 per level).
- Beat a level to unlock the next. Progress is saved.
