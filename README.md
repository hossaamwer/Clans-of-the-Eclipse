# CLANS OF THE ECLIPSE

## Project Description & Implementation Guide

A prophecy-and-battle strategy game under the Eternal Eclipse

## Gameplay Screenshots

### Main Menu

![Main menu with player setup and game options](docs/screenshots/01-Menu.png)

### Prophecy Phase

![Players choose their prophecy for the round](docs/screenshots/02-Prophecy.png)

### Card Selection

![Player hand, score and round information during card selection](docs/screenshots/03-Table.png)

### Battle Arena

![Fire and Earth units facing each other beneath the eclipse](docs/screenshots/04-Battle.png)

*Battle screenshot color-graded to match the gallery.*


---

## Setup

1. Clone the repository to your local machine.
2. Import the project into your preferred Java IDE.
3. Let Maven resolve the project dependencies automatically.
4. Make sure your environment is configured with:
   - Java 11 or later
   - Maven v3.8.1 or later
   - UTF-8 encoding
5. Review the provided project files before starting your implementation.

### Provided Starter Files

The repository already includes a small scaffold to help you get started:

- `TemplateSkeleton.md`
  - Use this as a guide for planning your package structure, classes, enums, exceptions, and responsibilities.
- `src/main/resources/config/ClansOfTheEclipseGame.properties`
  - Contains starter game-flow constants and rule configuration.
- `src/main/resources/config/ClansOfTheEclipseRewards.properties`
  - Contains starter scoring and bonus values.
- `src/main/resources/config/ClansOfTheEclipseUnitsDistribution.properties`
  - Contains the initial unit distribution for the barracks.
- `src/main/resources/EmptyScoreSheet.txt`
  - Contains a starter score sheet format you may use as a reference for round summaries and final scoring output.
- `src/test/`
  - Contains starter test scaffolding. You are strongly encouraged to add your own additional tests.

### Do Not Alter

Do not modify the core provided files below. These files define the project scaffold and course material, and changing them may interfere with evaluation.

- Root folder (`/`)
  - `Grades.md`
  - `README.md`
  - `TemplateSkeleton.md`
  - `pom.xml`
- Main Java entry scaffold (`/src/main/java/game/`)
  - `Main.java`
- Test folder (`/src/test/`)
  - Provided test files

You are free and encouraged to add your own classes, enums, exceptions, utilities, resources, and additional test files as needed.

If your team believes an additional external library is necessary, do not modify `pom.xml` on your own. Contact the instructor first and request approval before adding new dependencies.

## Grading

The `Grades.md` file in your repository will be updated with milestone grades for each team. Individual performance will be assessed during the final evaluation presentation.

## Submission Workflow

- Each team should keep work under version control and commit regularly.
- For each milestone, make sure the required deliverables are present in the repository before the deadline.
- Submission is done by pushing your final work to the repository and tagging the submission commit.
- Exact tag names:
  - `Milestone-1`
  - `Milestone-2`
  - `Milestone-3`
- Branches and pull requests may be used for team collaboration, but the final milestone submission must be merged into the main working branch before the deadline.
- Direct pushes are allowed as long as the final milestone state is clearly tagged.
- Milestone 1 submission should include `ProjectSkeleton.md` in the repository root and the initial project structure.
- Milestone 2 submission should include the completed engine and a working CLI version of the game.
- Milestone 3 submission should include the GUI integrated with the engine.

---

## 1. Overview

**Clans of the Eclipse** is a two-player turn-based strategy game implemented in Java.

Players compete across **10 rounds**, using mystical units drawn from a shared **Barracks**.

Each round, players must:

1. Draw units
2. Declare a **Prophecy** (predict how many battles they will win)
3. Play units across a sequence of **Battles**
4. Score points based on how accurate their prophecy was

Winning is not about winning the most battles —
it is about predicting your performance **accurately**.

---

## 2. Learning Objectives

This project is designed to strengthen your ability to:

- Design clean object-oriented systems
- Separate logic into well-defined components
- Model complex game rules using classes and enums
- Handle invalid states using custom exceptions
- Build a structured, maintainable Java project
- Implement both a CLI/engine-based game and a GUI version

---

## 3. Game Summary

### Game Length

- The game consists of **10 rounds**

### Round Structure

In round `r`:

- Each player draws `r` units from the Barracks
- There will be exactly `r` battles in that round

### Phases per Round

#### Phase 1 — Prophecy

- Each player secretly chooses a number:

  ```
  0 ≤ prophecy ≤ number of battles
  ```

- Both players reveal their prophecy simultaneously

#### Phase 2 — Battles

- Players play one unit per battle
- One player leads, the other responds
- The winner of each battle leads the next one

---

## 4. Core Mechanics

### 4.1 Barracks

- A shared pool of all units
- Contains **71 units total**
- Shuffled at the start of each round
- All battled units are returned after each round

---

### 4.2 Unit Types

#### Clan Units (Numbered 1–13 + Clan King)

- Fire 🔥
- Earth 🌿
- Water 🌊
- Shadow 🌑

Each clan has:

- 13 numbered units
- 1 King

---

#### Special Units

- Overlord (1 total)
- Oracles (2 total)
- Raiders (5 total)
- Scouts (5 total)
- Shapeshifter (1 total)
- Leviathan (1 total)

---

### 4.3 Battle Rules

#### Step 1 — Determine Battle Clan

- If the first unit is a numbered clan unit → defines the **Battle Clan**
- If the first unit is:
  - Scout / Raider / Oracle / Overlord → no clan
- If no clan → responder may define it

---

#### Step 2 — Follow Rule

If a **Battle Clan** is defined:

- Player **must** play that clan if possible
- Special units can always be played anytime

---

#### Step 3 — Resolve Battle

Resolution order:

1. **Leviathan**
   - If played → battle is destroyed
   - No winner
   - Does not count toward prophecy

2. **Oracle vs Overlord**
   - Oracle always wins

3. **Normal Hierarchy**

   ```
   Overlord
   Raider
   Oracle
   Shadow units
   Battle clan units
   Scouts
   ```

Tie-breaking:

- Raider vs Raider → first played wins
- Oracle vs Oracle → first played wins
- Scout vs Scout → first played wins

---

### 4.4 Special Behaviors

#### Shapeshifter

- Must be declared as:
  - Raider OR
  - Scout

- Behaves exactly like the chosen type

#### Leviathan

- Destroys the battle
- No winner
- Does not count toward prophecy

---

## 5. Scoring

### Case 1 — Prophecy ≥ 1

- Correct:

  ```
  +20 × prophecy
  ```

- Incorrect:

  ```
  -10 × |prophecy − actual wins|
  ```

---

### Case 2 — Prophecy = 0

- Correct:

  ```
  +10 × round number
  ```

- Incorrect:

  ```
  -10 × round number
  ```

---

### Bonuses (only if prophecy is correct)

Examples:

- Capturing enemy Clan Kings
- Overlord defeating Raiders
- Oracle defeating Overlord

---

## 6. Required Project Structure

```text
game
├── Main.java
├── engine
├── model
├── units
├── enums
├── exceptions
├── cli
└── utils
```

## 7. Required Behaviors

Your engine must support the following actions:

- start the game
- start a round
- draw units from Barracks
- declare prophecy
- play a unit in a battle
- declare Shapeshifter identity
- resolve battles
- update battle leader
- track battles won
- calculate score
- detect game end
- determine winner

Your implementation must correctly handle:

- increasing draw size each round (1 → 10)
- prophecy validation
- battle-clan rules
- follow rule enforcement
- Scout delayed behavior
- Shapeshifter identity declaration
- Leviathan destruction logic
- Oracle vs Overlord exception
- correct scoring and penalties
- bonus scoring conditions

Your game must be playable in the terminal.

The CLI should display:

- current round
- player hands
- prophecy input
- battle progression
- battle results
- round summary
- full score sheet

GUI Requirements

- If the design is not immediately intuitive, include a help section or navigation menu for game instructions.
- Include visual or audio cues for each action to guide the player through the game flow.
- Utilize pop-ups for additional information without affecting the game continuation.
- Aesthetic Enhancements: The use of images, animations, and background music is optional but recommended to enhance gameplay experience.

You should test:

- invalid prophecy values
- illegal unit plays
- follow rule violations
- Leviathan behavior
- Oracle vs Overlord
- scoring correctness
- round transitions
- edge cases

### Do NOT

- put everything in one class
- mix GUI/CLI with game logic
- hardcode rules in input handling
- ignore invalid states

### DO

- keep classes focused
- use clear naming
- separate responsibilities
- use enums and exceptions properly

---

## 8. Milestones

### Milestone 1 — Functional Structure of the Game

- Submission deadline: Friday, April 10, 2026 at 23:59 CEST
- Main deliverable: skeleton and design only
- Copy `TemplateSkeleton.md`, create your own `ProjectSkeleton.md` in the repository root folder, and modify it to reflect your team's design
- You may follow the provided template closely or propose your own design, as long as responsibilities are clearly documented and your structure is logical.
- Define package structure
- Define class structure
- Define method signatures
- Clearly document responsibilities
- Create the required class files with empty bodies where appropriate; package declarations, imports, inheritance, and interface relationships may be included for structural clarity only
- Grading focus: clarity of design, package/class responsibility separation, completeness of the skeleton, and quality of documentation.

---

### Milestone 2 — Functional Game on Engine

- Submission deadline: Friday, May 15, 2026 at 23:59 CEST
- Main deliverable: engine + CLI
- Define enums and exceptions
- Implement full game logic
- Implement round flow
- Implement battle system
- Implement scoring
- Ensure game is fully playable via CLI
- Grading focus: correctness of rules, robustness of the engine, separation between game logic and interface, and CLI playability.

---

### Milestone 3 — Functional Game on GUI

- Submission deadline: Friday, June 5, 2026 at 23:59 CEST
- Main deliverable: GUI integrated with the engine
- Build a graphical interface
- Connect GUI to engine
- Display full game state
- Allow user interaction through GUI
- Show battles and score visually
- Grading focus: proper integration with the engine, usability of the interface, completeness of gameplay, and overall software quality.

---

### Bonus Optional Enhancements

- AI opponent
- save/load system
- configurable rules

---

## Final Advice

A strong solution is:

- simple
- well-structured
- readable
- logically separated

You are not graded on complexity —
you are graded on **clarity, correctness, and design quality**.
