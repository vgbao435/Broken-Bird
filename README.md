# Broken-Bird

## Setup

To check whether you have installed java or your java version is 25 or not, please check by this below function.

```bash
java -version
```

If your java version is lower than 25, please follow the following instruction
- **Language:** Java JDK 25. To install Java JDK 25, please follow this link: 
    + For MacOS: https://www.oracle.com/java/technologies/downloads/#jdk25-mac
    * For Windows: https://www.oracle.com/java/technologies/downloads/#jdk25-windows
    * For Linux: https://www.oracle.com/java/technologies/downloads/#jdk25-linux 

## Usage

```bash
java Main.java
```

To run the test:

```bash
javac -cp junit-platform-console-standalone-1.14.3.jar *.java
java -jar junit-platform-console-standalone-1.14.3.jar execute -cp . --scan-class-path
```

## Game description and rule

The game description is included in the game along the way. But we can have a quick go-over here.

The game following a Player (a bird) who is locked insize a maze. To get out of the maze, you have to defeat the wanderer and the guard, escaping the maze. The detailed description and rules of each level is described as below:

## Basic rule

- You are the one who will control the player. Press the four arrows UP, DOWN, LEFT, RIGHT for the direction you want the player to go.
- Press S to skip a level (notice: only level 1 and level 2 is skippable. You can only skip level three by stopping the game).

## Level 1

```
In this level, you have to deal with the wanderer. The wanderer is a blind character that moves in an unpredictable pattern. However, the wanderer possesses one of the modest weapons: an auto-gun that will shoot you directly if you’re in the span of vision of the gun (that is the same row or the same column unless being blocked by the wall). The auto-gun needs 5 seconds to revive before it can continue shooting. Moreover, there is an old lady (not shown) guarding the door. She will only open the door if you bribe her with 5 golden coins.

Be aware, being hit by the bullet costs you 10% health, and being hit by the wanderer costs you 100% health.

Target: collect 5 coins, reach the door and don’t let your health reach zero.

```

## Level 2
```
In this level, you have to deal with the guard. The guard is not blind like the wanderer, and unlike the wanderer who’s going around, the guard will deliberately hunt you. The problem is the guard is lazy, so only when you get into his vision does his hunting mode is on. Also, he’s very proud of his balaclava so while he’s moving with his balaclava on, he does not know where you’ve moved. So he just walks to where he last saw you and repeat the cycle.

Now, to get through this level, you need to collect a key. This key has a sensor on it, that once you pick it up, the guard will know immediately and race you. He’ll have the same pace as you: you move one step, he moves one step, and if you reach the door first or equal to him, congratulations, you’ve escaped! During the race, touching the guard will not kill you.

Be aware, being hit by the guard costs you 100% health.

Target: collect the key, race the guard and don’t let your health reach zero.

Hints: you have to lure the guard away.
```

## Level 3
```
Realizing that working solos cannot prevent you from escaping, the guard and the wanderer decide to work together. Moreover, they realize placing the key anywhere is not a good strategy so the wanderer keeps the key this time.

Now, to get through this level, you need to collect six poisons. After you gather all six poisons, you can use it to poison the wanderer by hitting the wanderer head-on using the poisons. The guard is immortal. Like the previous level, the key also has a sensor, so you’ll be in a race with the guard again.

Be aware, being hit by the guard costs you 100% health, being hit by the bullet costs you 10% health, and being hit by the wanderer costs you 100% health.

If you want your name on the table of time record, complete it in the shortest time possible and ta-da, you’re on the golden table with your name! Remember: the time only records in level three only. The two prior levels are to help you get accustomed to our enemies.

Target: collect six poisons, poison the wanderer, race the guard and don’t let your health reach zero.
```

## Art credit:
- Coins: https://opengameart.org/content/spinning-pixel-coin-0
- Guard: https://www.reddit.com/r/PixelArt/comments/63d5dh/oc_medieval_guard/
- Wanderer: https://www.reddit.com/r/PixelArt/comments/v650mm/30_wanderer/
The other images are drawn by myself.

## Author

Gia Bao Vu, https://github.com/vgbao435/Broken-Bird