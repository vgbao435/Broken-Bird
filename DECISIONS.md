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
| 13 | Animation + hit and pickup effects | eyes + run | yes |
| 14 | Twist, part 1: Record the time (in seconds) to complete a game in Level 3 and keep it in the file. Sort the time after each run. A skip level does not count. The record is strictly for level 3. | test + run | yes |
| 15 | Twist, part 2: Shows the table as soon as level 3 starts. Ask for the player's name after the player wins. Update 10 runs with names over the run in Level 3 if needed. If time is equal, sorted by name. | test + run | yes |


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

For this step focus on two things:
Display of health bar and bullet revival time in the GUI, please don’t do it yet. That will be for the later task. Rules on how the health should be displayed:
The health bar is displayed like a progress bar. The initial default is 100/100 health. Whenever the player loses health, whether because of touching the wanderer or by bullet, decrease health accordingly in the progress bar.
The bullet revival bar is by default 0 seconds. After each bullet is dodged, it will be 5/5 (full) and then updates the revival time every 0.1 seconds time step
Lose condition: The player lose when health = 0; stop the program when health = 0;
I will test this feature by running it with java Main.java.

Result:      ACCEPT
Verified by: Eyes
Went wrong:  This is one of my mistake, I forgot to delete the part that defer the task, so Zoo only do half of what I wanted. I checked the logic, it was correct, and will be for now be APPROVED. The next prompt will decide whether to approved or reject the whole thing by running, rather than speculation alone.

### Entry 10 — <step 4>
Prompt(s):   Refer to AGENTS.md and DECISIONS.md for more information about this project

For this step focus on two things:
Display of health bar and bullet revival time in the GUI. Rules on how the health should be displayed:
The health bar is displayed like a progress bar. The initial default is 100/100 health. Whenever the player loses health, whether because of touching the wanderer or by bullet, decrease health accordingly in the progress bar.
The bullet revival bar is by default 0 seconds. After each bullet is dodged, it will be 5/5 (full) and then updates the revival time every 0.1 seconds time step

I will test this feature by running it with java Main.java.

Result:      ACCEPT
Verified by: Reading code and running
Went wrong:  Nothing

### Entry 11 — <step 5>
Prompt(s):   Refer to AGENTS.md and DECISIONS.md for more information about this project

Created Coin.java (no awt owr Swing) that holds the logic of coins: 
5 coins should be placed at random places that satisfy the following rule: the coin is not placed where the Player originally started, the coin is not placed where the wall is.
The coin is a 10 x 10 pixel.
Win condition for player: Collect 5 planted coins. The coin is collected by players going into the cell that contains the coin. End the program when either win condition or lose condition is achieved.

Result:      ACCEPT
Verified by: Reading code and running
Went wrong:  Nothing

### Entry 12 — <step 6>
Prompt(s):   Refer to AGENTS.md for more information about this project

Now we have fundamentally completed the logic for level 1. For level 2, the logic is roughly the same. However, we have a problem here: When the lose condition or win condition is reached, the program stops working. For one level, that’s fair, but for two or more levels, that means level 2 can never be reached. Our task will concentrate on resolving that problem.

After the win or lose condition is reached, there will be a text pop up that asks the user whether they want to restart the level or not. For the circumstance of win condition, the pop up text will also ask whether the player wants to continue to the next level. The options should be in the form of buttons.

Created Poison.java, Guard.java and Key.java without doing anything.

Result:      ACCEPT
Verified by: User
Went wrong:  Nothing

### Entry 13 — <step 7>
Prompt(s):   Refer to AGENTS.md and DECISIONS.md for more information about this project

Sometimes, the level is too hard, and in this game, level 1 and level 2 is skippable (level 3 is not skippable unless the player want to restart the game). In this game, to skip from level 1 to level 2, or from level 2 to level 3, the player will press key "S".

Implement this in GamePanel.java and change other files if needed, but change at least at possible.

I will use java Main.java to check this feature.

Result:      ACCEPT
Verified by: User
Went wrong:  Nothing

### Entry 14 — <step 8>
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

- Comment: It seems like there's an NullPointerException error when changing from level 1 to level 2.

Result:      REJECT, and then ACCEPT
Verified by: Running
Went wrong:  Initially, when I run the program using java Main.java, there's an error with the bullet-revival bar that causes NullPointerException that causes the program to crash. After the comment, nothing goes wrong, but this prompt takes Zoo Code 45 minutes to think, so from now on, I'll truncate the prompt and break down tasks to make it less task so that the thinking time isn't too long.

### Entry 15 — <step 8>
Prompt(s):   Refer to AGENTS.md and DECISIONS.md for more information about this project

In the Guard.java file, modify the code regarding the following rule of the guard.java:
The guard has the same rule with span of vision in wanderer.java. That is already implemented in the file. What happens when the player is in the span of vision is that the guard will remember the position that the player steps on and walk toward that grid. While walking, the span of vision is turned off. When the guard comes to the aforementioned grid, it will turn on the span of vision again. If it detects the player once again, then it will move toward the player again; if it doesn’t it doesn't move.
The guard’s move should resemble line 92 - 106 in Wanderer.java and line 159 - 164 in GamePanel.java

Result:      ACCEPT
Verified by: Reading
Went wrong:  Nothing. This task hasn't changed the movement of the guard yet, but it set up the logic. The logic, from my own reading, is fairly OKAY. I'm not 100% sure. Next task will verify if the logic is broken or not.

### Entry 16 — <step 8>
Prompt(s):   Refer to AGENTS.md for more information about this project

In the GamePanel.java file, modify the code to make the Guard.java move.

Look specific at line 159 - 164 in GamePanel.java

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 17 — <step 8>
Prompt(s):   Refer to AGENTS.md for more information about this project

For the next part, we'll focus on the lose condition of the player against the guard. When the player touch the guard, the health immediately drop to 0. This can be done using (229 -> 239) method checkTouch() in GamePanel.java and checkLose() (244 -> 248) the same file. For the health bar, pleases see the (381 -> 422), especially the part where the health bar is described.

In Player.java, create another method called touchGuard that works like touchWanderer. I believe there's no need to change Guard.java in this request, but if it's necessary, change it. Modify the GamePanel.java. Every other file should remained untouched except for the Main.java if it's needed. You can read but cannot modify.

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 18 — <step 9>
Prompt(s):   Refer to AGENTS.md for more information about this project

For the next part, we'll focus on the key.
The key behaviour is: I will randomly appears in the map. Places the key cannot end up at is:

1. The place where the guard stands;
2. The wall
3. The door
4. If you divided the map into 4 quarters, it should not appear in the second quarter

When the player touches it, it disappear. Concurrently, the guard also do not chase player anymore after this point.

Modify the Guard.java, Key.java, GamePanel.java and Player.java

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 19 — <step 9>
Prompt(s):   Refer to AGENTS.md for more information about this project

When the player touches the key, the behaviour of the guard also change. The behaviour of the guard now will depends on when the player presses the key. The guard does not move according to the key's direction, but it moves when one of the gour key is pressed. Its destination is the door.

The guard use a BFS algorithm to find the shortest path from where it stands to find the shortest path to the door. If it reaches the door before the player, it's a lose condition. If it reaches the door the same time or after the player, it's a win condition. During this time, the kill condition (touches -> health = 0) will not apply.

Modify the Guard.java and GamePanel.java

I will use java Main.java to check this feature.

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 20 — <step 11>
Prompt(s):   Next, we'll focus on level 3. On level 3, we'll use different map:

"######################",
"#P.....####.....###..#",
"#......####..........#",
"#.####..##....######.#",
"#.###...##......####.#",
"#.##..........#.#....#",
"#.##..........#......#",
"#.......#######......#",
"###.##..#.......#.##.#",
"###.##..#....##...##.#",
"###.##......###...##.#",
"###..#####.####.####.#",
"###..#####..###.####.#",
"###.....#...###...##.#",
"###.###.#.#.###...##.#",
"###.###...#.......##W#",
"###......##....##.##GD",
"###.....##..#..##.##.#",
"###.##..##....###.##.#",
"#...##.##########.##.#",
"#......##########....#",
"######################",

Please fix this in Grid.java and GamePanel.java. Do not touch any method yet, we'll work on that later. In order to fit the map, please change the size in Main.java. Additionally, each grid now has a size of 36, instead of 40 pixels

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 21 — <step 11>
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

### Entry 22 — <step 11>
Prompt(s):   Refer to AGENTS.md for more information about this project

Modify Poison.java (no awt owr Swing) that holds the logic of coins: 
6 poisons should be placed at random places that satisfy the following rule: the poison is not placed where the Player originally started, the poison is not placed where the wall is.
The poison is a 10 x 10 pixel.
The poison doesn't appear at the same time. A poison can only appear if another poison is picked up. For example, while poison 1 is still appear, then poison will not shows up.
After a person touch the poison, the poison is counted as have been picked up and disappear from the map. After all 6 poisons have been picked up, no other poison will appear.

I will test by running java Main.java.

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 22 — <step 11>
Prompt(s):   Refer to AGENTS.md for more information about this project

Implement Guard and Wanderer: Both have the same behaviour as described in level 1 and level 2.

I will use java Main.java to test. Modify Guard.java, Player.java, Wanderer.java and GamePanel.java.

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 23 — <step 12>
Prompt(s):   Refer to AGENTS.md for more information about this project

After the players have collected 6 poisons, they can kill the wandered by touching them. Similarly to when the player pick up the key in level 2, this is when the race condition starts with the guard.

I will use java Main.java to test. You may modify Guard.java, Player.java, Wanderer.java and GamePanel.java.

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 24 — <step 12>
Prompt(s):   Refer to AGENTS.md for more information about this project

After the players have collected 6 poisons, they can kill the wandered by touching them. Similarly to when the player pick up the key in level 2, this is when the race condition starts with the guard.

I will use java Main.java to test. You may modify Guard.java, Player.java, Wanderer.java and GamePanel.java.

Result:      REJECT
Verified by: Running
Went wrong:  The race condition for the game is when the player kill the wanderer. However, when the player collect enough 6 poisons, the race condition has already started. 

### Entry 25 — <step 12>
Prompt(s):   Refer to AGENTS.md for more information about this project

Currently, the race condition starts when the player picks up 6 poisons, when it's supposed to when the player kills the wanderer. That means the race condition is currently wrong according to my initial plan.

I will use java Main.java to test. You may modify Guard.java, Player.java, Wanderer.java and GamePanel.java.

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 26 — <step 13>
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

### Entry 27 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

I just added new Wall.png, Tiles12.png

Using PixelSprite.java and implement in GamePanel.java:
- Replace current design of wall in level 1 and 2 by Wall.png
- Replace current design of floor in level 1 and 2 by Tiles.png

I Know that they are 40 x 40 so please scale them to 36 x 36 and apply to all of the walls and floors.

I will test the design by running java Main.java.

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing (except that the design looks so ugly)

### Entry 28 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

For level 3, please add a bar where a is shows the number of poison collected: Every times a poison is collected, the bar shows (number of poisons) / 6, with the maximum of 6 poisons. After 6 poisons was collected, the bar will dissappear and shows a status: poison can be activated to kill the wanderer.

Can you uninstall the wall from all the levels, and use the tiles only?

Result:      REJECT
Verified by: Running
Went wrong:  The second request was ambigious, and that led to Zoo Code thinking what I want was to replace the wall with another tiles.png image, since I have two tiles.png and tiles12.png.

### Entry 29 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

I want the wall to keep being the wall, but stop using wall.png to illustrate the wall, instead using the original method to portray the wall, like the currect wall in level 3

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 30 — <step 14>
Prompt(s):   Refer to AGENTS.md for more information about this project

From the start, create a file HighScore.text. The purpose of this file is to record the top 10 score for level 3.

When level 3 starts, include a timer in the side bar that shows how long the level 3 has begun. Record it in the HighScore.text and sort from the shortest time to the longest time.

Result:      ACCEPT
Verified by: Reading the code
Went wrong:  Nothing

### Entry 31 — <step 14>
Prompt(s):   Refer to AGENTS.md for more information about this project

Create a new class called HighScoreTable.java (not swing or awt, those should be handled in GamePanel.java). This will be the file that is responsible for the logic of the HighScore. There are sone rule about the high score:
    - The high score only counts when the player win the game. In the case when the player stop the game when they haven't won yet, or lose, don't record the game.
    - If the player wins the game, there should be a pop-up text that ask the player to type in their name. Then, the time and the name should be stored in HighScore.text in the format: [time] [name] as one line. For the next entry use another line.
    - Create a Memory.java (pure logic). Everytime HighScore.txt receive a new entry, it should be parsed into Memory.java. There, Memory.java will sort the time from the shortest time to the longest time and the type back in HighScore.txt. Notice: If this has been implemented one way or another in the code, please ask my permission before implementing it.

Result:      ACCEPT
Verified by: Reading the code
Went wrong:  From my point of view, nothing go wrong. But the next prompt will verify my concern.

### Entry 32 — <step 15>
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
Went wrong:  Runtime error

### Entry 33 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

Create the file GameLogic.java. No features will be implemented in this step. The only thing in this step is seperate the game logic from GamePanel.java so GamePanel.java is purely about art and animation only.

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing, the runtime error is still there, but it's because the only task I ask for this step is to seperate the GameLogic.java from the GamePanel.java, not resolving the error.

### Entry 34 — <step 15>
Prompt(s):   Refer to AGENTS.md for more information about this project

There's currently a compile error regarding the tiles3.png. Please fix that.
Also, when I meant the table shows, what I meant is it should be showsn alongside the bar, not as a pop-up that only shows when level 3 starts.
Add a mechanism to sort the text by name when there are two entry with the same time.
The level should also stops at level 3 only, there should be no level 4.

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 35 — <step 10>
Prompt(s):   Refer to AGENTS.md for more information about this project

Create a title screen that appears when the game first starts, before Level 1 begins.
There are some requirements for the title screen:
    - The title screen should be implemented in GamePanel.java using a game state (TITLE and PLAYING). (No Swing or AWT components). 
    - The title screen should have a dark background. The game title should be displayed in large, centered text, while the goal and control instructions should be displayed below it in smaller, centered text
    - Use the following exact wording.
        - Title: BROKEN BIRD
        - Goal: COMPLETE 3 LEVELS OF THE GAME
        - Controls: PRESS ENTER TO START, PRESS ARROWS TO CONTROL THE PLAYER, AND PRESS S TO SKIP LEVELS 1 AND 2.
    - While the title screen is active, nothing in the game world should move or change.

I will run Main.java to check the maze

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 36 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

I've added a compilations of coins dimension in 01coin.png. There are 8 coins, and the different coins image are meant to animate the coin swirling around. Please devided the 8 coins into 8 equals part, each 120x120 and then each of the frames of the coin should be framed to 20 x 20 pixel and replace the current coin art. You should set about 0.5s/frame when you replace the current coin; and the coin loop forever unless being touched. Furthermore, scale the poison.png to 20 x 20 size

I will run Main.java to check the maze

Result:      ACCEPT
Verified by: Running and Reading
Went wrong:  Runtime Error. Then I ask Zoo code there's a runtime error since it compile just fine, and it finds the error. The error was that it uses miliseconds, and once miliseconds get too high, because it converse miliseconds to interger, it becomes a negative number. Zoo should have convert it after doing the arthmetic operation, not before. Since this is an easy fix, I do it myself after spotting the error. 

### Entry 37 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

I've added bird.png, bird2.png, wanderer.png, wanderer2.png, guard.pnd, guard2.png. The wanderer.png and wanderer2.png is in a special condition, so we should leave it to later. We'll focus on the bird and the guard first.

- If the bird.png, bird2.png, guard.png and guard2.png is not scaled to 30 x 30, please do so.
- After than, replace the player with the bird image and the guard with the guard image.
- The rule on what to display is that if the player is moving left, use bird2.png, if the player is moving right, use bird.png. If the player is moving up or down, use the latest png used. If the guard is moving left, use bird2.png, if the player is moving right, use bird.png. If the player is moving up or down, use the latest png used.
- The default for each new level is bird.png and guard2.png

I will run Main.java to check the maze

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 38 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

You should see that wanderer.png and wanderer2.png does not have convetional square size. Can you please scale them to 30 x 30. Further more, replace the wanderer with the wanderer image. The rule on what to display is that if the wanderer is moving left, use wanderer2.png, if the wanderer is moving right, use wanderer.png. If the wanderer is moving up or down, use the latest png used.

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 39 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

Right now, in level one, the level ended right after the player collect 5 coins. But I want the level to continue: the player only wins the game when after they have collect 5 coins, they move to the door. There is no race condition with level 1. Modify GameLogic.java, GamePanel.java, Wanderer.java anf Player.java if needed (not necessarify all and not constraint to only that)

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 40 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

I've just added Door.png. The Door.png is a 36 x 72 (or 72 x 36) image, with the top 36 x 36 depict the door when it's being closed, and the lower 36 x 36 depict the door when it's being opened. In level one, level two and level three, the door stay closed until either:
- Level 1: all coins are collected
- Levdl 2 and 3: Race conditions is reached

Using this image, please use it to depict when the door is closed and the door is opened.

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 41 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

There's four png file: BulletN.png, BulletW.png, BulletS.png, BulletE.png. Each of those belongs to the Bullet image that is shoot by the wanderer.
- If the bullet is travelling north, use BulletN.png
- If the bullet is travelling west, use BulletW.png
- If the bullet is travelling south, use BulletS.png
- If the bullet is travelling east, use BulletE.png

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 42 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

Right now, the logic of the wanderer is to change direction when it meets the wall. Can you change the logic to: change direction when it meets a junction: 
- A junction is defined as: if at a certain cell, there is a new possible direction, not including turning back and going forward, then it's a junction.
- When the wandered meets a junction, it picks random one of the direction. There are two cases: if the cell forward is a wall, it can turn back. If the cell forward isn't a wall, it can't choose turn back.

Please verify with me concerning this prompt if there's anything ambigious you want to clarify before making edits.

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 43 — <step 13>
Prompt(s):   Refer to AGENTS.md for more information about this project

The poison and the key inside this game is currently standing still. Makes it jump up and down.

This is one of the potential method that you can use as a reference:

public void draw(Graphics2D g, double xx, double yy, int frameW, int frameH) {
        //update x and y
        this.x = xx;
        this.y = yy;

        // Calculate scale factor -> constant can be any value that works for your design
        this.scale = frameW / 300;

        // Resets animation loop -> you could also have it switch directions! Try out ideas and see what works.
        if (this.animationStep > (3 * this.scale)) {
            this.animationStep = 0;
        }

        // Convert to int for draw image and apply animation on the y axis
        int px = (int) x;
        int py = (int) y - animationStep * scale;

        // Draw the image at the x/y location. The image size is defined by width and height
        g.drawImage(image, px, py, this.image.getWidth(), this.image.getHeight(), null);

        // Increment the animation loop
        this.animationStep += Math.max(1 * this.scale / 2, 1);
    }

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing

### Entry 44 — <step 13>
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

Result:      ACCEPT
Verified by: Running
Went wrong:  Nothing