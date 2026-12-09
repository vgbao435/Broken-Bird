Name: Gia Bao Vu

Twist: Record the time (in seconds) of the play and shows the top ten score with names of the play. This twist will sort the time play behind the scene and change the attitude of the player toward the game, creating a competitive atmosphere and encourages player to strive to get in the top ten. Rules to for the top time: times sorted fastest first, ties broken by name, only the top 10 kept, skipped runs not recorded (which means if the game is skipped and not complete, the game will not record the time).

## Decomposition

| # | Step | Oracle |
|---|------|--------|
| 1 | Grid + player renders | eyes |
| 2 | Arrow-key movement | eyes |
| 3 | Collision (walls block) | test / run |
| 4 | First Level: monster (move and shoot when detected player, delayed between next shoot) + lose condition | run + test |
| 5 | Win condition level 1: Collect 5 planted coins | test + run |
| 6 | Skip feature | test + run |
| 7 | Restart feature | test + run |
| 8 | Second level: monster (chase if detected player) + lose condition | run + test |
| 9 | Win condition level 2: Take the key in the map, and race the monster to the gate. It use BFS to reach the gate from where it was standing. The guard doesn't move if it does not detect the player. | run + test |
| 10 | Title screen + status line | eyes |
| 11 | Third level: Both monster and kill condition for the first monster: after collecting 6 poisons, touch the first monster to kill. Second monster is unkillable. Lose condition is the same. | test + run |
| 12 | Win condition level 3: Kill the first monster and reach the gate before the second monster. Hint: you have to lure the guard away, since it starts right next to the door | test + run |
| 13 | Animation + hit and pickup effects | eyes + run |
| 14 | Twist, part 1: Record the time (in seconds) to complete a game in Level 3 and keep in the file. Sort the time after each run. A skip level do not count. The record is strictly for level 3. | test + run |
| 15 | Twist, part 2: Shows the table as soon as level 3 starts. Ask for the player's name after the player win. Update 10 run with names over the run in Level 3 if needed. If time equal, sorted by name. | test + run |

## Tour for the grader

| Requirement | Where to see it |
|---|---|
| Two kinds of opponents | First hunter moves randomly and shoots you if it detects you. Second hunter chases after you if it detects you. First level features the first hunter, second level features the second hunter, and third level features both.<br><br>In level two and three, under certain specified condition (taking the key in level 2, killing the first hunter in level 3), you will have to race with the hunter to the gate. So it's important to decide when to activate the racing condition. |
| Three kinds of things in the world | Walls block you. Coins collecting in level 1. Keys open the exit gate in level 2. Poison kills the hunter in level 3. |
| Three stages | Levels 1 to 3, with the difficulty increases accordingly: first level features the first hunter, second level features the second hunter, and third level features both. Press S to skip to the next level. |
| Animation | The first hunter will fall down when it's killed (only in level 3); the hunters and the player change their direction to their moving direction (left-right only) |
| Twist | In the right hand side of the game, a table shows the 10 best runs recorded as soon as level 3 starts. A timer shows your current run time in level 3. A text will pop up when you finish the game without skipping level 3 (skipping level 1 and level 2 does not affect your run time in level 3) and asks for your name. If your time made it to the top 10, the table will update. The recorded time only reflects your performance in level 3. |

### Entry 1 — <step 1>
Prompt(s):   Read this project and explain how the pieces fit together: what does each class do, and what happens, step by step, when the program starts?
Result:      ACCEPT
Verified by: The model's intepretation of the task
Went wrong:  Nothing

### Entry 2 — <step 1>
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

### Entry 3 — <step 1>
Prompt(s):   The grid that you copy is different from the original grid. In specific, in 10th row. The file Grid.java is strictly about the grid only: no java.awt or Swing imports in Grid. The  coloring should be done in GamePanel.java. Furthermore, please refer to AGENTS.md for how to write code and note.
Result:      ACCEPT
Verified by: Running the code to see the outcome.
Went wrong:  Nothing.

### Entry 4 — <step 2 + 3>
Prompt(s):   Create a new Player.java class. Coloring and interaction should be written inn GamePanel.java class as discussed before, no coloring or interaction in Player.java class. Some of the behaviour by Player.java class:
1. the Player is controlled by four keys: UP, RIGHT, LEFT and DOWN. Each arrows denote the next direction that the player will go, unless it is blocked by the wall "#". The player moves one cell per pressed. If there's a wall, do nothing, don't crash, don't report error.
2. For now, the Player will be described by a cell 30 x 30 pixel, and the place that the player start in denoted by "P" in the map. Change the place the player start now as a floor.
3. To check, I will run and press arrow to test
Result:      ACCEPT
Verified by: Running the code to see the outcome.
Went wrong:  There's a minor error: wrong author and the date despite described in AGENTS.md, but I change it by myself.

### Entry 5 — <step 4>
Prompt(s):   Refer to AGENTS.md for the brief description about the project and how to write the code

For the first level and the second level, we will use the same grid, and the same grid logic. However, for each of the levels of the first two, we only need two: the player and the wanderer/the monster. The third level will feature both of them.
For now, we will focus on level one and use the current grid we’ve been using.
Create a Wanderer.java file that features the wandered (no swing or awt used, all those should be implemented in GamePanel.java). The wanderer have some fundamental rule as followed:
    - It goes in a random direction. That does not mean it just changes its direction every 1 millisecond, but more like this: it goes in a certain direction until it meets the wall. If it hits the wall, I choose one of the existing directions to continue, including the direction it was initially going in.
    - More rules will be introduced in later prompts.
I will test this feature by running it.

Result:      REJECT 
Verified by: Reading the code
Went wrong:  The Wanderer only move when the player press the key, which was not how I suppose it to be. The Wanderer should function independently, not dependent on the player's interaction.

### Entry 6 — <step 4>
Prompt(s):   It goes in a random direction. That does not mean it just changes its direction every 1 millisecond, but more like this: it goes in a certain direction until it meets the wall. If it hits the wall, I choose one of the existing directions to continue, including the direction it was initially going in.

When I say this, what I meant is that the wanderer should not move instantly, like too fast. But what I also meant is that the Wanderer moves independently, it should not be dependent on whether the player press the key or not

Result:      ACCEPT 
Verified by: Reading the code
Went wrong:  The time interval that the wanderer should wait is very small (only 10ms), but that's a minor fix.

### Entry 7 — <step 4>
Prompt(s):   Refer to AGENTS.md and DECISIONS.md for more information about this project

Modify the Wanderer.java file that features the wanderer (no swing or awt used, all those should be implemented in GamePanel.java). The wanderer have some fundamental rule as followed:

    - It goes in a random direction. That does not mean it just changes its direction every 1 millisecond, but more like this: it goes in a certain direction until it meets the wall. If it hits the wall, I choose one of the existing directions to continue, including the direction it was initially going in. (already implemented, no need to change files to implement this)
    - (to be implemented): A span of vision is defined by the following definition: When the wanderer is standing at column x and row y, its vision spans across column x and row y until its vision is blocked by the wall. In this game, its vision is important because there’s another feature that uses the span of vision. The span of vision should be updated every new time it moves to another cell.
    - When the player steps into the span of vision, the wandered dodge a bullet at the player. The wanderer’s behaviour (its random movement) is not affected by this occasion. For this step, do not do anything about the bullet, we don’t need that yet. Instead, change the color of the grid to denote the vision span of the wandered
    - More rules will be introduced in later prompts.

I will test this feature by running it with java Main.java.


Result:      ACCEPT
Verified by: Running the code
Went wrong:  Nothing

### Entry 8 — <step 4>
Prompt(s):   Refer to AGENTS.md and DECISIONS.md for more information about this project

Modify the Wanderer.java file that features the wanderer (no swing or awt used, all those should be implemented in GamePanel.java). The wanderer have some fundamental rule as followed:
It goes in a random direction. That does not mean it just changes its direction every 1 millisecond, but more like this: it goes in a certain direction until it meets the wall. If it hits the wall, I choose one of the existing directions to continue, including the direction it was initially going in. (already implemented, no need to change files to implement this)
(to be implemented): A span of vision is defined by the following definition: When the wanderer is standing at column x and row y, its vision spans across column x and row y until its vision is blocked by the wall. In this game, its vision is important because there’s another feature that uses the span of vision. The span of vision should be updated every new time it moves to another cell. (already implemented, no need to change files to implement this)
When the player steps into the span of vision, the wandered dodge a bullet at the player. The wanderer’s behaviour (its random movement) is not affected by this occasion. For this step, do not do anything about the bullet, we don’t need that yet. Instead, change the color of the grid to denote the vision span of the wandered. (already implemented, no need to change files to implement this)
If the player is visible in the wanderer’s vision, then the bullet is shot in the direction that the player was seen, and disappears if it touches the wall. However, bullets are not shot constantly. Between the first and the second time (and so on) a bullet is shot from the wanderer, there should be at least an interval of 5 seconds.

Modify in Player.java and the Wanderer.java file: Each person originally has 100% health. If it touches the Wanderer while moving, the health immediately drops to 0%. If the player is hit by the bullet, they drop their health by 10%.

Create Bullet.java and modify Wanderer.java and Player.java: 
Bullet behaviour: If the player is visible in the wanderer’s vision, then the bullet is shot.
The bullet is 6 x 6 pixel (for now).

For the display of health bar and bullet revival time in the GUI, please don’t do it yet. That will be for the later task.

I will test this feature by running it with java Main.java.

Result:      REJECT, modify prompts using comment, and then ACCEPT
Verified by: Reading code and running
Went wrong:  Zoo Code use health on the wanderer instead of the player

### Entry 8 — <step 4>
Prompt(s):   Refer to AGENTS.md and DECISIONS.md for more information about this project

Modify the Wanderer.java file that features the wanderer (no swing or awt used, all those should be implemented in GamePanel.java). The wanderer have some fundamental rule as followed:
It goes in a random direction. That does not mean it just changes its direction every 1 millisecond, but more like this: it goes in a certain direction until it meets the wall. If it hits the wall, I choose one of the existing directions to continue, including the direction it was initially going in. (already implemented, no need to change files to implement this)
(to be implemented): A span of vision is defined by the following definition: When the wanderer is standing at column x and row y, its vision spans across column x and row y until its vision is blocked by the wall. In this game, its vision is important because there’s another feature that uses the span of vision. The span of vision should be updated every new time it moves to another cell. (already implemented, no need to change files to implement this)
When the player steps into the span of vision, the wandered dodge a bullet at the player. The wanderer’s behaviour (its random movement) is not affected by this occasion. For this step, do not do anything about the bullet, we don’t need that yet. Instead, change the color of the grid to denote the vision span of the wandered. (already implemented, no need to change files to implement this)
If the player is visible in the wanderer’s vision, then the bullet is shot in the direction that the player was seen, and disappears if it touches the wall. However, bullets are not shot constantly. Between the first and the second time (and so on) a bullet is shot from the wanderer, there should be at least an interval of 5 seconds.

Modify in Player.java and the Wanderer.java file: Each person originally has 100% health. If it touches the Wanderer while moving, the health immediately drops to 0%. If the player is hit by the bullet, they drop their health by 10%.

Create Bullet.java and modify Wanderer.java and Player.java: 
Bullet behaviour: If the player is visible in the wanderer’s vision, then the bullet is shot.
The bullet is 6 x 6 pixel (for now).

For the display of health bar and bullet revival time in the GUI, please don’t do it yet. That will be for the later task.

I will test this feature by running it with java Main.java.

Result:      REJECT, modify prompts using comment, and then ACCEPT
Verified by: Reading code and running
Went wrong:  Zoo Code use health on the wanderer instead of the player

### Entry 9 — <step 4>
Prompt(s):   Refer to AGENTS.md and DECISIONS.md for more information about this project

Modify the Wanderer.java file that features the wanderer (no swing or awt used, all those should be implemented in GamePanel.java). The wanderer have some fundamental rule as followed:
It goes in a random direction. That does not mean it just changes its direction every 1 millisecond, but more like this: it goes in a certain direction until it meets the wall. If it hits the wall, I choose one of the existing directions to continue, including the direction it was initially going in. (already implemented, no need to change files to implement this)
(to be implemented): A span of vision is defined by the following definition: When the wanderer is standing at column x and row y, its vision spans across column x and row y until its vision is blocked by the wall. In this game, its vision is important because there’s another feature that uses the span of vision. The span of vision should be updated every new time it moves to another cell. (already implemented, no need to change files to implement this)
When the player steps into the span of vision, the wandered dodge a bullet at the player. The wanderer’s behaviour (its random movement) is not affected by this occasion. For this step, do not do anything about the bullet, we don’t need that yet. Instead, change the color of the grid to denote the vision span of the wandered. (already implemented, no need to change files to implement this)
If the player is visible in the wanderer’s vision, then the bullet is shot in the direction that the player was seen, and disappears if it touches the wall. However, bullets are not shot constantly. Between the first and the second time (and so on) a bullet is shot from the wanderer, there should be at least an interval of 5 seconds. (already implemented, no need to change files to implement this)

Modify in Player.java and the Wanderer.java file: Each person originally has 100% health. If it touches the Wanderer while moving, the health immediately drops to 0%. If the player is hit by the bullet, they drop their health by 10%. (already implemented, no need to change files to implement this)

Create Bullet.java and modify Wanderer.java and Player.java: 
Bullet behaviour: If the player is visible in the wanderer’s vision, then the bullet is shot.
The bullet is 6 x 6 pixel (for now). (already implemented, no need to change files to implement this)

For this step focus on two things:
Display of health bar and bullet revival time in the GUI, please don’t do it yet. That will be for the later task. Rules on how the health should be displayed:
The health bar is displayed like a progress bar. The initial default is 100/100 health. Whenever the player loses health, whether because of touching the wanderer or by bullet, decrease health accordingly in the progress bar.
The bullet revival bar is by default 0 seconds. After each bullet is dodged, it will be 5/5 (full) and then updates the revival time every 0.1 seconds time step
Lose condition: The player lose when health = 0; stop the program when health = 0;
I will test this feature by running it with java Main.java.

Result:      APPROVED
Verified by: Eyes
Went wrong:  This is one of my mistake, I forgot to delete the part that defer the task, so Zoo only do half of what I wanted. I checked the logic, it was correct, and will be for now be APPROVED. The next prompt will decide whether to approved or reject the whole thing by running, rather than speculation alone.

### Entry 10 — <step 4>
Prompt(s):   For this step focus on two things:
Display of health bar and bullet revival time in the GUI, please don’t do it yet. That will be for the later task. Rules on how the health should be displayed:
The health bar is displayed like a progress bar. The initial default is 100/100 health. Whenever the player loses health, whether because of touching the wanderer or by bullet, decrease health accordingly in the progress bar.
The bullet revival bar is by default 0 seconds. After each bullet is dodged, it will be 5/5 (full) and then updates the revival time every 0.1 seconds time step

I will test this feature by running it with java Main.java.

Result:      
Verified by: 
Went wrong:  






