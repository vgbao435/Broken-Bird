Name: Gia Bao Vu

Twist: Record the time (in seconds) of the play and shows the top ten score with names of the play. This twist will sort the time play behind the scene and change the attitude of the player toward the game, creating a competitive atmosphere and encourages player to strive to get in the top ten. Rules to for the top time: times sorted fastest first, ties broken by name, only the top 10 kept, skipped runs not recorded (which means if the game is skipped and not complete, the game will not record the time).

## Decomposition

| # | Step | Oracle | Complete | 
|---|------|--------|----------|
| 1 | Grid + player renders | eyes | yes |
| 2 | Arrow-key movement | eyes | yes |
| 3 | Collision (walls block) | test / run | yes |
| 4 | First Level: monster (move and shoot when detected player, delayed between next shoot) + lose condition | run + test | yes |
| 5 | Win condition level 1: Collect 5 planted coins | test + run | yes |
| 6 | Skip feature | test + run | yes |
| 7 | Restart feature | test + run | yes |
| 8 | Second level: monster (chase if detected player) + lose condition | run + test | yes |
| 9 | Win condition level 2: Take the key in the map, and race the monster to the gate. It uses BFS to reach the gate from where it was standing. The guard doesn't move if it does not detect the player. | run + test | yes |
| 10 | Title screen + status line | eyes | yes |
| 11 | Third level: Both monster and kill condition for the first monster: after collecting 6 poisons, touch the first monster to kill. The second monster is unkillable. The lose condition is the same. | test + run | yes |
| 12 | Win condition level 3: Kill the first monster and reach the gate before the second monster. Hint: you have to lure the guard away, since it starts right next to the door | test + run | yes |
| 13 | Animation | eyes + run | yes |
| 14 | Twist, part 1: Record the time (in seconds) to complete a game in Level 3 and keep it in the file. Sort the time after each run. A skip in level 1 and 2 does not affect the recorded time in level 3. The recorded time is strictly for level 3. | test + run | yes |
| 15 | Twist, part 2: Shows the table as soon as level 3 starts. Ask for the player's name after the player wins. Update 10 runs with names over the run in Level 3 if needed. If time is equal, sorted by name. | test + run | yes |

## Tour for the grader

| Requirement | Where to see it |
|---|---|
| Two kinds of opponents | First hunter moves randomly and shoots you if it detects you. Second hunter chases after you if it detects you. First level features the first hunter, second level features the second hunter, and third level features both.<br><br>In level two and three, under certain specified condition (taking the key in level 2, killing the first hunter in level 3), you will have to race with the hunter to the gate. So it's important to decide when to activate the racing condition. |
| Three kinds of things in the world | Walls block you. Coins collecting in level 1. Keys open the exit gate in level 2. Poison kills the hunter in level 3. |
| Three stages | Levels 1 to 3, with the difficulty increases accordingly: first level features the first hunter, second level features the second hunter, and third level features both. Press S to skip to the next level. |
| Animation | The hunters and the player change their direction to their moving direction (left-right only), The poison and the key are jumping, and the coin are moving around. |
| Twist | In the right hand side of the game, a table shows the 10 best runs recorded as soon as level 3 starts. A timer shows your current run time in level 3. A text will pop up when you finish the game without skipping level 3 (skipping level 1 and level 2 does not affect your run time in level 3) and asks for your name. If your time made it to the top 10, the table will update. The recorded time only reflects your performance in level 3. |

### Entry 1 — <step 1>
Prompt(s):   Create a new file Grid.java that doesn't contain Swing then GamePanel will draw that grid. In specific, this is the map of the grid

"##########",
"#P.......#",
"#.###.#..#",
"#...#.#..#",
"#...#.#..#",
"#.......##",
"#.####...#",
"#....#.###",
"#..#.#..W#",
"#..#.###GD",
"#..#.....#",
"#..#.#.#.#",
"##...#...#",
"##########",

consisting of 14 rows and 10 columns. # denotes the wall, . denotes a block (the floor), P denotes the space where the player start, W denotes where the wanderer start, G denotes where the guard start, and D denotes where door is. P, W, G and D does not do anything yet for this prompt specifically. Under P, W, G are floors; P, W, G are sprite that for now does not have animation; sprites come later so don't attemp to make a sprite for now or include any animation. Each cell should be 40 pixels; placeholder colored squares for now, a different color for each kind of cell. Change the window so that the window can contain all of the map.

All the files should be maid in the top folder, only change the file that is necessary, don't delete any file.

I will run Main.java to check the maze

Result:      REJECT
Verified by: Reading the code and find the differences.
Went wrong:  Zoo change my original design of the grid. Also, Zoo did not follow the AGENTS.md contract regarding the note; my prompt did not specify enough what I meant it to do.

### Entry 2 — <step 4>
Prompt(s):   Refer to AGENTS.md for the brief description about the project and how to write the code

For the first level and the second level, we will use the same grid, and the same grid logic. However, for each of the levels of the first two, we only need two: the player and the wanderer/the monster. The third level will feature both of them.
For now, we will focus on level one and use the current grid we’ve been using.
Create a Wanderer.java file that features the wandered (no swing or awt used, all those should be implemented in GamePanel.java). The wanderer have some fundamental rule as followed:
    - It goes in a random direction. That does not mean it just changes its direction every 1 millisecond, but more like this: it goes in a certain direction until it meets the wall. If it hits the wall, I choose one of the existing directions to continue, including the direction it was initially going in.
    - More rules will be introduced in later prompts.
I will test this feature by running it.

Result:      REJECT 
Verified by: Reading the code
Went wrong:  The Wanderer only move when the player press the key, which was not how I suppose it to be. The Wanderer should function independently, not dependent on the player's interaction. Therefore, I make a better prompt and rerun my requirement to Zoo.

### Entry 3 — <step 8>
Prompt(s):   Refer to AGENTS.md and DECISIONS.md for more information about this project

Level 1 is fundamentally complete. Before we move on to the next task, which is level 2, I only need one small fix: change where the guard stands to a normal cell (for level 1 we don’t need the guard, the guard is only needed in level 2). Also, the coin can never start where the door is.

For level 2, we don’t need to deal with the wandered, but we need to deal with the guard.
In the Guard.java file, modify the code regarding the following rule of the guard.java:
It stands still, if nothing triggers it.
The condition when it’s trigger is either:
The player touches the key.
The player appears in the span-of-vision of the guard. The span-of-vision logic works the same as the Wanderer.
In the next step, we’ll focus on the span-of-vision rule first, and the “touch the key” later. For now, the trigger condition is not needed.
For this level, a new map is introduced:

"##########",
"#P.......#",
"#.###.#..#",
"#...#.#..#",
"#...#.#..#",
"#.......##",
"#.####...#",
"#....#...#",
"#..#.#...#",
"#..#.###GD",
"#..#.....#",
"#..#.#.#.#",
"##...#...#",
"##########".

Result:      REJECT, and then ACCEPT
Verified by: Running
Went wrong:  Initially, when I run the program using java Main.java, there's an error with the bullet-revival bar that causes NullPointerException that causes the program to crash. After the comment, nothing goes wrong, but this prompt takes Zoo Code 45 minutes to think, so from now on, I'll truncate the prompt and break down tasks to make it less lengthy so that the thinking time isn't too long. 

### Entry 4 — <step 11>
Prompt(s):   Refer to AGENTS.md and DECISIONS.md for more information about this project

Modify Poison.java (no awt owr Swing) that holds the logic of coins: 
6 poisons should be placed at random places that satisfy the following rule: the coin is not placed where the Player originally started, the coin is not placed where the wall is.
The coin is a 10 x 10 pixel.
The poison doesn't appear at the same time. A poison can only appear if another poison is picked up. For example, while poison 1 is still appear, then poison will not shows up.
After a person touch the poison, the poison is counted as have been picked up and disappear from the map. After all 6 poisons have been picked up, no other poison will appear.

I will test by running java Main.java.

Result:      REJECT
Verified by: Re-reading the prompt
Went wrong:  I copied the prompt from the coin task and forgot to change some of the details. That leads to Zoo code adopting the wrong behaviour for this prompt.

### Entry 5 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

I just added Keys.png, Poison.png, Wall.png, Wall3.png, Tiles12.png and Tiles3.png

Using PixelSprite.java and implement in GamePanel.java:
- Replace current design of key by Keys.png
- Replace current design of poison by Poison.png
- Replace current design of wall in level 1 and 2 by Wall.png
- Replace current design of wall in level 3 by Wall3.png
- Replace current design of floor in level 1 and 2 by Tiles12.png
- Replace current design of floor in level 3 by Tiles3.png

Before you implement the design, please check if the design compile to those role:
- Design of walls and tire have to be strictly correct with the initial size.
- Design of poison and key do not have to adhere the initial design. However, they must have their size smaller than the floor size in pixels.

I will test the design by running java Main.java.

Result:      ACCEPT
Verified by: Running
Went wrong:  The Wall.png and the Tiles12.png did not qualify the requirement.

### Entry 6 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

I've added a compilations of coins dimension in 01coin.png. There are 8 coins, and the different coins image are meant to animate the coin swirling around. Please devided the 8 coins into 8 equals part, each 120x120 and then each of the frames of the coin should be framed to 20 x 20 pixel and replace the current coin art. You should set about 0.5s/frame when you replace the current coin; and the coin loop forever unless being touched. Furthermore, scale the poison.png to 20 x 20 size

I will run Main.java to check the maze

Result:      ACCEPT, then change by hand.
Verified by: Running and Reading
Went wrong:  Runtime Error. At first, I rechecked the code and compile and it was working fine, until after I gets to level 3 and a runtime error shows up. Based on the message, I find out it's a IndexOutOfBoundError, but to be honest, I have no idea why the index goes out of bound when I checked the code, so I have to turn to AI for help. The error was that it uses miliseconds, and the miliseconds is not counted once the game started, but from 1 January 1970. Apperently, the number of miliseconds from then to now is to high, and Zoo immediately change that miliseconds from long to int. This causes int to become a negative, therefore the following arthmetic operation return a negative number. That result is used to as an index for an array, and evidently, it was flagged wrong an caused a runtime error. Zoo should have convert the answer from long to int it after doing the arthmetic operation, not the number before the arthmetic operation. Since this is an easy fix, I do it myself after spotting the error. 

### Entry 7 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

Description for level:

//Level 1: In this level, you have to deal with the wanderer. The wanderer is a blind character that moves in an unpredictable pattern. However, the wanderer possesses one of the modest weapons: an auto-gun that will shoot you directly if you’re in the span of vision of the gun (that is the same row or the same column unless being blocked by the wall). The auto-gun needs 5 seconds to revive before it can continue shooting. Moreover, there is an old lady (not shown) guarding the door. She will only open the door if you bribe her with 5 golden coins.

Be aware, being hit by the bullet costs you 10% health, and being hit by the wanderer costs you 100% health.

Target: collect 5 coins and don’t let your health reach zero.

Press Enter to continue.//

//Level 2: In this level, you have to deal with the guard. The guard is not blind like the wanderer, and unlike the wanderer who’s going around, the guard will deliberately hunt you. The problem is the guard is lazy, so only when you get into his vision does his hunting mode is on. Also, he’s very proud of his balaclava so while he’s moving with his balaclava on, he does not know where you’ve moved. So he just stands where you were and continues the cycle.

Now, to get through this level, you need to collect a key. This key has a sensor on it, that once you pick it up, the guard will know immediately and race you. He’ll have the same pace as you: you move one step, he moves one step, and if you reach the door first or equal to him, congratulations, you’ve escaped! During the race, touching the guard will not kill you.

Be aware, being hit by the guard costs you 100% health.

Target: collect the key, race the guard and don’t let your health reach zero.

Hints: you have to lure the guard away.

Press Enter to continue.//

//Level 3: Realizing that working solos cannot prevent you from escaping, the guard and the wanderer decide to work together. Moreover, they realize placing the key anywhere is not a good strategy so the wanderer keeps the key this time.

Now, to get through this level, you need to collect six poisons. After you gather all six poisons, you can use it to poison the wanderer by hitting the wanderer head-on using the poisons. The guard is immortal. Like the previous level, the key also has a sensor, so you’ll be in a race with the guard again.

Be aware, being hit by the guard costs you 100% health, being hit by the bullet costs you 10% health, and being hit by the wanderer costs you 100% health.

If you want your name on the table of time record, complete it in the shortest time possible and ta-da, you’re on the golden table with your name! Remember: the time only records in level three only. The two prior levels are to help you get accustomed to our enemies.

Target: collect six poisons, race the guard and don’t let your health reach zero.

Press Enter to continue.//

Right now, whenever the game is played, it does not shows any description. I want to include a description before any game start. 

There are some requirements for the introductory screen:
    - The introductory screen should be implemented in GamePanel.java. (No Swing or AWT components). 
    - The introductory screen should have a dark background. The game title should be displayed in large. It should appear one by one, not at the same time, by 100 characters per second.
    - While the title screen is active, nothing in the game world should move or change.

I will run Main.java to check this feature.

Result:      REJECT, then ACCEPT after clarification for what I wanted to do by commenting
Verified by: Running
Went wrong:  My prompt was somewhat vague, so instead of creating a whole new narratives page like I wanted before any level, it changes directly inside title screen, replace every thing on the title screen with the text that describe three levels and only show once before the game. Then, I have to comment to descriptively describe how I wanted my screen to look like and how it functions. After that, Zoo Code do exactly what I wanted.

### Entry 8 — <step 15>
Prompt(s):   Refer to AGENTS.md for more information about this project

In GamePanel.java, when level three starts, shows the table that has the following format:

| # | Time | Name | 
|---|------|--------|
| 1 | Time 1 | Name 1 | 
| 2 | Time 2 | Name 2 |
| 3 | Time 3 | Name 3 |
| 4 | Time 4 | Name 4 |
| . | ...... | ...... |
| 10 | Time 10 | Name 10 |

The table should be updated after every restart if needed.

Before implementing this feature, answer me one question: Is the current file remembering the time even after the program ended?

Result:      REJECT
Verified by: Running
Went wrong:  First of all, because I did not specify that I wanted all top ten to show, but instead to shorten the prompt, I use the table showed and Zoo ended up only showing the top 4, then use '...' and display the last name and time. Moreover, it only shows before the game start as a JText, not a feature that I want to always show up in the level 3. Therefore, I reprompt for Zoo to have a better description of how I want the table of recorded time function.