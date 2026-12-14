# piss-game

A small Java (Swing) arcade game. Aim with the mouse, hit GO to start the stream and STOP to cut it, and fill the target before your Patience runs out. Each level changes the target, obstacles and stats.

## Run

Needs JDK 17+.

```
javac -d out src/*.java
java -cp out Main
```

## Controls

- Move the mouse to aim the arrow.
- Click the GO/STOP button, or press Space/Enter, to start or stop the stream.
- Click anywhere on the overlay to continue after a win or loss.

## Rules

- Patience drains over time and faster when you miss. At 0 you lose a life. 3 lives.
- Fill the yellow bar by hitting the target.
