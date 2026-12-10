# Game: Faulty Flappy Bird


## Concept
A turn-based, top-down maze game. The player sneaks through closed mazes
(walls on all four sides), collecting items while avoiding two very different
attackers. In the final stage, the player poisons the first attacker to open
the exit door, then races the unkillable second attacker to reach it first.


## Core Rules
- The game is turn-based: enemies move only when the player moves.
- The maze is a flat grid; each move is one cell.
- Walls block everyone; nobody can leave the maze.

# Some notice:
- The version the game runs on should be Java JDK 25. All the syntax while writing this should adhere to Java JDK 25.
- Never touch *.md files, Zoo can read but can never edit those.
- How to work: smallest change possible, only touch the files the task names, don't rename existing methods, never edit test files, explain what changed.
- All .java files and images in the top folder, images loaded by file name only, no Maven or Gradle, the JUnit jar's name, test classes ending in Test
- Game rules in classes with no Swing, one class per kind of sprite
- The `junit-platform-console-standalone-1.14.3.jar` is already in the top folder. Use that jar for testing and nothing else. Don't download or add any other JUnit version or test library
- @ author: vu118
- @ version: Dec 10, 2026
- Grid: 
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