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

### Entry 1 — <step 0>
Prompt(s):   Read this project and explain how the pieces fit together: what does each class do, and what happens, step by step, when the program starts?
Result:      None, since this prompt is just asking for the project intepretation
Verified by: The model's intepretation of the task
Went wrong:  Nothing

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
Verified by: Eyes
Went wrong:  Zoo change my original grid. Also, Zoo Code did not follow the AGENTS.md contract regarding the note; my prompt did not verify enough what I meant it to do.

### Entry 2 — <step 1>
Prompt(s):   The grid that you copy is different from the original grid. In specific, in 10th row. The file Grid.java is strictly about the grid only: no java.awt or Swing imports in Grid. The animation or coloring should be done in GamePanel.java. Furthermore, please refer to AGENTS.md for how to write code and note.
Result:      None, since this prompt is just asking for the project intepretation
Verified by: The model's intepretation of the task
Went wrong:  Nothing

### Entry 1 — <step 0>
Prompt(s):   Read this project and explain how the pieces fit together: what does each class do, and what happens, step by step, when the program starts?
Result:      None, since this prompt is just asking for the project intepretation
Verified by: The model's intepretation of the task
Went wrong:  Nothing

### Entry 1 — <step 0>
Prompt(s):   Read this project and explain how the pieces fit together: what does each class do, and what happens, step by step, when the program starts?
Result:      None, since this prompt is just asking for the project intepretation
Verified by: The model's intepretation of the task
Went wrong:  Nothing

### Entry 1 — <step 0>
Prompt(s):   Read this project and explain how the pieces fit together: what does each class do, and what happens, step by step, when the program starts?
Result:      None, since this prompt is just asking for the project intepretation
Verified by: The model's intepretation of the task
Went wrong:  Nothing
