# CLANS OF THE ECLIPSE

## ProjectSkeleton.md

Team Name: titans

---

# Package Structure

```text
game
├── Main.java
├── engine
├── model
├── units
├── enums
├── exceptions
├── cli
├── utils
├── gui
```

## `game`

**Purpose:**
Main package containing the entry point of the application (Main.java).

## `game.engine`

**Purpose:**
Contains core game logic components such as game controller, round manager, battle resolver, barracks manager, scoring manager.

## `game.model`

**Purpose:**
Contains data models and entities representing players, units, game status, and records for battles and rounds.

## `game.units`

**Purpose:**
Contains implementations of different unit types in the game, each with specific abilities and characteristics.

## `game.enums`

**Purpose:**
Contains enums used throughout the game for fixed sets of values like clans, unit types, and round phases.

## `game.exceptions`

**Purpose:**
Contains custom exception classes for handling specific error conditions in the game logic.

## `game.cli`

**Purpose:**
Contains components for the Command Line Interface implementation, including display, input handling, phase handling, and event listener.

## `game.utils`

**Purpose:**
Contains utility classes and helper functions used across different parts of the game, such as randomization, configuration, formatting, and unit factory.

## `game.gui`

**Purpose:**
Contains the JavaFX Graphical User Interface implementation for the game, including scene routing, audio control, score display, game table screens, battle screens, unit/card views, animation factories, and menu/save/settings panels.

## `game.gui.animations`

**Purpose:**
Contains JavaFX animation factories and animator helpers for battle units.

## `game.gui.battle`

**Purpose:**
Contains the battle arena, battle-destroyed transition, and battle card/unit preview components.

## `game.gui.GameTable`

**Purpose:**
Contains the main game table screen, player hand rendering, prophecy view, and table card/unit preview components.

## `game.gui.menus`

**Purpose:**
Contains the main menu, in-game menu, save/load/exit/settings dialogs, save manager, and score sheet panel.

---

# Enums

---

## Enum Name: RoundPhase

**Package:**
game.enums

**Purpose:**
Represents the different phases of a game round, controlling the flow of gameplay from prophecy declaration to battle resolution and round summary.

**Values:**

- PROPHECY
- PLAY_UNIT
- DECLARE_SHAPESHIFTER_IDENTITY
- BATTLE
- ROUND_SUMMARY
- GAME_OVER

---

## Enum Name: Clan

**Package:**
game.enums

**Purpose:**
Represents the different clans in the game.

**Values:**

- FIRE
- WATER
- EARTH
- SHADOW

---

## Enum Name: UnitType

**Package:**
game.enums

**Purpose:**
Represents the types of units.

**Values:**

- OVERLORD
- RAIDER
- ORACLE
- SCOUT
- SHADOW
- CLAN_UNIT
- CLAN_KING
- SHAPESHIFTER
- LEVIATHAN

---

# Exceptions

---

## Exception Name: BattleResolutionException

**Package:**
game.exceptions

**Extends:**
RuntimeException

**Used when:**
An error occurs during the battle resolution process, such as invalid unit type.

### Methods

| Method Name               | Parameters     | Return Type | Description              |
| ------------------------- | -------------- | ----------- | ------------------------ |
| BattleResolutionException | String message | void        | Constructor with message |

---

## Exception Name: IllegalFollowRuleException

**Package:**
game.exceptions

**Extends:**
RuntimeException

**Used when:**
A player attempts to play a unit that violates the follow rule during the PLAY_UNIT phase, such as playing a unit with incorrect type relative to the leader's played unit.

### Methods

| Method Name                | Parameters     | Return Type | Description              |
| -------------------------- | -------------- | ----------- | ------------------------ |
| IllegalFollowRuleException | String message | void        | Constructor with message |

---

## Exception Name: InvalidProphecyException

**Package:**
game.exceptions

**Extends:**
RuntimeException

**Used when:**
A player enters a prophecy value that is outside the valid range.

### Methods

| Method Name              | Parameters     | Return Type | Description              |
| ------------------------ | -------------- | ----------- | ------------------------ |
| InvalidProphecyException | String message | void        | Constructor with message |

---

## Exception Name: InvalidUnitSelectionException

**Package:**
game.exceptions

**Extends:**
RuntimeException

**Used when:**
A player attempts to select a unit that is not in their hand.

### Methods

| Method Name                   | Parameters     | Return Type | Description              |
| ----------------------------- | -------------- | ----------- | ------------------------ |
| InvalidUnitSelectionException | String message | void        | Constructor with message |

---

## Exception Name: RoundStateException

**Package:**
game.exceptions

**Extends:**
RuntimeException

**Used when:**
The game is in an invalid state for the requested operation, such as attempting to play a unit when the game is not in the PLAY_UNIT phase.

### Methods

| Method Name         | Parameters     | Return Type | Description              |
| ------------------- | -------------- | ----------- | ------------------------ |
| RoundStateException | String message | void        | Constructor with message |

---

## Exception Name: EmptyBarracksException

**Package:**
game.exceptions

**Extends:**
RuntimeException

**Used when:**
The barracks is empty and cannot provide units for drawing.

### Methods

| Method Name            | Parameters     | Return Type | Description              |
| ---------------------- | -------------- | ----------- | ------------------------ |
| EmptyBarracksException | String message | void        | Constructor with message |

---

## Exception Name: InvalidShapeshifterIdentityException

**Package:**
game.exceptions

**Extends:**
RuntimeException

**Used when:**
A player attempts to declare an invalid identity for a Shapeshifter unit.

### Methods

| Method Name                          | Parameters     | Return Type | Description              |
| ------------------------------------ | -------------- | ----------- | ------------------------ |
| InvalidShapeshifterIdentityException | String message | void        | Constructor with message |

---

## Exception Name: PathUnwriteableException

**Package:**
game.exceptions

**Extends:**
RuntimeException

**Used when:**
The save system cannot create or write to a required save/config path.

### Methods

| Method Name              | Parameters     | Return Type | Description              |
| ------------------------ | -------------- | ----------- | ------------------------ |
| PathUnwriteableException | String message | void        | Constructor with message |

---

## Exception Name: existentSaveNameException

**Package:**
game.exceptions

**Extends:**
Exception (checked)

**Used when:**
The desired save name conflicts with an existent save name.

### Methods

| Method Name               | Parameters     | Return Type | Description              |
| ------------------------- | -------------- | ----------- | ------------------------ |
| existentSaveNameException | String message | void        | Constructor with message |

---

## Exception Name: invalidFileNameOSException

**Package:**
game.exceptions

**Extends:**
Exception (checked)

**Used when:**
The desired save name isn't possible due to operating system conventions.

### Methods

| Method Name                | Parameters     | Return Type | Description              |
| -------------------------- | -------------- | ----------- | ------------------------ |
| invalidFileNameOSException | String message | void        | Constructor with message |

---

## Exception Name: invalidSaveLengthException

**Package:**
game.exceptions

**Extends:**
Exception (checked)

**Used when:**
The desired save name is too long or too short.

### Methods

| Method Name                | Parameters     | Return Type | Description              |
| -------------------------- | -------------- | ----------- | ------------------------ |
| invalidSaveLengthException | String message | void        | Constructor with message |

---

# Classes

---

# game Classes

---

## Class Name: Main

**Package:**
game

**Type:**
Class

**Description:**
Application entry point that creates the game controller and launches either the JavaFX GUI or CLI mode.

### Attributes / Fields

| Field Name | Type | Description                   |
| ---------- | ---- | ----------------------------- |
| None       | None | This class declares no fields |

### Methods

| Method Name | Parameters    | Return Type | Description                      |
| ----------- | ------------- | ----------- | -------------------------------- |
| main        | String[] args | void        | Starts the selected game surface |

---

# game.engine Classes

---

## Class Name: GameController

**Package:**
game.engine

**Type:**
Class

**Description:**
Central controller that manages game state and coordinates between different game phases by delegating to the RoundManager.

### Attributes / Fields

| Field Name   | Type               | Description                                                                        |
| ------------ | ------------------ | ---------------------------------------------------------------------------------- |
| roundManager | RoundManager       | Manages the progression of game rounds and phases                                  |
| state        | GameStatus         | Current state of the game including players, hands, prophecies, and battle results |
| players      | List&lt;Player&gt; | Players in the game                                                                |

### Methods

| Method Name                 | Parameters                                 | Return Type | Description                                                                                  |
| --------------------------- | ------------------------------------------ | ----------- | -------------------------------------------------------------------------------------------- |
| startGame                   | String... playerNames                      | GameStatus  | Initializes the game state with optional GUI-entered player names and starts the first round |
| playerNameAt                | String[] playerNames, int index            | String      | (private) Returns a trimmed player name for an index or null for the default name            |
| loadGame                    | String name                                | GameStatus  | Loads a saved game and restores players from the loaded state                                |
| enterProphecy               | int Prophecy                               | GameStatus  | Records a player's prophecy and advances game state                                          |
| playUnit                    | Unit unit                                  | GameStatus  | Processes a unit play action and advances game state                                         |
| declareShapeshifterIdentity | Shapeshifter shapeshifter, String identity | GameStatus  | Records a shapeshifter's declared identity and advances game state                           |
| battle                      | None                                       | GameStatus  | Resolves the current battle and advances game state                                          |
| startRound                  | None                                       | GameStatus  | Starts a new round and advances game state                                                   |
| getState                    | None                                       | GameStatus  | Returns the current game state                                                               |

---

## Class Name: SaveManager

**Package:**
game.engine

**Type:**
Class (all methods static)

**Description:**
Static save/load manager that writes serialized game state, score sheet data, and config snapshots into resource save folders.

### Attributes / Fields

| Field Name   | Type                          | Description                         |
| ------------ | ----------------------------- | ----------------------------------- |
| pathToSaves  | private static final String[] | Path parts for saved games folder   |
| pathToBak    | private static final String[] | Path parts for config backup folder |
| pathToConfig | private static final String[] | Path parts for config folder        |
| pathToSheet  | private static final String[] | Path parts for score sheet file     |
| configFiles  | private static final String[] | Config filenames copied with saves  |

### Methods

| Method Name         | Parameters                         | Return Type        | Access  | Description                                     |
| ------------------- | ---------------------------------- | ------------------ | ------- | ----------------------------------------------- |
| saveGame            | GameStatus status, String saveName | boolean            | public  | Saves game state, config files, and score sheet |
| checkValidSave      | String saveName                    | boolean            | public  | Checks whether a save folder has valid contents |
| deleteSave          | String saveName                    | boolean            | public  | Deletes a saved game folder                     |
| renameSave          | String oldName, String newName     | boolean            | public  | Copies a save to a new name and deletes the old |
| copy                | Path oldPath, Path newPath         | boolean            | private | Recursively copies save/config contents         |
| loadGame            | String saveName                    | GameStatus         | public  | Loads serialized game state and saved resources |
| getSaveList         | None                               | List&lt;String&gt; | public  | Returns saved game folder names                 |
| restoreConfigBackup | None                               | boolean            | public  | Restores config files from the backup folder    |
| deleteScoresheet    | None                               | boolean            | public  | Deletes the score sheet file when present       |
| getRoot             | None                               | Path               | private | Resolves the project/resource root path         |
| getSave             | Path root, String saveName         | Path               | private | Resolves an existing save path                  |
| newSave             | Path root, String saveName         | Path               | private | Creates and returns a save path                 |
| deleteAllContent    | Path p                             | boolean            | private | Recursively deletes folder contents             |
| resolveList         | Path root, String[] folders        | Path               | private | Resolves a path from path-part arrays           |
| isValidSerFile      | Path serPath                       | boolean            | private | Checks serialized stream magic/version bytes    |
| isValidFileNameOS   | String in                          | boolean            | private | Checks OS validity of a filename                |
| validateSaveName    | String in                          | boolean            | public  | Validates a save name against existing saves    |

---

## Class Name: RoundManager

**Package:**
game.engine

**Type:**
Class

**Description:**
Manages the progression of game rounds and phases, handling the transitions between PROPHECY, PLAY_UNIT, DECLARE_SHAPESHIFTER_IDENTITY, BATTLE, ROUND_SUMMARY, and GAME_OVER phases.

### Attributes / Fields

| Field Name      | Type            | Access            | Description                    |
| --------------- | --------------- | ----------------- | ------------------------------ |
| battleResolver  | BattleResolver  | (package-private) | Resolves battles between units |
| barracksManager | BarracksManager | private           | Manages the unit deck          |
| scoreFormatter  | ScoreFormatter  | private           | Formats and saves score sheet  |

### Methods

| Method Name                 | Parameters                                                   | Return Type | Access  | Description                                                            |
| --------------------------- | ------------------------------------------------------------ | ----------- | ------- | ---------------------------------------------------------------------- |
| enterProphecy               | GameStatus state, int prophecy                               | GameStatus  | public  | Handles prophecy entry phase                                           |
| playUnit                    | GameStatus state, Unit unit                                  | GameStatus  | public  | Handles unit play phase                                                |
| declareShapeshifterIdentity | GameStatus state, Shapeshifter shapeshifter, String identity | GameStatus  | public  | Handles shapeshifter identity declaration                              |
| battle                      | GameStatus state                                             | GameStatus  | public  | Handles battle resolution phase and generates score sheet at round end |
| startRound                  | GameStatus state                                             | GameStatus  | public  | Initializes and starts a new round                                     |
| getBattleCountForRound      | int roundNumber                                              | int         | private | Returns the number of battles in a round                               |
| resetShapeshifterIdentity   | Unit unit                                                    | void        | private | Clears a shapeshifter's declared identity after battle                 |
| hasDeclaredIdentity         | Shapeshifter shapeshifter                                    | boolean     | private | Checks whether a shapeshifter already has a declared identity          |

---

## Class Name: BattleResolver

**Package:**
game.engine

**Type:**
Class

**Description:**
Handles the resolution of battles between units, applying special rules for LEVIATHAN, OVERLORD, RAIDER, ORACLE, SCOUT, SHAPESHIFTER, KING, and clan units.

### Attributes / Fields

| Field Name | Type | Description                            |
| ---------- | ---- | -------------------------------------- |
| None       | N/A  | Stateless resolver; no fields declared |

### Methods (public)

| Method Name (public) | Parameters    | Return Type  | Description                                               |
| -------------------- | ------------- | ------------ | --------------------------------------------------------- |
| resolve              | Battle battle | BattleRecord | Main method that resolves a battle and returns the result |

### Private Methods

| Method Name          | Parameters                                                                   | Return Type            | Description                                                   |
| -------------------- | ---------------------------------------------------------------------------- | ---------------------- | ------------------------------------------------------------- |
| hasLeviathan         | Battle battle                                                                | boolean                | Checks if battle involves a Leviathan unit                    |
| resolveLeviathan     | Battle battle                                                                | BattleRecord           | Handles special Leviathan battle resolution (destroys battle) |
| findLowestHierarchy  | List&lt;PlayedUnit&gt; units                                                 | List&lt;PlayedUnit&gt; | Finds units with lowest battle hierarchy                      |
| resolveTie           | List&lt;PlayedUnit&gt; lowestHierarchyUnits, List&lt;PlayedUnit&gt; allUnits | Player                 | Resolves tie when multiple units have same hierarchy          |
| resolveShadow        | List&lt;PlayedUnit&gt; shadowUnits                                           | Player                 | Resolves battle between shadow clan units                     |
| resolveClanUnits     | List&lt;PlayedUnit&gt; lowestHierarchyUnits, List&lt;PlayedUnit&gt; allUnits | Player                 | Resolves battle between clan units                            |
| isOracleVsOverlord   | List&lt;PlayedUnit&gt; units                                                 | boolean                | Checks if battle is Oracle vs Overlord                        |
| isOverlordVsRaider   | List&lt;PlayedUnit&gt; units                                                 | boolean                | Checks if battle is Overlord vs Raider                        |
| getHierarchy         | Unit unit                                                                    | int                    | Gets battle hierarchy rank for a unit                         |
| getCapturedKingClans | List&lt;PlayedUnit&gt; units, Player winner                                  | List&lt;Clan&gt;       | Gets clans of captured enemy Kings                            |
| isRaider             | Unit unit                                                                    | boolean                | Checks if unit is a Raider (including shapeshifted)           |
| isBattleClanUnit     | Unit unit, Clan battleClan                                                   | boolean                | (static) Checks if unit belongs to battle clan                |
| getPlayerByType      | List&lt;PlayedUnit&gt; units, UnitType type                                  | Player                 | Gets player who played a specific unit type                   |

---

## Class Name: ScoreManager

**Package:**
game.engine

**Type:**
Class (all methods static)

**Description:**
Calculates scores for each round including base score (prophecy accuracy + wins) and bonus scores.

### Attributes / Fields

| Field Name | Type | Description                                    |
| ---------- | ---- | ---------------------------------------------- |
| None       | N/A  | Stateless score calculator; no fields declared |

### Methods

| Method Name         | Parameters                                              | Return Type | Access  | Description                                    |
| ------------------- | ------------------------------------------------------- | ----------- | ------- | ---------------------------------------------- |
| calculate           | GameStatus status                                       | void        | public  | Main method to calculate scores for a round    |
| calculateScore      | GameStatus status                                       | void        | private | Orchestrates score calculation for all players |
| calculateBaseScore  | GameStatus status, int prophecy, int wins               | int         | private | Calculates base score from prophecy and wins   |
| calculateBonusScore | GameStatus state, Player player, int prophecy, int wins | int         | private | Calculates bonus score from battle records     |
| getWinnerName       | ScoreSheet scoreSheet, List&lt;Player&gt; players       | String      | private | Returns the winner's name(s)                   |

---

## Class Name: BarracksManager

**Package:**
game.engine

**Type:**
Class

**Description:**
Manages the unit deck including shuffling, drawing, and returning units to hands.

### Attributes / Fields

| Field Name | Type             | Description   |
| ---------- | ---------------- | ------------- |
| units      | List&lt;Unit&gt; | The unit deck |

### Methods

| Method Name     | Parameters                       | Return Type      | Description                       |
| --------------- | -------------------------------- | ---------------- | --------------------------------- |
| BarracksManager | List&lt;Unit&gt; units           | void             | Constructor                       |
| shuffleUnits    | None                             | void             | Shuffles the unit deck            |
| drawUnits       | int size                         | List&lt;Unit&gt; | Draws a specified number of units |
| returnUnit      | Unit unit, List&lt;Unit&gt; hand | void             | Returns a unit to a player's hand |

---

# game.units Classes

---

## Class Name: Unit

**Package:**
game.units

**Type:**
Abstract Class

**Implements:**
Serializable

**Description:**
Base abstract class representing a unit in the game. All other unit types extend from this class.

### Attributes / Fields

| Field Name | Type     | Description           |
| ---------- | -------- | --------------------- |
| unitType   | UnitType | The type of this unit |

### Methods

| Method Name | Parameters | Return Type | Description           |
| ----------- | ---------- | ----------- | --------------------- |
| Unit        | UnitType   | void        | Constructor           |
| getUnitType | None       | UnitType    | Returns the unit type |

---

## Class Name: SpecialUnit

**Package:**
game.units

**Type:**
Class

**Description:**
Base class for special units with unique abilities (Leviathan, Oracle, Overlord, Raider, Scout, Shapeshifter). Extends Unit.

### Attributes / Fields

| Field Name | Type | Description                                    |
| ---------- | ---- | ---------------------------------------------- |
| None       | N/A  | No direct fields; inherits unit type from Unit |

### Methods

| Method Name | Parameters    | Return Type | Description |
| ----------- | ------------- | ----------- | ----------- |
| SpecialUnit | UnitType type | void        | Constructor |

---

## Class Name: ClanUnit

**Package:**
game.units

**Type:**
Class

**Description:**
Represents a numbered clan unit with a power value (1-13) belonging to a specific clan (FIRE, EARTH, WATER, SHADOW). Extends Unit.

### Attributes / Fields

| Field Name | Type | Description                        |
| ---------- | ---- | ---------------------------------- |
| clan       | Clan | The clan this unit belongs to      |
| power      | int  | The power value of the unit (1-13) |

### Methods

| Method Name | Parameters          | Return Type | Description                   |
| ----------- | ------------------- | ----------- | ----------------------------- |
| ClanUnit    | UnitType, Clan, int | void        | Constructor                   |
| getClan     | None                | Clan        | Returns the clan              |
| getPower    | None                | int         | Returns the power value       |
| toString    | None                | String      | Returns string representation |

---

## Class Name: KingUnit

**Package:**
game.units

**Type:**
Class

**Description:**
Represents the King unit of a clan. Capturing an enemy King grants bonus points. Extends Unit.

### Attributes / Fields

| Field Name | Type | Description                   |
| ---------- | ---- | ----------------------------- |
| clan       | Clan | The clan this King belongs to |

### Methods

| Method Name | Parameters          | Return Type | Description                   |
| ----------- | ------------------- | ----------- | ----------------------------- |
| KingUnit    | UnitType type, Clan | void        | Constructor initializing clan |
| getClan     | None                | Clan        | Returns the clan              |
| toString    | None                | String      | Returns string representation |

---

## Class Name: Leviathan

**Package:**
game.units

**Type:**
Class

**Description:**
Special unit with unique battle resolution rules. Extends SpecialUnit.

### Attributes / Fields

| Field Name | Type | Description                                           |
| ---------- | ---- | ----------------------------------------------------- |
| None       | N/A  | No direct fields; inherits unit type from SpecialUnit |

### Methods

| Method Name | Parameters | Return Type | Description         |
| ----------- | ---------- | ----------- | ------------------- |
| Leviathan   | None       | void        | Constructor         |
| toString    | None       | String      | Returns "LEVIATHAN" |

---

## Class Name: Oracle

**Package:**
game.units

**Type:**
Class

**Description:**
Special unit with unique battle resolution rules. Extends SpecialUnit.

### Attributes / Fields

| Field Name | Type | Description                                           |
| ---------- | ---- | ----------------------------------------------------- |
| None       | N/A  | No direct fields; inherits unit type from SpecialUnit |

### Methods

| Method Name | Parameters | Return Type | Description      |
| ----------- | ---------- | ----------- | ---------------- |
| Oracle      | None       | void        | Constructor      |
| toString    | None       | String      | Returns "ORACLE" |

---

## Class Name: Overlord

**Package:**
game.units

**Type:**
Class

**Description:**
Special unit with unique battle resolution rules. Extends SpecialUnit.

### Attributes / Fields

| Field Name | Type | Description                                           |
| ---------- | ---- | ----------------------------------------------------- |
| None       | N/A  | No direct fields; inherits unit type from SpecialUnit |

### Methods

| Method Name | Parameters | Return Type | Description        |
| ----------- | ---------- | ----------- | ------------------ |
| Overlord    | None       | void        | Constructor        |
| toString    | None       | String      | Returns "OVERLORD" |

---

## Class Name: Raider

**Package:**
game.units

**Type:**
Class

**Description:**
Special unit with unique battle resolution rules. Extends SpecialUnit.

### Attributes / Fields

| Field Name | Type | Description                                           |
| ---------- | ---- | ----------------------------------------------------- |
| None       | N/A  | No direct fields; inherits unit type from SpecialUnit |

### Methods

| Method Name | Parameters | Return Type | Description      |
| ----------- | ---------- | ----------- | ---------------- |
| Raider      | None       | void        | Constructor      |
| toString    | None       | String      | Returns "RAIDER" |

---

## Class Name: Scout

**Package:**
game.units

**Type:**
Class

**Description:**
Special unit with unique battle resolution rules. Extends SpecialUnit.

### Attributes / Fields

| Field Name | Type | Description                                           |
| ---------- | ---- | ----------------------------------------------------- |
| None       | N/A  | No direct fields; inherits unit type from SpecialUnit |

### Methods

| Method Name | Parameters | Return Type | Description     |
| ----------- | ---------- | ----------- | --------------- |
| Scout       | None       | void        | Constructor     |
| toString    | None       | String      | Returns "SCOUT" |

---

## Class Name: Shapeshifter

**Package:**
game.units

**Type:**
Class

**Description:**
Special unit that can declare an identity (RAIDER, SCOUT, or other allowed identities) to affect battle resolution. Extends SpecialUnit.

### Attributes / Fields

| Field Name       | Type   | Description                                   |
| ---------------- | ------ | --------------------------------------------- |
| declaredIdentity | String | The identity this Shapeshifter declares to be |

### Methods

| Method Name           | Parameters              | Return Type | Description                   |
| --------------------- | ----------------------- | ----------- | ----------------------------- |
| Shapeshifter          | None                    | void        | Constructor                   |
| getDeclaredIdentity   | None                    | String      | Returns the declared identity |
| setDeclaredIdentity   | String declaredIdentity | void        | Sets the declared identity    |
| clearDeclaredIdentity | None                    | void        | Clears the declared identity  |
| toString              | None                    | String      | Returns "SHAPESHIFTER"        |

---

# game.cli Classes

---

## Class Name: GameCLI

**Package:**
game.cli

**Type:**
Class

**Description:**
Main CLI interface that manages the game loop and delegates phase handling to CLIPhaseHandler.

### Attributes / Fields

| Field Name   | Type            | Description                                 |
| ------------ | --------------- | ------------------------------------------- |
| controller   | GameController  | The game controller for managing game state |
| phaseHandler | CLIPhaseHandler | Handles phase-specific CLI interactions     |

### Methods

| Method Name | Parameters                | Return Type | Description                                              |
| ----------- | ------------------------- | ----------- | -------------------------------------------------------- |
| GameCLI     | GameController controller | void        | Constructor that initializes controller and phaseHandler |
| start       | None                      | void        | Starts the CLI game loop                                 |

---

## Class Name: CLIPhaseHandler

**Package:**
game.cli

**Type:**
Class

**Description:**
Handles phase-specific logic for each game phase (PROPHECY, PLAY_UNIT, DECLARE_SHAPESHIFTER_IDENTITY, BATTLE, ROUND_SUMMARY, GAME_OVER).

### Attributes / Fields

| Field Name   | Type            | Description         |
| ------------ | --------------- | ------------------- |
| controller   | GameController  | The game controller |
| inputHandler | CLIInputHandler | Handles user input  |

### Methods

| Method Name        | Parameters                | Return Type | Description                                            |
| ------------------ | ------------------------- | ----------- | ------------------------------------------------------ |
| CLIPhaseHandler    | GameController controller | void        | Constructor                                            |
| handleBeginning    | None                      | void        | Handles initial setup and player names                 |
| handle             | None                      | void        | Dispatches to appropriate handler based on round phase |
| handleProphecy     | None                      | void        | Handles prophecy entry phase                           |
| handlePlayUnit     | None                      | void        | Handles unit play phase                                |
| handleShapeshifter | None                      | void        | Handles shapeshifter identity declaration              |
| handleBattle       | None                      | void        | Handles battle phase                                   |
| handleRoundSummary | None                      | void        | Handles round summary display                          |
| handleGameOver     | None                      | void        | Handles game over display                              |

---

## Class Name: CLIInputHandler

**Package:**
game.cli

**Type:**
Class

**Description:**
Handles all user input including validated reads for prophecy, unit selection, and player names.

### Attributes / Fields

| Field Name    | Type             | Description                              |
| ------------- | ---------------- | ---------------------------------------- |
| scanner       | Scanner          | Scanner for reading user input           |
| eventListener | CLIEventListener | Handles hot-key events                   |
| gameStatus    | GameStatus       | Current game status for hot-key features |

### Methods

| Method Name             | Parameters                                            | Return Type | Access  | Description                                     |
| ----------------------- | ----------------------------------------------------- | ----------- | ------- | ----------------------------------------------- |
| setGameStatus           | GameStatus status                                     | void        | public  | Injects game status for hot-keys                |
| waitForEnter            | None                                                  | void        | public  | Blocks until user presses ENTER                 |
| getProphecy             | int round, Player player, List&lt;Unit&gt; hand       | int         | public  | Gets validated prophecy value                   |
| getUnitSelection        | List&lt;Unit&gt; hand, Player player, Clan playedclan | Unit        | public  | Gets unit selection with follow rule validation |
| getShapeshifterIdentity | Unit shapeshifterUnit, Player player                  | String      | public  | Gets shapeshifter identity choice               |
| readLineOrHotKey        | None                                                  | String      | private | Reads line or processes hot-key                 |
| confirmExit             | None                                                  | void        | public  | Confirms exit with user                         |
| singleName              | int i, List&lt;Player&gt; players                     | void        | private | Reads single player's name                      |
| readPlayerNames         | List&lt;Player&gt; players                            | void        | public  | Reads all player names                          |
| handleHotKey            | String token                                          | int         | public  | Handles hot-key commands                        |
| showHotKeyMenu          | None                                                  | int         | public  | Shows hot-key menu and returns choice           |
| exitGame                | None                                                  | void        | private | Exits the game gracefully                       |
| isNewGame               | None                                                  | boolean     | public  | Returns whether CLI should start a new game     |
| getGameName             | List&lt;String&gt; games                              | String      | public  | Returns a selected saved game name              |

---

## Class Name: CLIDisplay

**Package:**
game.cli

**Type:**
Class (all methods static)

**Description:**
Handles all console output rendering including banners, prompts, scores, and results.

### Attributes / Fields

| Field Name     | Type                          | Description                          |
| -------------- | ----------------------------- | ------------------------------------ |
| scoreFormatter | private static ScoreFormatter | Formatter for score sheet generation |

### Methods

| Method Name           | Parameters                                                                                                           | Return Type | Access  | Description                                             |
| --------------------- | -------------------------------------------------------------------------------------------------------------------- | ----------- | ------- | ------------------------------------------------------- |
| showWelcomeBanner     | None                                                                                                                 | void        | public  | Prints game title                                       |
| showHeader            | int roundNumber, int battleNumber                                                                                    | void        | public  | Prints round/battle header                              |
| showRoundHeader       | int roundNumber                                                                                                      | void        | public  | Prints round header                                     |
| showBattleHeader      | int battleNumber                                                                                                     | void        | public  | Prints battle header                                    |
| showDivider           | None                                                                                                                 | void        | public  | Prints divider line                                     |
| clearScreen           | None                                                                                                                 | void        | public  | Clears terminal                                         |
| HideScreen            | None                                                                                                                 | void        | public  | Hides terminal output                                   |
| showHand              | List&lt;Unit&gt; units, Player player                                                                                | void        | public  | Prints player's hand                                    |
| lookAway              | Player player                                                                                                        | void        | public  | Shows look away prompt                                  |
| nextRound             | None                                                                                                                 | void        | public  | Shows next round prompt                                 |
| nextBattle            | None                                                                                                                 | void        | public  | Shows next battle prompt                                |
| beforeRoundEnd        | None                                                                                                                 | void        | public  | Shows round end prompt                                  |
| beforeGameEnd         | None                                                                                                                 | void        | public  | Shows game end prompt                                   |
| beforeSheet           | None                                                                                                                 | void        | public  | Shows score sheet prompt                                |
| showHelp              | None                                                                                                                 | void        | public  | Shows help screen                                       |
| showHotKeyBar         | None                                                                                                                 | void        | public  | Shows hot-key bar                                       |
| showHotKeyMenu        | None                                                                                                                 | void        | public  | Shows hot-key menu                                      |
| showError             | String message                                                                                                       | void        | public  | Shows error message                                     |
| showExitConfirmPrompt | None                                                                                                                 | void        | public  | Shows exit confirmation                                 |
| showGoodbye           | None                                                                                                                 | void        | public  | Shows farewell message                                  |
| showinstructions      | None                                                                                                                 | void        | public  | Shows game instructions                                 |
| arenaUnits            | List&lt;Unit&gt; playedUnits                                                                                         | void        | public  | Displays units in the arena                             |
| showGames             | List&lt;String&gt; games                                                                                             | void        | public  | Lists saved games                                       |
| showNewGamePrompt     | None                                                                                                                 | void        | public  | Shows new game prompt                                   |
| showPhase             | RoundPhase, List&lt;Player&gt;, int[], List&lt;Integer&gt;, List&lt;Integer&gt;, int, List&lt;Unit&gt;               | void        | public  | Shows current phase info                                |
| showBattleResult      | BattleRecord, int, int, List&lt;Player&gt;, List&lt;Unit&gt;                                                         | void        | public  | Shows battle result                                     |
| showRoundSummary      | List&lt;Integer&gt;, int, List&lt;Player&gt;, List&lt;List&lt;Unit&gt;&gt;, List&lt;Integer&gt;, List&lt;Integer&gt; | void        | public  | Shows round summary                                     |
| showFinalScore        | List&lt;Integer&gt; scores, List&lt;Player&gt; players                                                               | void        | public  | Shows final scores                                      |
| showScore             | GameStatus status                                                                                                    | void        | public  | Shows score sheet                                       |
| showBigDivider        | int n                                                                                                                | void        | private | Prints n equals signs as divider                        |
| maximum               | List&lt;Integer&gt; length                                                                                           | int         | private | Returns maximum value in list                           |
| scoresHeader          | List&lt;Player&gt; players, int[] scores                                                                             | String      | private | Returns the formatted scores to print in the header     |
| propheciesHeader      | List&lt;Player&gt; players, List&lt;Integer&gt; prophecy                                                             | String      | private | Returns the formatted prophecies to print in the header |
| winsHeader            | List&lt;Player&gt; players, List&lt;Integer&gt; wins                                                                 | String      | private | Returns the formatted win count to print in the header  |

---

## Class Name: CLIColor

**Package:**
game.cli

**Type:**
final Class

**Description:**
ANSI color codes and player color helpers for CLI display.

### Attributes / Fields

| Field Name     | Type     | Description                    |
| -------------- | -------- | ------------------------------ |
| RESET          | String   | Reset code                     |
| BLACK          | String   | Black ANSI color code          |
| RED            | String   | Red ANSI color code            |
| GREEN          | String   | Green ANSI color code          |
| YELLOW         | String   | Yellow ANSI color code         |
| BLUE           | String   | Blue ANSI color code           |
| MAGENTA        | String   | Magenta ANSI color code        |
| CYAN           | String   | Cyan ANSI color code           |
| WHITE          | String   | White ANSI color code          |
| BOLD           | String   | Bold ANSI style code           |
| DIM            | String   | Dim ANSI style code            |
| UNDERLINE      | String   | Underline ANSI style code      |
| BRIGHT_RED     | String   | Bright red ANSI color code     |
| BRIGHT_GREEN   | String   | Bright green ANSI color code   |
| BRIGHT_YELLOW  | String   | Bright yellow ANSI color code  |
| BRIGHT_BLUE    | String   | Bright blue ANSI color code    |
| BRIGHT_MAGENTA | String   | Bright magenta ANSI color code |
| BRIGHT_CYAN    | String   | Bright cyan ANSI color code    |
| BRIGHT_WHITE   | String   | Bright white ANSI color code   |
| PLAYER_COLORS  | String[] | Player-specific color aliases  |
| ERROR          | String   | Semantic error color alias     |
| SUCCESS        | String   | Semantic success color alias   |
| WARN           | String   | Semantic warning color alias   |
| INFO           | String   | Semantic info color alias      |
| HEADER         | String   | Semantic header color alias    |
| SUBTITLE       | String   | Semantic subtitle color alias  |
| PROMPT         | String   | Semantic prompt color alias    |
| HIGHLIGHT      | String   | Semantic highlight color alias |
| BAR            | String   | Semantic divider color alias   |
| NOTE           | String   | Semantic note color alias      |

### Methods

| Method Name | Parameters      | Return Type | Description                    |
| ----------- | --------------- | ----------- | ------------------------------ |
| (private)   | None            | void        | Private constructor            |
| forPlayer   | int playerIndex | String      | Returns color for player index |

---

## Class Name: CLIEventListener

**Package:**
game.cli

**Type:**
Class

**Description:**
Handles in-game hot-key commands (quit, help, score toggle).

### Attributes / Fields

| Field Name | Type    | Description       |
| ---------- | ------- | ----------------- |
| scanner    | Scanner | Scanner for input |

### Methods

| Method Name      | Parameters               | Return Type | Description               |
| ---------------- | ------------------------ | ----------- | ------------------------- |
| CLIEventListener | Scanner scanner          | void        | Constructor               |
| processHotKey    | String token, GameStatus | Event       | Processes hot-key command |

### Inner Enum: Event

| Value                  | Description                  |
| ---------------------- | ---------------------------- |
| NONE                   | No event triggered           |
| EXIT_REQUESTED         | User requested exit          |
| SCORE_TOGGLE_REQUESTED | User requested score display |
| INSTRUCTIONS_REQUESTED | User requested instructions  |

---

# game.model Classes

---

## Class Name: Player

**Package:**
game.model

**Type:**
Class

**Implements:**
Serializable

**Description:**
Represents a player in the game with a name and index.

### Attributes / Fields

| Field Name | Type   | Description        |
| ---------- | ------ | ------------------ |
| name       | String | The player's name  |
| idx        | int    | The player's index |

### Methods

| Method Name | Parameters           | Return Type | Description                |
| ----------- | -------------------- | ----------- | -------------------------- |
| Player      | int idx              | void        | Constructor by index       |
| Player      | String name          | void        | Constructor by name        |
| Player      | String name, int idx | void        | Constructor with both      |
| getName     | None                 | String      | Returns the player's name  |
| setName     | String name          | void        | Sets the player's name     |
| getIdx      | None                 | int         | Returns the player's index |
| setIdx      | int idx              | void        | Sets the player's index    |
| toString    | None                 | String      | Returns name               |

---

## Class Name: GameStatus

**Package:**
game.model

**Type:**
Class

**Implements:**
Serializable

**Annotations:**
@Getter @Setter @Builder(toBuilder = true) @NoArgsConstructor @AllArgsConstructor

**Description:**
Snapshot of the current game state including round number, phase, players, hands, prophecies, wins, and played units. Uses Lombok.

### Attributes / Fields

| Field Name              | Type                         | Description                             |
| ----------------------- | ---------------------------- | --------------------------------------- |
| currentClan             | Clan                         | Current clan in play                    |
| roundNumber             | int                          | Current round number                    |
| battleNumber            | int                          | Current battle number                   |
| roundPhase              | RoundPhase                   | Current phase of the round              |
| currentPlayerIdx        | int                          | Current player index                    |
| previousRoundStarterIdx | int                          | Previous round starter index            |
| players                 | List&lt;Player&gt;           | Ordered list of players                 |
| playerHands             | List&lt;List&lt;Unit&gt;&gt; | Hands of players by index               |
| playerProphecies        | List&lt;Integer&gt;          | Prophecies of players by index          |
| playerWins              | List&lt;Integer&gt;          | Wins of players by index                |
| playedUnits             | List&lt;Unit&gt;             | Played units by player index            |
| battleRecords           | List&lt;BattleRecord&gt;     | Records of all battles in current round |
| scoreSheet              | ScoreSheet                   | Score tracking for all players          |

### Methods (Lombok-generated + manually defined)

| Method Name      | Parameters | Return Type | Description            |
| ---------------- | ---------- | ----------- | ---------------------- |
| getCurrentPlayer | None       | Player      | Returns current player |

(All fields have Lombok-generated getters/setters; toBuilder(), no-args, and all-args constructors available.)

---

## Class Name: Battle

**Package:**
game.model

**Type:**
Class

**Annotations:**
@Value @Builder

**Description:**
Represents a battle between played units.

### Attributes / Fields

| Field Name  | Type                   | Description                |
| ----------- | ---------------------- | -------------------------- |
| playedUnits | List&lt;PlayedUnit&gt; | The played units in battle |

### Methods (Lombok-generated)

| Method Name    | Parameters | Return Type            | Description          |
| -------------- | ---------- | ---------------------- | -------------------- |
| getPlayedUnits | None       | List&lt;PlayedUnit&gt; | Returns played units |

---

## Class Name: PlayedUnit

**Package:**
game.model

**Type:**
Class

**Annotations:**
@Value

**Description:**
Wrapper for a unit that has been played, associated with the player who played it.

### Attributes / Fields

| Field Name | Type   | Description                     |
| ---------- | ------ | ------------------------------- |
| unit       | Unit   | The unit that was played        |
| player     | Player | The player who played this unit |

### Methods (Lombok-generated + source-declared constructor)

| Method Name | Parameters               | Return Type | Description                 |
| ----------- | ------------------------ | ----------- | --------------------------- |
| PlayedUnit  | Player player, Unit unit | void        | Source-declared constructor |
| getUnit     | None                     | Unit        | Returns the played unit     |
| getPlayer   | None                     | Player      | Returns the player          |

---

## Class Name: BattleRecord

**Package:**
game.model

**Type:**
Class

**Implements:**
Serializable

**Annotations:**
@Value @Builder

**Description:**
Record of a resolved battle including winner, destroyed status, and bonuses.

### Attributes / Fields

| Field Name             | Type             | Description                      |
| ---------------------- | ---------------- | -------------------------------- |
| winner                 | Player           | The winning player               |
| battleDestroyed        | boolean          | Whether battle was destroyed     |
| capturedEnemyKingClans | List&lt;Clan&gt; | Clans of captured Kings (if any) |
| overlordDefeatRaider   | boolean          | Whether Overlord defeated Raider |
| oracleDefeatOverlord   | boolean          | Whether Oracle defeated Overlord |

### Methods (Lombok-generated)

| Method Name               | Parameters | Return Type      | Description                              |
| ------------------------- | ---------- | ---------------- | ---------------------------------------- |
| getWinner                 | None       | Player           | Returns the winner                       |
| isBattleDestroyed         | None       | boolean          | Returns whether battle was destroyed     |
| getCapturedEnemyKingClans | None       | List&lt;Clan&gt; | Returns captured enemy King clans        |
| isOverlordDefeatRaider    | None       | boolean          | Returns whether Overlord defeated Raider |
| isOracleDefeatOverlord    | None       | boolean          | Returns whether Oracle defeated Overlord |

---

## Class Name: RoundRecord

**Package:**
game.model

**Type:**
Class

**Description:**
Record of a completed round including prophecies, wins, and battle records.

### Attributes / Fields

| Field Name        | Type                     | Description                   |
| ----------------- | ------------------------ | ----------------------------- |
| roundNumber       | int                      | The round number              |
| playerOneProphecy | int                      | Player One's prophecy         |
| playerTwoProphecy | int                      | Player Two's prophecy         |
| playerOneWins     | int                      | Player One's wins this round  |
| playerTwoWins     | int                      | Player Two's wins this round  |
| battleRecords     | List&lt;BattleRecord&gt; | All battle records this round |

### Methods

| Method Name          | Parameters                             | Return Type              | Description                   |
| -------------------- | -------------------------------------- | ------------------------ | ----------------------------- |
| getRoundNumber       | None                                   | int                      | Returns round number          |
| setRoundNumber       | int roundNumber                        | void                     | Sets round number             |
| getPlayerOneProphecy | None                                   | int                      | Returns player one's prophecy |
| setPlayerOneProphecy | int playerOneProphecy                  | void                     | Sets player one's prophecy    |
| getPlayerTwoProphecy | None                                   | int                      | Returns player two's prophecy |
| setPlayerTwoProphecy | int playerTwoProphecy                  | void                     | Sets player two's prophecy    |
| getPlayerOneWins     | None                                   | int                      | Returns player one's wins     |
| setPlayerOneWins     | int playerOneWins                      | void                     | Sets player one's wins        |
| getPlayerTwoWins     | None                                   | int                      | Returns player two's wins     |
| setPlayerTwoWins     | int playerTwoWins                      | void                     | Sets player two's wins        |
| getBattleRecords     | None                                   | List&lt;BattleRecord&gt; | Returns battle records        |
| setBattleRecords     | List&lt;BattleRecord&gt; battleRecords | void                     | Sets battle records           |

---

## Class Name: ScoreSheet

**Package:**
game.model

**Type:**
Class

**Implements:**
Serializable

**Annotations:**
@Getter @Setter @Builder(toBuilder = true) @NoArgsConstructor @AllArgsConstructor

**Description:**
Tracks the total scores for both players throughout the game.

### Attributes / Fields

| Field Name | Type        | Description                      |
| ---------- | ----------- | -------------------------------- |
| NUM_ROUNDS | int         | Number of configured game rounds |
| prophecy   | int[][]     | Prophecy per player/round        |
| wins       | int[][]     | Wins per player/round            |
| correct    | boolean[][] | Correct flag per player/round    |
| BaseScore  | int[][]     | Base score per player/round      |
| BonusScore | int[][]     | Bonus score per player/round     |
| FinalScore | int[]       | Final score per player           |
| winner     | String      | Game winner                      |

### Manually Defined Methods

| Method Name   | Parameters                            | Return Type | Access  | Description           |
| ------------- | ------------------------------------- | ----------- | ------- | --------------------- |
| getProphecy   | int round, int playerIndex            | int         | public  | Returns prophecy      |
| setProphecy   | int round, int playerIndex, int value | void        | public  | Sets prophecy         |
| getWins       | int round, int playerIndex            | int         | public  | Returns wins          |
| setWins       | int round, int playerIndex, int value | void        | public  | Sets wins             |
| isCorrect     | int round, int playerIndex            | boolean     | public  | Returns correct flag  |
| setCorrect    | int round, int playerIndex, boolean   | void        | public  | Sets correct flag     |
| getBaseScore  | int round, int playerIndex            | int         | public  | Returns base score    |
| setBaseScore  | int round, int playerIndex, int value | void        | public  | Sets base score       |
| getBonusScore | int round, int playerIndex            | int         | public  | Returns bonus score   |
| setBonusScore | int round, int playerIndex, int value | void        | public  | Sets bonus score      |
| getFinalScore | int playerIndex                       | int         | public  | Returns final score   |
| setFinalScore | int playerIndex, int value            | void        | public  | Sets final score      |
| getWinner     | None                                  | String      | public  | Returns winner        |
| setWinner     | String winner                         | void        | public  | Sets winner           |
| validateRound | int round                             | void        | private | Validates round range |

(Plus Lombok-generated getters/setters for all fields, toBuilder(), etc.)

---

# game.utils Classes

---

## Class Name: GameConfig

**Package:**
game.utils

**Type:**
Class (all methods and fields static)

**Description:**
Loads and provides access to game configuration properties.

### Attributes / Fields

| Field Name      | Type       | Description                   |
| --------------- | ---------- | ----------------------------- |
| gameProperties  | Properties | Game configuration properties |
| scoreProperties | Properties | Score/reward properties       |
| unitProperties  | Properties | Unit distribution properties  |

### Methods

| Method Name                           | Parameters                        | Return Type                | Description                                 |
| ------------------------------------- | --------------------------------- | -------------------------- | ------------------------------------------- |
| (static initializer)                  | None                              | void                       | Loads three .properties files               |
| loadProperties                        | Properties props, String filename | void                       | (private) Loads properties from config file |
| getGameName                           | None                              | String                     | Returns game name                           |
| getGameRounds                         | None                              | int                        | Returns number of game rounds               |
| getGamePlayers                        | None                              | int                        | Returns number of players                   |
| getStartingDrawCount                  | None                              | int                        | Returns starting draw count                 |
| getDrawIncrementPerRound              | None                              | int                        | Returns draw increment per round            |
| getUnitCount                          | String type                       | int                        | Returns count of a unit type                |
| getUnitCount                          | String clan, String power         | int                        | Returns count of clan power unit            |
| getUnits                              | String clanName                   | Map&lt;Integer,Integer&gt; | Returns clan units map                      |
| getBattleHierarchyRank                | String unitType                   | int                        | Returns battle hierarchy rank               |
| getDeclaredIdentitites                | None                              | String[]                   | Returns allowed shapeshifter identities     |
| getBonus                              | String key                        | int                        | Returns bonus value                         |
| getScore                              | String key                        | int                        | Returns score value                         |
| getCorrectProphecyMultiplier          | None                              | int                        | Returns correct prophecy multiplier         |
| getIncorrectProphecyPenaltyMultiplier | None                              | int                        | Returns incorrect prophecy penalty          |
| getZeroProphecyCorrectMultiplier      | None                              | int                        | Returns zero prophecy correct multiplier    |
| getZeroProphecyIncorrectMultiplier    | None                              | int                        | Returns zero prophecy incorrect multiplier  |
| isBonusRequiresCorrectProphecy        | None                              | boolean                    | Returns bonus requires correct prophecy     |
| getCaptureKingBonus                   | Clan clan                         | int                        | Returns capture king bonus                  |
| getOverlordDefeatsRaiderBonus         | None                              | int                        | Returns overlord defeats raider bonus       |
| getOracleDefeatsOverlordBonus         | None                              | int                        | Returns oracle defeats overlord bonus       |

---

## Class Name: UnitFactory

**Package:**
game.utils

**Type:**
Class (all methods static)

**Description:**
Creates and initializes all units for the game.

### Attributes / Fields

| Field Name | Type | Description                               |
| ---------- | ---- | ----------------------------------------- |
| None       | N/A  | Static factory helper; no fields declared |

### Methods

| Method Name     | Parameters                                         | Return Type      | Description                        |
| --------------- | -------------------------------------------------- | ---------------- | ---------------------------------- |
| addSpecial      | List&lt;Unit&gt; units                             | void             | (private) Adds special units       |
| addKings        | List&lt;Unit&gt; units, String clanName, Clan clan | void             | (private) Adds king units          |
| addUnits        | List&lt;Unit&gt; units, String clanName, Clan clan | void             | (private) Adds numbered clan units |
| initializeUnits | None                                               | List&lt;Unit&gt; | Creates and returns all game units |

---

## Class Name: ScoreFormatter

**Package:**
game.utils

**Type:**
Class

**Description:**
Formats score data for display and saves to file.

### Attributes / Fields

| Field Name       | Type | Description                      |
| ---------------- | ---- | -------------------------------- |
| NUM_ROUNDS       | int  | Number of configured game rounds |
| SCORE_SHEET_PATH | Path | Path to the score sheet resource |

### Methods

| Method Name           | Parameters                                                          | Return Type | Access  | Description                                |
| --------------------- | ------------------------------------------------------------------- | ----------- | ------- | ------------------------------------------ |
| generateScoreSheet    | GameStatus status                                                   | String      | public  | Generates score sheet from game status     |
| buildScoreSheetString | ScoreSheet scoreSheet, int currentRound, List&lt;Player&gt; players | String      | private | Builds score sheet string with player info |
| saveToResources       | String text                                                         | void        | private | Saves text to file                         |
| getScoreSheetPath     | None                                                                | Path        | private | Returns path to score sheet                |

---

## Class Name: Validator

**Package:**
game.utils

**Type:**
Class (all methods static)

**Description:**
Validates prophecy values, unit selections, and follow rules.

### Attributes / Fields

| Field Name | Type | Description                                  |
| ---------- | ---- | -------------------------------------------- |
| None       | N/A  | Static validation helper; no fields declared |

### Methods

| Method Name           | Parameters                                                | Return Type | Description              |
| --------------------- | --------------------------------------------------------- | ----------- | ------------------------ |
| validateProphecy      | int prophecy, List&lt;Unit&gt; hand                       | void        | Validates prophecy value |
| validateUnitSelection | int selection, List&lt;Unit&gt; hand                      | void        | Validates unit selection |
| validateFollowRule    | Clan playedClan, Unit selectedUnit, List&lt;Unit&gt; hand | void        | Validates follow rule    |

---

# game.gui Classes

---

**Scope Note:**
This GUI section is cross-referenced against the current Java source under `src/main/java/game/gui`. It lists source-declared fields and methods, and it explicitly marks Lombok-generated getters where `@Getter` is present in the source.

---

## Class Name: GameGUI

**Package:**
game.gui

**Type:**
Class extends Application

**Description:**
JavaFX application entry point. It loads shared GUI resources, creates the root scene, starts the main theme, wires the main menu and in-game menu, and handles Escape menu toggling.

### Attributes / Fields

| Field Name                | Type                        | Description                                    |
| ------------------------- | --------------------------- | ---------------------------------------------- |
| FONT_PATH                 | private static final String | Resource path for the pixel font               |
| STYLESHEET_PATH           | private static final String | Resource path for shared GUI CSS               |
| MAIN_MENU_STYLESHEET_PATH | private static final String | Resource path for main menu CSS                |
| controller                | private GameController      | Game controller used by the JavaFX application |

### Methods

| Method Name           | Parameters    | Return Type | Description                                                                |
| --------------------- | ------------- | ----------- | -------------------------------------------------------------------------- |
| start                 | Stage stage   | void        | Initializes the JavaFX stage, scene, resources, menus, and Escape handling |
| main                  | String[] args | void        | Launches the JavaFX application                                            |
| requireResourceStream | String path   | InputStream | (private) Loads a required resource stream or throws if missing            |
| requireResource       | String path   | URL         | (private) Loads a required resource URL or throws if missing               |

---

## Class Name: AudioManager

**Package:**
game.gui

**Type:**
final Class (all members static)

**Description:**
Static audio coordinator for the looping main theme, the battle-start fight bell, and the Leviathan battle-destroyed audio.

### Attributes / Fields

| Field Name                             | Type                        | Description                                                           |
| -------------------------------------- | --------------------------- | --------------------------------------------------------------------- |
| MAIN_THEME                             | private static final String | Main theme resource path                                              |
| BATTLE_START                           | private static final String | Fight bell resource path                                              |
| LEVIATHAN_DESTROYED                    | private static final String | Leviathan battle-destroyed resource path                              |
| MAIN_THEME_VOLUME                      | private static final double | Default main theme volume                                             |
| mainThemePlayer                        | private static MediaPlayer  | Looping main theme player                                             |
| leviathanDestroyedPlayer               | private static MediaPlayer  | Active Leviathan destroyed audio player                               |
| battleStartClip                        | private static AudioClip    | Cached battle-start audio clip                                        |
| resumeMainThemeAfterLeviathanAnimation | private static boolean      | Tracks whether the main theme should resume after the Leviathan audio |

### Methods

| Method Name                      | Parameters                 | Return Type | Access  | Description                                                                |
| -------------------------------- | -------------------------- | ----------- | ------- | -------------------------------------------------------------------------- |
| AudioManager                     | None                       | void        | private | Private constructor preventing instantiation                               |
| playMainTheme                    | None                       | void        | public  | Starts or resumes the looping main theme                                   |
| playBattleStart                  | None                       | void        | public  | Plays the battle-start fight bell clip                                     |
| playLeviathanBattleDestroyed     | None                       | void        | public  | Pauses the main theme if needed and plays the Leviathan destroyed audio    |
| resumeMainThemeAfterLeviathan... | None                       | void        | public  | Stops/disposes Leviathan audio and resumes the main theme when appropriate |
| disposeLeviathanBattleDestroyed  | MediaPlayer finishedPlayer | void        | private | Disposes the matching Leviathan audio player                               |

---

## Class Name: SceneManager

**Package:**
game.gui

**Type:**
Class

**Description:**
Routes the JavaFX root between the battle view, game table view, and prophecy view while retaining the shared game controller.

### Attributes / Fields

| Field Name | Type                   | Description                        |
| ---------- | ---------------------- | ---------------------------------- |
| controller | private GameController | Shared controller for GUI scenes   |
| root       | private StackPane      | Root stack pane used to swap views |

### Methods

| Method Name   | Parameters                                | Return Type    | Description                                 |
| ------------- | ----------------------------------------- | -------------- | ------------------------------------------- |
| getRoot       | None                                      | StackPane      | Returns the root stack pane                 |
| SceneManager  | GameController controller, StackPane root | void           | Stores the controller and root node         |
| openBattle    | None                                      | void           | Shows the battle view                       |
| openGameTable | None                                      | void           | Shows the game table view                   |
| openProphecy  | None                                      | void           | Shows the prophecy view                     |
| getController | None                                      | GameController | Returns the shared game controller          |
| setView       | Parent view                               | void           | (private) Replaces root content with a view |

---

## Class Name: ScoreBar

**Package:**
game.gui

**Type:**
Class extends HBox

**Description:**
Reusable horizontal score display that renders each player name, final score, and current prophecy once all players have entered their prophecies.

### Attributes / Fields

| Field Name        | Type               | Description                       |
| ----------------- | ------------------ | --------------------------------- |
| gameStatus        | private GameStatus | Source game state for score data  |
| playerScoreLabels | private Label[]    | Labels updated with player scores |

### Methods

| Method Name          | Parameters            | Return Type | Access  | Description                                                              |
| -------------------- | --------------------- | ----------- | ------- | ------------------------------------------------------------------------ |
| ScoreBar             | GameStatus gameStatus | void        | public  | Builds the score bar for the configured player count                     |
| createPlayerScore    | int playerIndex       | VBox        | private | Creates one player's name and score display                              |
| refresh              | None                  | void        | public  | Refreshes score labels from the score sheet                              |
| allPropheciesEntered | None                  | boolean     | private | Checks whether every player has entered a prophecy for the current round |

---

# game.gui.battle Classes

---

## Class Name: BattleView

**Package:**
game.gui.battle

**Type:**
Class

**Description:**
Battle arena view. It displays the battle background, creates the correct unit animators, resolves normal battles through attacks/deaths, and routes Leviathan plays directly to the battle-destroyed transition.

### Attributes / Fields

| Field Name                | Type                              | Description                                |
| ------------------------- | --------------------------------- | ------------------------------------------ |
| BATTLE_START_DELAY_MILLIS | private static final double       | Delay before starting the battle animation |
| sceneManager              | private final SceneManager        | Scene router and controller access         |
| root                      | private StackPane                 | Root battle view node                      |
| player1FightBox           | private HBox                      | Player 1 battle lane                       |
| player2FightBox           | private HBox                      | Player 2 battle lane                       |
| battleDestroyedView       | private BattleDestroyedView       | Leviathan destroyed-battle overlay         |
| player1Animator           | private UnitAnimator              | Animator for player 1's played unit        |
| player2Animator           | private UnitAnimator              | Animator for player 2's played unit        |
| battleStarted             | private boolean                   | Prevents duplicate battle animation starts |
| fireKingAnimation         | private final FireKingAnimation   | Fire king animation factory                |
| fireUnitAnimation         | private final FireUnitAnimation   | Fire unit animation factory                |
| shadowKingAnimation       | private final ShadowKingAnimation | Shadow king animation factory              |
| shadowUnitAnimation       | private final ShadowUnitAnimation | Shadow unit animation factory              |
| waterKingAnimation        | private final WaterKingAnimation  | Water king animation factory               |
| waterUnitAnimation        | private final WaterUnitAnimation  | Water unit animation factory               |
| earthKingAnimation        | private final EarthKingAnimation  | Earth king animation factory               |
| earthUnitAnimation        | private final EarthUnitAnimation  | Earth unit animation factory               |
| oracleAnimation           | private final OracleAnimation     | Oracle animation factory                   |
| overlordAnimation         | private final OverlordAnimation   | Overlord animation factory                 |
| raiderAnimation           | private final RaiderAnimation     | Raider animation factory                   |
| scoutAnimation            | private final ScoutAnimation      | Scout animation factory                    |

### Methods

| Method Name                   | Parameters                | Return Type      | Access  | Description                                                             |
| ----------------------------- | ------------------------- | ---------------- | ------- | ----------------------------------------------------------------------- |
| BattleView                    | SceneManager sceneManager | void             | public  | Constructs the battle view and initializes it                           |
| initialize                    | None                      | void             | private | Builds the battle arena layout and schedules animation start            |
| startBattleAnimation          | None                      | void             | private | Starts normal battle animation or resolves Leviathan battle destruction |
| onBattleStart                 | None                      | void             | private | Resolves the battle and starts attacker animation                       |
| resolveDestroyedBattle        | None                      | void             | private | Resolves a Leviathan-destroyed battle without normal combat animation   |
| onBattleResolved              | None                      | void             | private | Chooses losing/winning death animation behavior after battle resolution |
| playBattleDestroyedTransition | None                      | void             | private | Plays the destroyed battle overlay and returns to the game table        |
| clearArena                    | None                      | void             | private | Removes unit animator nodes from both battle lanes                      |
| resolveAnimation              | Unit unit                 | AnimationFactory | private | Returns the matching animation factory for a unit                       |
| ensureBattleAnimators         | None                      | void             | private | Creates missing player animators from the current played units          |
| hasPlayedLeviathan            | None                      | boolean          | private | Checks whether either played unit is a Leviathan                        |
| setPlayerAnimator             | int idx, Unit unit        | void             | private | Creates and places one player's unit animator                           |
| state                         | None                      | GameStatus       | private | Returns the current game state                                          |
| getRoot                       | None                      | StackPane        | public  | Returns the battle view root                                            |

---

## Class Name: BattleDestroyedView

**Package:**
game.gui.battle

**Type:**
Class

**Description:**
Overlay used when Leviathan destroys the battle. It fades in warning text, the destroyed arena image, and the final destroyed-battle message.

### Attributes / Fields

| Field Name          | Type                    | Description                      |
| ------------------- | ----------------------- | -------------------------------- |
| root                | private final StackPane | Root overlay node                |
| destroyedBackground | private final ImageView | Destroyed arena background image |
| text1               | private final Label     | First warning label              |
| text2               | private final Label     | Second warning label             |
| message             | private final Label     | Final destroyed-battle label     |

### Methods

| Method Name    | Parameters          | Return Type | Access  | Description                                                     |
| -------------- | ------------------- | ----------- | ------- | --------------------------------------------------------------- |
| (private) show | None                | void        | private | Shows and resets overlay opacity state                          |
| play           | Runnable onFinished | void        | public  | Plays the destroyed-battle fade sequence and calls the callback |
| getRoot        | None                | StackPane   | public  | Returns the overlay root                                        |
| show           | Node node           | void        | private | Makes a node visible and managed                                |
| hide           | Node node           | void        | private | Makes a node invisible and unmanaged                            |

---

# game.gui.animations Classes

---

## Class Name: AnimationFactory

**Package:**
game.gui.animations

**Type:**
Interface

**Description:**
Factory contract for creating a battle `UnitAnimator` for a specific unit sprite set.

### Methods

| Method Name | Parameters                                  | Return Type  | Description                                        |
| ----------- | ------------------------------------------- | ------------ | -------------------------------------------------- |
| create      | HBox sourceBox, boolean mirrored, Unit unit | UnitAnimator | Creates an animator for the supplied unit and side |

---

## Class Name: UnitAnimator

**Package:**
game.gui.animations

**Type:**
Class

**Description:**
Controls battle unit visuals by swapping run, idle, attack, and death images and by animating attack movement and death timing.

### Attributes / Fields

| Field Name      | Type                        | Description                                       |
| --------------- | --------------------------- | ------------------------------------------------- |
| SLIDE_DURATION  | private static final double | Duration for attack slide movement                |
| ATTACK_DURATION | private static final double | Duration for the attack image hold                |
| DEATH_DURATION  | private static final double | Duration for the death image hold                 |
| view            | private final ImageView     | Image view used for the unit sprite               |
| node            | private Node                | Rendered node, possibly wrapped with a rank label |
| sourceBox       | private final HBox          | Battle lane used for movement calculations        |
| mirrored        | private final boolean       | Whether the animator faces the opposite direction |
| run             | private final Image         | Run animation image                               |
| idle            | private final Image         | Idle animation image                              |
| attack          | private final Image         | Attack animation image                            |
| death           | private final Image         | Death animation image                             |
| dead            | private boolean             | Tracks whether the unit has died                  |

### Methods

| Method Name  | Parameters                                                                                                    | Return Type | Access  | Description                                                             |
| ------------ | ------------------------------------------------------------------------------------------------------------- | ----------- | ------- | ----------------------------------------------------------------------- |
| UnitAnimator | ImageView view, HBox sourceBox, boolean mirrored, Image run, Image idle, Image attack, Image death, Unit unit | void        | public  | Creates an animator and applies the display label                       |
| playAttack   | Runnable onFinished                                                                                           | void        | public  | Plays run, attack, and return-to-idle movement, then calls the callback |
| playDeath    | Runnable onFinished                                                                                           | void        | public  | Switches to the death image, waits, and calls the callback              |
| getNode      | None                                                                                                          | Node        | public  | Returns the node rendered in the battle lane                            |
| applyLabel   | String label                                                                                                  | void        | private | Wraps the sprite with a rank label                                      |
| displayLabel | Unit unit                                                                                                     | String      | private | Builds the visible unit label, including shapeshifter identity          |

---

## Class Name: EarthKingAnimation

**Package:**
game.gui.animations

**Type:**
Class implements AnimationFactory

**Description:**
Creates battle animators for Earth king sprites.

### Attributes / Fields

| Field Name | Type                        | Description                            |
| ---------- | --------------------------- | -------------------------------------- |
| BASE       | private static final String | Resource directory for Earth king GIFs |

### Methods

| Method Name | Parameters                                  | Return Type  | Description                                                                |
| ----------- | ------------------------------------------- | ------------ | -------------------------------------------------------------------------- |
| create      | HBox sourceBox, boolean mirrored, Unit unit | UnitAnimator | Loads Earth king idle/run/attack/death images and creates a `UnitAnimator` |
| load        | String path                                 | Image        | (private) Loads an image resource                                          |

---

## Class Name: EarthUnitAnimation

**Package:**
game.gui.animations

**Type:**
Class implements AnimationFactory

**Description:**
Creates battle animators for Earth unit sprites.

### Attributes / Fields

| Field Name | Type                        | Description                            |
| ---------- | --------------------------- | -------------------------------------- |
| BASE       | private static final String | Resource directory for Earth unit GIFs |

### Methods

| Method Name | Parameters                                  | Return Type  | Description                                                                |
| ----------- | ------------------------------------------- | ------------ | -------------------------------------------------------------------------- |
| create      | HBox sourceBox, boolean mirrored, Unit unit | UnitAnimator | Loads Earth unit idle/run/attack/death images and creates a `UnitAnimator` |
| load        | String path                                 | Image        | (private) Loads an image resource                                          |

---

## Class Name: FireKingAnimation

**Package:**
game.gui.animations

**Type:**
Class implements AnimationFactory

**Description:**
Creates battle animators for Fire king sprites.

### Attributes / Fields

| Field Name | Type                        | Description                           |
| ---------- | --------------------------- | ------------------------------------- |
| BASE       | private static final String | Resource directory for Fire king GIFs |

### Methods

| Method Name | Parameters                                  | Return Type  | Description                                                               |
| ----------- | ------------------------------------------- | ------------ | ------------------------------------------------------------------------- |
| create      | HBox sourceBox, boolean mirrored, Unit unit | UnitAnimator | Loads Fire king idle/run/attack/death images and creates a `UnitAnimator` |
| load        | String path                                 | Image        | (private) Loads an image resource                                         |

---

## Class Name: FireUnitAnimation

**Package:**
game.gui.animations

**Type:**
Class implements AnimationFactory

**Description:**
Creates battle animators for Fire unit sprites.

### Attributes / Fields

| Field Name | Type                        | Description                           |
| ---------- | --------------------------- | ------------------------------------- |
| BASE       | private static final String | Resource directory for Fire unit GIFs |

### Methods

| Method Name | Parameters                                  | Return Type  | Description                                                               |
| ----------- | ------------------------------------------- | ------------ | ------------------------------------------------------------------------- |
| create      | HBox sourceBox, boolean mirrored, Unit unit | UnitAnimator | Loads Fire unit idle/run/attack/death images and creates a `UnitAnimator` |
| load        | String path                                 | Image        | (private) Loads an image resource                                         |

---

## Class Name: OracleAnimation

**Package:**
game.gui.animations

**Type:**
Class implements AnimationFactory

**Description:**
Creates battle animators for Oracle sprites.

### Attributes / Fields

| Field Name | Type                        | Description                        |
| ---------- | --------------------------- | ---------------------------------- |
| BASE       | private static final String | Resource directory for Oracle GIFs |

### Methods

| Method Name | Parameters                                  | Return Type  | Description                                                            |
| ----------- | ------------------------------------------- | ------------ | ---------------------------------------------------------------------- |
| create      | HBox sourceBox, boolean mirrored, Unit unit | UnitAnimator | Loads Oracle idle/run/attack/death images and creates a `UnitAnimator` |
| load        | String path                                 | Image        | (private) Loads an image resource                                      |

---

## Class Name: OverlordAnimation

**Package:**
game.gui.animations

**Type:**
Class implements AnimationFactory

**Description:**
Creates battle animators for Overlord sprites.

### Attributes / Fields

| Field Name | Type                        | Description                          |
| ---------- | --------------------------- | ------------------------------------ |
| BASE       | private static final String | Resource directory for Overlord GIFs |

### Methods

| Method Name | Parameters                                  | Return Type  | Description                                                              |
| ----------- | ------------------------------------------- | ------------ | ------------------------------------------------------------------------ |
| create      | HBox sourceBox, boolean mirrored, Unit unit | UnitAnimator | Loads Overlord idle/run/attack/death images and creates a `UnitAnimator` |
| load        | String path                                 | Image        | (private) Loads an image resource                                        |

---

## Class Name: RaiderAnimation

**Package:**
game.gui.animations

**Type:**
Class implements AnimationFactory

**Description:**
Creates battle animators for Raider sprites.

### Attributes / Fields

| Field Name | Type                        | Description                        |
| ---------- | --------------------------- | ---------------------------------- |
| BASE       | private static final String | Resource directory for Raider GIFs |

### Methods

| Method Name | Parameters                                  | Return Type  | Description                                                            |
| ----------- | ------------------------------------------- | ------------ | ---------------------------------------------------------------------- |
| create      | HBox sourceBox, boolean mirrored, Unit unit | UnitAnimator | Loads Raider idle/run/attack/death images and creates a `UnitAnimator` |
| load        | String path                                 | Image        | (private) Loads an image resource                                      |

---

## Class Name: ScoutAnimation

**Package:**
game.gui.animations

**Type:**
Class implements AnimationFactory

**Description:**
Creates battle animators for Scout sprites.

### Attributes / Fields

| Field Name | Type                        | Description                       |
| ---------- | --------------------------- | --------------------------------- |
| BASE       | private static final String | Resource directory for Scout GIFs |

### Methods

| Method Name | Parameters                                  | Return Type  | Description                                                           |
| ----------- | ------------------------------------------- | ------------ | --------------------------------------------------------------------- |
| create      | HBox sourceBox, boolean mirrored, Unit unit | UnitAnimator | Loads Scout idle/run/attack/death images and creates a `UnitAnimator` |
| load        | String path                                 | Image        | (private) Loads an image resource                                     |

---

## Class Name: ShadowKingAnimation

**Package:**
game.gui.animations

**Type:**
Class implements AnimationFactory

**Description:**
Creates battle animators for Shadow king sprites.

### Attributes / Fields

| Field Name | Type                        | Description                             |
| ---------- | --------------------------- | --------------------------------------- |
| BASE       | private static final String | Resource directory for Shadow king GIFs |

### Methods

| Method Name | Parameters                                  | Return Type  | Description                                                                 |
| ----------- | ------------------------------------------- | ------------ | --------------------------------------------------------------------------- |
| create      | HBox sourceBox, boolean mirrored, Unit unit | UnitAnimator | Loads Shadow king idle/run/attack/death images and creates a `UnitAnimator` |
| load        | String path                                 | Image        | (private) Loads an image resource                                           |

---

## Class Name: ShadowUnitAnimation

**Package:**
game.gui.animations

**Type:**
Class implements AnimationFactory

**Description:**
Creates battle animators for Shadow unit sprites.

### Attributes / Fields

| Field Name | Type                        | Description                             |
| ---------- | --------------------------- | --------------------------------------- |
| BASE       | private static final String | Resource directory for Shadow unit GIFs |

### Methods

| Method Name | Parameters                                  | Return Type  | Description                                                                 |
| ----------- | ------------------------------------------- | ------------ | --------------------------------------------------------------------------- |
| create      | HBox sourceBox, boolean mirrored, Unit unit | UnitAnimator | Loads Shadow unit idle/run/attack/death images and creates a `UnitAnimator` |
| load        | String path                                 | Image        | (private) Loads an image resource                                           |

---

## Class Name: WaterKingAnimation

**Package:**
game.gui.animations

**Type:**
Class implements AnimationFactory

**Description:**
Creates battle animators for Water king sprites.

### Attributes / Fields

| Field Name | Type                        | Description                            |
| ---------- | --------------------------- | -------------------------------------- |
| BASE       | private static final String | Resource directory for Water king GIFs |

### Methods

| Method Name | Parameters                                  | Return Type  | Description                                                                |
| ----------- | ------------------------------------------- | ------------ | -------------------------------------------------------------------------- |
| create      | HBox sourceBox, boolean mirrored, Unit unit | UnitAnimator | Loads Water king idle/run/attack/death images and creates a `UnitAnimator` |
| load        | String path                                 | Image        | (private) Loads an image resource                                          |

---

## Class Name: WaterUnitAnimation

**Package:**
game.gui.animations

**Type:**
Class implements AnimationFactory

**Description:**
Creates battle animators for Water unit sprites.

### Attributes / Fields

| Field Name | Type                        | Description                            |
| ---------- | --------------------------- | -------------------------------------- |
| BASE       | private static final String | Resource directory for Water unit GIFs |

### Methods

| Method Name | Parameters                                  | Return Type  | Description                                                                |
| ----------- | ------------------------------------------- | ------------ | -------------------------------------------------------------------------- |
| create      | HBox sourceBox, boolean mirrored, Unit unit | UnitAnimator | Loads Water unit idle/run/attack/death images and creates a `UnitAnimator` |
| load        | String path                                 | Image        | (private) Loads an image resource                                          |

---

# game.gui.GameTable Classes

---

## Class Name: GameTableView

**Package:**
game.gui.GameTable

**Type:**
Class

**Description:**
Main game table view. It renders the tavern background, score header, played cards, prophecy controls, player hand, card reveal behavior, play-card animation, and transition into battle or Leviathan destruction.

### Attributes / Fields

| Field Name                        | Type                         | Description                                          |
| --------------------------------- | ---------------------------- | ---------------------------------------------------- |
| PLAY_CARD_DURATION_MILLIS         | private static final double  | Duration of the played-card movement animation       |
| BATTLE_CARD_SLIDE_DURATION_MILLIS | private static final double  | Duration of the battle card slide transition         |
| DEFAULT_TABLE_PADDING             | private static final Insets  | Padding when no played cards are shown               |
| PLAYED_TABLE_PADDING              | private static final Insets  | Padding when played cards are shown                  |
| DEFAULT_PROMPT_PADDING            | private static final Insets  | Prompt padding when no played cards are shown        |
| PLAYED_PROMPT_PADDING             | private static final Insets  | Prompt padding when played cards are shown           |
| sceneManager                      | private final SceneManager   | Scene router and controller access                   |
| controller                        | private final GameController | Game controller used by table actions                |
| backgroundImagePath               | private final String         | Game table background image resource                 |
| viewRoot                          | private StackPane            | Root stack for the table view                        |
| root                              | private BorderPane           | Main layout pane                                     |
| playerOneScoreLabel               | private Label                | Player 1 score label                                 |
| playerTwoScoreLabel               | private Label                | Player 2 score label                                 |
| roundLabel                        | private Label                | Round number label                                   |
| battleLabel                       | private Label                | Battle number label                                  |
| actionTitle                       | private Label                | Current action prompt                                |
| errorLabel                        | private Label                | Current error text                                   |
| battleResultLabel                 | private Label                | Battle or final summary text                         |
| promptPane                        | private VBox                 | Central action area                                  |
| bottomPane                        | private VBox                 | Bottom reveal/hand area                              |
| handRow                           | private HBox                 | Current player's hand row                            |
| identityRow                       | private HBox                 | Shapeshifter identity option row                     |
| prophecyRow                       | private HBox                 | Prophecy option row                                  |
| tablePlayedCardsRow               | private HBox                 | Played cards on the table                            |
| handView                          | private HandView             | Current player's hand renderer                       |
| identityView                      | private HandView             | Shapeshifter identity card renderer                  |
| primaryButton                     | private Button               | Main action button for the current phase             |
| revealHandButton                  | private Button               | Button that reveals the current hand                 |
| selectedProphecy                  | private Integer              | Currently selected prophecy value                    |
| battleTransitionPlaying           | private boolean              | Prevents duplicate battle transitions                |
| lastDealtAnimationRound           | private int                  | Tracks the round that last played the deal animation |

### Methods

| Method Name                     | Parameters                                                               | Return Type      | Access  | Description                                                                    |
| ------------------------------- | ------------------------------------------------------------------------ | ---------------- | ------- | ------------------------------------------------------------------------------ |
| GameTableView                   | SceneManager sceneManager                                                | void             | public  | Creates the game table with the default background                             |
| GameTableView                   | SceneManager sceneManager, String backgroundImagePath                    | void             | public  | Creates the game table with a supplied background                              |
| initialize                      | None                                                                     | void             | private | Builds and wires the game table layout                                         |
| configureScoreLabel             | Label scoreLabel                                                         | void             | private | Sizes and centers one scoreboard label                                         |
| applyBackground                 | None                                                                     | void             | private | Applies the table background image and sizing                                  |
| refresh                         | None                                                                     | void             | private | Renders the table for the current phase and state                              |
| renderTablePlayedCards          | GameStatus status                                                        | void             | private | Renders cards already played to the table                                      |
| applyPlayedCardLayout           | boolean showPlayedCards                                                  | void             | private | Adjusts table spacing and padding for played-card layouts                      |
| populatePlayedCardsRow          | HBox row, GameStatus status, String cardStyleClass                       | List&lt;Node&gt; | private | Adds played-card nodes to a row and returns them                               |
| createPlayedCardNode            | Unit playedUnit, int playerIndex, int playerCount, String cardStyleClass | Node             | private | Builds one played-card node with side mirroring when needed                    |
| isRightSideCard                 | int playerIndex, int playerCount                                         | boolean          | private | Returns whether a card belongs on the right side                               |
| hasPlayedUnits                  | GameStatus status                                                        | boolean          | private | Checks whether any player has a played unit                                    |
| playBattleTransition            | None                                                                     | void             | private | Animates the transition into battle or immediately opens Leviathan destruction |
| hasPlayedLeviathan              | GameStatus status                                                        | boolean          | private | Checks whether the table contains a played Leviathan                           |
| createBattleDimmer              | None                                                                     | Region           | private | Creates the black fade overlay for battle transition                           |
| createBattleBackgroundView      | StackPane container                                                      | ImageView        | private | Creates the battle background image for the transition                         |
| coverImageToContainer           | ImageView imageView, Image image, StackPane container                    | void             | private | Sizes a background image to fill its container without stretching              |
| configureAction                 | GameStatus status                                                        | void             | private | Configures current phase prompts and buttons                                   |
| shouldPlayRoundDealAnimation    | GameStatus status                                                        | boolean          | private | Decides whether to animate dealing at the start of the round                   |
| revealScope                     | GameStatus status, RoundPhase phase                                      | String           | private | Builds the reveal cache scope for a phase                                      |
| handlePrimaryAction             | None                                                                     | void             | private | Runs the main button action for the current phase                              |
| battleSummaryText               | GameStatus status                                                        | String           | private | Builds battle summary text                                                     |
| finalSummaryText                | GameStatus status                                                        | String           | private | Builds final game summary text                                                 |
| renderProphecyButtons           | GameStatus status                                                        | void             | private | Renders prophecy selection buttons                                             |
| selectProphecy                  | int prophecy                                                             | void             | private | Stores and highlights the selected prophecy                                    |
| confirmSelectedProphecy         | GameStatus status                                                        | boolean          | private | Submits the selected prophecy to the controller                                |
| playSelectedUnit                | GameStatus status                                                        | boolean          | private | Plays the selected unit, including animation                                   |
| playSelectedCardAnimation       | Node cardNode, Runnable onFinished                                       | void             | private | Animates a selected card toward the play area                                  |
| playCardTravelY                 | Node cardNode                                                            | double           | private | Calculates selected-card travel distance                                       |
| fallbackPlayCardTravelY         | None                                                                     | double           | private | Calculates fallback card travel distance                                       |
| resetAnimatedCard               | Node cardNode                                                            | void             | private | Resets card transform and opacity after animation                              |
| prepareShapeshifterForPlay      | Shapeshifter shapeshifter, GameStatus status                             | void             | private | Handles shapeshifter identity declaration before play                          |
| revealHand                      | None                                                                     | void             | private | Reveals the current hand                                                       |
| declareShapeshifter             | GameStatus status                                                        | void             | private | Declares shapeshifter identity from the selected identity card                 |
| handleHandSelection             | Unit selectedUnit                                                        | void             | private | Updates errors and controls when a hand card is selected                       |
| showShapeshifterIdentityPrompt  | GameStatus status                                                        | void             | private | Shows shapeshifter identity choices                                            |
| hideShapeshifterIdentityPrompt  | GameStatus status                                                        | void             | private | Hides shapeshifter identity choices                                            |
| showShapeshifterIdentityOptions | None                                                                     | void             | private | Renders Raider and Scout identity option cards                                 |
| currentHand                     | GameStatus status                                                        | List&lt;Unit&gt; | private | Returns the current player's hand                                              |
| playedUnitAt                    | GameStatus status, int playerIndex                                       | Unit             | private | Returns a played unit by player index                                          |
| playerScoreText                 | GameStatus status, int playerIndex                                       | String           | private | Builds one player's score text                                                 |
| allPropheciesEntered            | GameStatus status                                                        | boolean          | private | Checks whether every player has entered a prophecy for the current round       |
| playerName                      | Player player                                                            | String           | private | Returns a player's display name                                                |
| setVisible                      | Node node, boolean visible                                               | void             | private | Sets node visible and managed flags together                                   |
| showError                       | String message                                                           | void             | private | Displays an error message                                                      |
| clearError                      | None                                                                     | void             | private | Clears the error message                                                       |
| getRoot                         | None                                                                     | StackPane        | public  | Returns the game table root                                                    |

---

## Class Name: HandView

**Package:**
game.gui.GameTable

**Type:**
Class

**Description:**
Renders a row of hand cards, hidden cards, reveal state, selection state, and one-at-a-time deal animation whose timing changes based on card count.

### Attributes / Fields

| Field Name                                  | Type                         | Description                                |
| ------------------------------------------- | ---------------------------- | ------------------------------------------ |
| DEAL_START_OFFSET_Y                         | private static final double  | Vertical starting offset for dealt cards   |
| DEAL_GAP_MILLIS                             | private static final double  | Base delay between dealt cards             |
| DEAL_MIN_GAP_MILLIS                         | private static final double  | Minimum delay between dealt cards          |
| DEAL_GAP_SPEEDUP_PER_EXTRA_CARD_MILLIS      | private static final double  | Gap reduction per extra card               |
| DEAL_DURATION_MILLIS                        | private static final double  | Base duration for one card deal            |
| DEAL_MIN_DURATION_MILLIS                    | private static final double  | Minimum duration for one card deal         |
| DEAL_DURATION_SPEEDUP_PER_EXTRA_CARD_MILLIS | private static final double  | Duration reduction per extra card          |
| root                                        | private HBox                 | Hand row container                         |
| cardBackResource                            | private String               | Resource used for card backs               |
| selectedCard                                | private UnitView             | Currently selected card view               |
| currentHand                                 | private List&lt;Unit&gt;     | Currently rendered hand                    |
| currentSelectable                           | private boolean              | Whether rendered hand can be selected      |
| revealed                                    | private boolean              | Whether current hand is visible            |
| selectionListener                           | private Consumer&lt;Unit&gt; | Callback for selection changes             |
| dealAnimationRequested                      | private boolean              | Whether next render should animate dealing |
| revealedHandKeys                            | private Set&lt;String&gt;    | Cache of revealed hand keys                |
| revealScope                                 | private String               | Scope used for reveal cache keys           |

### Methods

| Method Name            | Parameters                                                                             | Return Type | Access  | Description                                             |
| ---------------------- | -------------------------------------------------------------------------------------- | ----------- | ------- | ------------------------------------------------------- |
| HandView               | HBox root                                                                              | void        | public  | Creates a hand view using the default card back         |
| HandView               | HBox root, String cardBackResource                                                     | void        | public  | Creates a hand view using a supplied card back          |
| show                   | List&lt;Unit&gt; hand                                                                  | void        | public  | Shows a selectable face-up hand                         |
| show                   | List&lt;Unit&gt; hand, boolean selectable                                              | void        | public  | Shows a face-up hand with selectable control            |
| showHidden             | List&lt;Unit&gt; hand, boolean selectable                                              | void        | public  | Shows a hidden hand                                     |
| showHidden             | List&lt;Unit&gt; hand, boolean selectable, String revealScope                          | void        | public  | Shows a hidden hand with reveal scope                   |
| reveal                 | None                                                                                   | void        | public  | Reveals the current hand and remembers it               |
| isRevealed             | None                                                                                   | boolean     | public  | Returns whether the current hand is revealed            |
| setSelectionListener   | Consumer&lt;Unit&gt; selectionListener                                                 | void        | public  | Stores the selection callback                           |
| requestDealAnimation   | None                                                                                   | void        | public  | Requests deal animation on the next hand render         |
| show                   | List&lt;Unit&gt; hand, boolean selectable, boolean revealCards, boolean rememberReveal | void        | private | Core render method for face-up and face-down hands      |
| hide                   | None                                                                                   | void        | public  | Hides the hand row                                      |
| clear                  | None                                                                                   | void        | public  | Clears rendered cards and selection state               |
| getSelectedUnit        | None                                                                                   | Unit        | public  | Returns the selected unit                               |
| getSelectedCardNode    | None                                                                                   | Node        | public  | Returns the selected card node                          |
| select                 | UnitView card                                                                          | void        | private | Selects or deselects a card                             |
| notifySelectionChanged | Unit selectedUnit                                                                      | void        | private | Calls the selection listener                            |
| handKey                | List&lt;Unit&gt; hand                                                                  | String      | private | Builds a stable hand key                                |
| revealKey              | List&lt;Unit&gt; hand                                                                  | String      | private | Builds a scoped reveal key                              |
| prepareDealStart       | Node cardNode, int cardIndex, int cardCount                                            | void        | private | Sets the initial transform and opacity for a dealt card |
| dealStartOffsetX       | None                                                                                   | double      | private | Calculates horizontal deal start offset                 |
| playDealAnimation      | List&lt;Node&gt; cardNodes                                                             | void        | private | Plays the sequential deal animation                     |

---

## Class Name: ProphecyView

**Package:**
game.gui.GameTable

**Type:**
Class

**Description:**
Legacy prophecy input panel that can show a prompt, accept a prophecy number, validate it through the controller, and run a confirmation callback.

### Attributes / Fields

| Field Name    | Type                   | Description                            |
| ------------- | ---------------------- | -------------------------------------- |
| root          | private VBox           | Root prophecy prompt                   |
| prophecyField | private TextField      | Text input for prophecy value          |
| prophecyLabel | private Label          | Prompt label                           |
| errorLabel    | private Label          | Error message label                    |
| confirm       | private Button         | Confirm button                         |
| controller    | private GameController | Controller used to enter prophecy      |
| onConfirmed   | private Runnable       | Callback after successful confirmation |

### Methods

| Method Name  | Parameters                          | Return Type | Access  | Description                                    |
| ------------ | ----------------------------------- | ----------- | ------- | ---------------------------------------------- |
| ProphecyView | SceneManager sceneManager           | void        | public  | Creates the prophecy view from a scene manager |
| ProphecyView | GameController controller           | void        | public  | Creates the prophecy view from a controller    |
| initialize   | None                                | void        | private | Builds the hidden prophecy UI                  |
| show         | String prompt, Runnable onConfirmed | void        | public  | Shows a prophecy prompt                        |
| confirm      | None                                | void        | private | Parses and submits the prophecy                |
| getRoot      | None                                | VBox        | public  | Returns the root prompt                        |
| show         | Node node                           | void        | private | Makes a node visible and managed               |
| hide         | Node node                           | void        | private | Makes a node invisible and unmanaged           |

---

## Class Name: UnitView (game.gui.GameTable)

**Package:**
game.gui.GameTable

**Type:**
Class with Lombok @Getter

**Description:**
Game-table card view. It renders face-up and face-down cards, mirrored previews for right-side played cards, Leviathan GIF preview clipping, adaptive card-name sizing, and the hover card-info popup.

### Attributes / Fields

| Field Name                     | Type                        | Description                            |
| ------------------------------ | --------------------------- | -------------------------------------- |
| PLAYER_CARD_BACK_RESOURCE      | public static final String  | Default player card-back resource      |
| CARD_WIDTH                     | private static final double | Table card width                       |
| CARD_HEIGHT                    | private static final double | Table card height                      |
| CARD_NAME_MAX_WIDTH            | private static final double | Maximum card label width               |
| CARD_NAME_MIN_FONT_SIZE        | private static final double | Minimum card label font size           |
| PREVIEW_MAX_WIDTH              | private static final double | Maximum normal preview width           |
| PREVIEW_MAX_HEIGHT             | private static final double | Maximum normal preview height          |
| LEVIATHAN_PREVIEW_FRAME_HEIGHT | private static final double | Visible Leviathan preview frame height |
| LEVIATHAN_PREVIEW_IMAGE_WIDTH  | private static final double | Leviathan preview image width          |
| CARD_INFO_POPUP_WIDTH          | private static final double | Card info popup width                  |
| CARD_INFO_POPUP_HEIGHT         | private static final double | Card info popup height                 |
| root                           | private StackPane           | Card root node                         |
| node                           | private Node                | Rendered card node                     |
| unit                           | private Unit                | Unit represented by this card          |

### Methods

| Method Name                | Parameters                                                                  | Return Type | Access  | Description                                                         |
| -------------------------- | --------------------------------------------------------------------------- | ----------- | ------- | ------------------------------------------------------------------- |
| UnitView                   | Unit unit                                                                   | void        | public  | Creates a face-up table card                                        |
| UnitView                   | Unit unit, boolean faceDown                                                 | void        | public  | Creates a table card with optional face-down state                  |
| UnitView                   | Unit unit, boolean faceDown, String cardBackResource                        | void        | public  | Creates a card with a supplied card back                            |
| UnitView                   | Unit unit, boolean faceDown, String cardBackResource, boolean mirrorPreview | void        | public  | Creates a card with optional mirrored preview                       |
| addInfoButton              | None                                                                        | void        | private | Adds the hover info button to face-up cards                         |
| createCardBackPreview      | String cardBackResource                                                     | Node        | private | Creates the card-back image or fallback placeholder                 |
| setCardSize                | StackPane card                                                              | void        | private | Applies fixed card sizing                                           |
| fitNameWhenShown           | Label label, double maxWidth, double minFontSize                            | void        | private | Schedules label shrinking after scene attachment                    |
| shrinkLabelToFit           | Label label, double maxWidth, double minFontSize                            | void        | private | Shrinks label text until it fits                                    |
| requireResource            | String path                                                                 | URL         | private | Loads a required resource URL or throws                             |
| createPreview              | Unit unit                                                                   | Node        | private | Creates a normal or Leviathan preview node                          |
| createLeviathanPreview     | None                                                                        | Node        | private | Creates the clipped Leviathan GIF preview                           |
| createImagePreview         | String path                                                                 | ImageView   | private | Creates an image preview from a resource path                       |
| imageDirectory             | Unit unit                                                                   | String      | private | Maps a unit to its image directory                                  |
| imagePath                  | Unit unit                                                                   | String      | private | Builds the table card image resource path                           |
| shapeshifterImageDirectory | Shapeshifter shapeshifter                                                   | String      | private | Chooses the shapeshifter image directory based on declared identity |
| displayLabel               | Unit unit                                                                   | String      | private | Builds the table card label text                                    |
| showCardInfoDialog         | None                                                                        | void        | private | Opens the card info popup                                           |
| createCardInfoPopup        | Popup popup                                                                 | StackPane   | private | Builds the borderless info popup frame                              |
| createCardInfoContent      | None                                                                        | VBox        | private | Builds the scrollable card info content                             |
| infoSection                | String titleText, String bodyText                                           | VBox        | private | Builds one titled info section                                      |
| infoSubtitle               | None                                                                        | String      | private | Returns unit type/power subtitle text                               |
| descriptionText            | None                                                                        | String      | private | Returns card description text                                       |
| beatsText                  | None                                                                        | String      | private | Returns matchup text                                                |
| timingText                 | None                                                                        | String      | private | Returns timing/rule text                                            |

(Lombok @Getter generates getRoot(), getNode(), getUnit())

---

# game.gui.menus Classes

---

## Class Name: MenuView

**Package:**
game.gui.menus

**Type:**
Abstract Class

**Description:**
Shared base class for menu views, storing the root, main label, scene manager, and glass pane.

### Attributes / Fields

| Field Name   | Type                   | Description                |
| ------------ | ---------------------- | -------------------------- |
| root         | protected VBox         | Menu root container        |
| mainLabel    | protected Label        | Main menu title label      |
| sceneManager | protected SceneManager | Shared scene manager       |
| glassPane    | protected Pane         | Overlay pane used by menus |

### Methods

| Method Name  | Parameters | Return Type | Description                                         |
| ------------ | ---------- | ----------- | --------------------------------------------------- |
| show         | None       | void        | Abstract method to show the menu                    |
| hide         | None       | void        | Abstract method to hide the menu                    |
| toggle       | None       | void        | Shows or hides the menu based on current visibility |
| getRoot      | None       | VBox        | Returns the menu root                               |
| getGlassPane | None       | Pane        | Returns the menu glass pane                         |

---

## Class Name: MainMenuView

**Package:**
game.gui.menus

**Type:**
Class extends MenuView

**Description:**
Main menu screen. It collects player names, enables Start Game only when both names are present, launches new games with those names, and opens load/settings/exit child menus.

### Attributes / Fields

| Field Name      | Type                   | Description                  |
| --------------- | ---------------------- | ---------------------------- |
| gameLoader      | private GameLoaderView | Load-game child menu         |
| gameExit        | private GameExitView   | Exit confirmation child menu |
| settingsView    | private SettingsView   | Settings child menu          |
| newGame         | private Button         | Start game button            |
| loadGame        | private Button         | Load game button             |
| settings        | private Button         | Settings button              |
| exit            | private Button         | Exit button                  |
| player1Name     | private TextField      | Player 1 name input          |
| player2Name     | private TextField      | Player 2 name input          |
| buttonContainer | private VBox           | Menu button container        |
| nameHintLabel   | private Label          | Name-entry hint label        |

### Methods

| Method Name            | Parameters                | Return Type | Access  | Description                                           |
| ---------------------- | ------------------------- | ----------- | ------- | ----------------------------------------------------- |
| MainMenuView           | SceneManager sceneManager | void        | public  | Builds the main menu                                  |
| initialize             | None                      | void        | private | Creates controls and child menus                      |
| createMenuButton       | String text               | Button      | private | Creates a styled menu button                          |
| applyButtonAnimation   | Button button             | void        | private | Adds hover/press animations to a button               |
| updateStartButtonState | None                      | void        | private | Enables Start Game when both player names are entered |
| startNewGame           | None                      | void        | private | Starts a new game with the entered player names       |
| toGame                 | None                      | void        | public  | Opens the game table                                  |
| show                   | None                      | void        | public  | Shows the main menu                                   |
| playSlideUpAnimation   | None                      | void        | private | Animates the menu buttons upward                      |
| hide                   | None                      | void        | public  | Hides the main menu                                   |
| isVisible              | None                      | boolean     | public  | Returns current menu visibility                       |

---

## Class Name: GameMenuView

**Package:**
game.gui.menus

**Type:**
Class extends MenuView

**Description:**
In-game Escape menu with settings, save game, score sheet, and exit actions. It can disable the current scene while a modal child menu is shown.

### Attributes / Fields

| Field Name     | Type                            | Description                                  |
| -------------- | ------------------------------- | -------------------------------------------- |
| top            | private BorderPane              | Top layout wrapper                           |
| sceneManager   | private SceneManager            | Shared scene manager                         |
| settingsView   | private SettingsView            | Settings child menu                          |
| gameSave       | private GameSaveView            | Save-game child menu                         |
| gameExit       | private GameExitView            | Exit child menu                              |
| saveManagerGUI | private SaveManagerView         | Save manager child panel                     |
| closeMenu      | private Button                  | Close menu button                            |
| settings       | private Button                  | Settings button                              |
| save           | private Button                  | Save button                                  |
| exit           | private Button                  | Exit button                                  |
| childrenMenus  | private List&lt;MenuView&gt;    | Child menus owned by the in-game menu        |
| disabledNodes  | private Map&lt;Node,Boolean&gt; | Original disabled states while menu is modal |
| scoreSheet     | private Button                  | Score sheet button                           |

### Methods

| Method Name    | Parameters                | Return Type | Access  | Description                                |
| -------------- | ------------------------- | ----------- | ------- | ------------------------------------------ |
| GameMenuView   | SceneManager sceneManager | void        | public  | Builds the in-game menu                    |
| initialize     | None                      | void        | private | Creates controls and child menus           |
| toggle         | None                      | void        | public  | Shows or hides the in-game menu            |
| disableAndShow | None                      | void        | public  | Disables scene nodes and shows the menu    |
| show           | None                      | void        | public  | Shows the menu and overlay                 |
| hide           | None                      | void        | public  | Hides the menu and overlay                 |
| enableAndHide  | None                      | void        | public  | Restores disabled nodes and hides the menu |

---

## Class Name: GameLoaderView

**Package:**
game.gui.menus

**Type:**
Class extends MenuView

**Description:**
Load-game menu. It lists saved games, loads the selected save, and returns to the main menu when closed.

### Attributes / Fields

| Field Name    | Type                            | Description                          |
| ------------- | ------------------------------- | ------------------------------------ |
| top           | private BorderPane              | Top layout wrapper                   |
| sceneManager  | private SceneManager            | Shared scene manager                 |
| parent        | private MainMenuView            | Parent main menu                     |
| closeMenu     | private Button                  | Close button                         |
| load          | private Button                  | Load selected save button            |
| saveBox       | private ComboBox&lt;String&gt;  | Save selection combo box             |
| saveChoice    | private String                  | Currently selected save name         |
| error         | private Label                   | Error label                          |
| saves         | private List&lt;String&gt;      | Current save list                    |
| disabledNodes | private Map&lt;Node,Boolean&gt; | Original disabled states while modal |

### Methods

| Method Name    | Parameters                                     | Return Type | Access  | Description                             |
| -------------- | ---------------------------------------------- | ----------- | ------- | --------------------------------------- |
| GameLoaderView | SceneManager sceneManager, MainMenuView parent | void        | public  | Builds the load menu                    |
| initialize     | None                                           | void        | private | Creates load menu controls              |
| show           | None                                           | void        | public  | Shows the load menu and refreshes saves |
| hide           | None                                           | void        | public  | Hides the load menu                     |
| isVisible      | None                                           | boolean     | public  | Returns current visibility              |
| hide           | Node node                                      | void        | private | Makes a node invisible and unmanaged    |
| show           | Node node                                      | void        | private | Makes a node visible and managed        |
| updateComboBox | None                                           | void        | private | Refreshes the save list combo box       |

---

## Class Name: GameSaveView

**Package:**
game.gui.menus

**Type:**
Class extends MenuView

**Description:**
Save-game menu. It can overwrite an existing save or create a new save after validating the name.

### Attributes / Fields

| Field Name     | Type                           | Description                           |
| -------------- | ------------------------------ | ------------------------------------- |
| top            | private BorderPane             | Top layout wrapper                    |
| parent         | private MenuView               | Parent menu                           |
| closeMenu      | private Button                 | Close button                          |
| overwrite      | private Button                 | Overwrite mode button                 |
| newSave        | private Button                 | New-save mode button                  |
| saveBox        | private ComboBox&lt;String&gt; | Save selection combo box              |
| saveChoice     | private String                 | Currently selected save name          |
| comboConfirm   | private Button                 | Confirm selected save button          |
| nameInput      | private TextField              | New save name input                   |
| nameConfirm    | private Button                 | Confirm new name button               |
| overwriteError | private Label                  | Overwrite error label                 |
| invalidName    | private Label                  | Invalid-name error label              |
| saves          | private List&lt;String&gt;     | Current save list                     |
| hOverwrite     | private HBox                   | Row containing existing-save controls |
| hNew           | private HBox                   | Row containing new-save controls      |

### Methods

| Method Name    | Parameters                                 | Return Type | Access  | Description                           |
| -------------- | ------------------------------------------ | ----------- | ------- | ------------------------------------- |
| GameSaveView   | SceneManager sceneManager, MenuView parent | void        | public  | Builds the save menu with a parent    |
| GameSaveView   | SceneManager sceneManager                  | void        | public  | Builds the save menu without a parent |
| initialize     | None                                       | void        | private | Creates save menu controls            |
| confirmNewName | None                                       | void        | private | Validates and writes a new save       |
| show           | None                                       | void        | public  | Shows the save menu                   |
| hide           | None                                       | void        | public  | Hides the save menu                   |
| isVisible      | None                                       | boolean     | public  | Returns current visibility            |
| hide           | Node node                                  | void        | private | Makes a node invisible and unmanaged  |
| show           | Node node                                  | void        | private | Makes a node visible and managed      |
| updateComboBox | None                                       | void        | private | Refreshes the save list combo box     |

---

## Class Name: SaveManagerView

**Package:**
game.gui.menus

**Type:**
Class extends MenuView

**Description:**
Save manager panel used from settings. It supports deleting and renaming existing saves.

### Attributes / Fields

| Field Name      | Type                           | Description                                 |
| --------------- | ------------------------------ | ------------------------------------------- |
| top             | private BorderPane             | Top layout wrapper                          |
| parent          | private MenuView               | Parent menu                                 |
| closeMenu       | private Button                 | Close button                                |
| delete          | private Button                 | Delete mode button                          |
| rename          | private Button                 | Rename mode button                          |
| deletionConfirm | private Button                 | Confirm deletion button                     |
| nameConfirm     | private Button                 | Confirm rename button                       |
| saveBox         | private ComboBox&lt;String&gt; | Save selection combo box                    |
| saveChoice      | private String                 | Currently selected save name                |
| nameInput       | private TextField              | New name input                              |
| sure            | private Label                  | Delete confirmation label                   |
| deletionError   | private Label                  | Deletion error label                        |
| invalidName     | private Label                  | Invalid-name error label                    |
| saves           | private List&lt;String&gt;     | Current save list                           |
| hDelete         | private HBox                   | Row containing delete confirmation controls |
| hRename         | private HBox                   | Row containing rename controls              |

### Methods

| Method Name     | Parameters                                 | Return Type | Access  | Description                              |
| --------------- | ------------------------------------------ | ----------- | ------- | ---------------------------------------- |
| SaveManagerView | SceneManager sceneManager, MenuView parent | void        | public  | Builds the save manager with a parent    |
| SaveManagerView | SceneManager sceneManager                  | void        | public  | Builds the save manager without a parent |
| initialize      | None                                       | void        | private | Creates save manager controls            |
| confirmNewName  | None                                       | void        | private | Validates and applies a renamed save     |
| show            | None                                       | void        | public  | Shows the save manager                   |
| hide            | None                                       | void        | public  | Hides the save manager                   |
| isVisible       | None                                       | boolean     | public  | Returns current visibility               |
| hide            | Node node                                  | void        | private | Makes a node invisible and unmanaged     |
| show            | Node node                                  | void        | private | Makes a node visible and managed         |
| updateComboBox  | None                                       | void        | private | Refreshes the save list combo box        |

---

## Class Name: SettingsView

**Package:**
game.gui.menus

**Type:**
Class extends MenuView

**Description:**
Settings panel for music/effects volume, mute toggles, save-manager access, and close behavior.

### Attributes / Fields

| Field Name       | Type            | Access            | Description                               |
| ---------------- | --------------- | ----------------- | ----------------------------------------- |
| parent           | MenuView        | private final     | Parent menu                               |
| musicSlider      | Slider          | private           | Music volume slider                       |
| saveManagerGUI   | SaveManagerView | (package-private) | Save manager panel created by settings    |
| effectsSlider    | Slider          | private           | Effects volume slider                     |
| muteMusic        | CheckBox        | private           | Music mute checkbox                       |
| musicLevel       | double          | private           | Stored music volume level                 |
| lastMusicLevel   | double          | private           | Previous music level before mute          |
| effectsLevel     | double          | private           | Stored effects volume level               |
| lastEffectsLevel | double          | private           | Previous effects volume level before mute |
| muteEffects      | CheckBox        | private           | Effects mute checkbox                     |
| statusLabel      | Label           | private           | Current status text                       |
| manageSaves      | Button          | private           | Opens the save manager                    |
| closeButton      | Button          | private           | Closes settings                           |

### Methods

| Method Name          | Parameters                                 | Return Type     | Access  | Description                                 |
| -------------------- | ------------------------------------------ | --------------- | ------- | ------------------------------------------- |
| SettingsView         | SceneManager sceneManager, MenuView parent | void            | public  | Builds the settings panel                   |
| initialize           | None                                       | void            | private | Creates settings controls                   |
| currentMusicVolume   | None                                       | double          | private | Returns effective music volume after mute   |
| currentEffectsVolume | None                                       | double          | private | Returns effective effects volume after mute |
| updateMusicVolume    | double volume                              | void            | private | Stores and applies music volume             |
| updateEffectsVolume  | double volume                              | void            | private | Stores effects volume                       |
| clamp                | double value                               | double          | private | Clamps a volume value                       |
| getSaveManagerGUI    | None                                       | SaveManagerView | public  | Returns the save manager panel              |
| show                 | None                                       | void            | public  | Shows settings                              |
| hide                 | None                                       | void            | public  | Hides settings                              |
| isVisible            | None                                       | boolean         | public  | Returns current visibility                  |

---

## Class Name: GameExitView

**Package:**
game.gui.menus

**Type:**
Class extends MenuView

**Description:**
Exit confirmation menu used by the main menu and in-game menu.

### Attributes / Fields

| Field Name   | Type             | Description        |
| ------------ | ---------------- | ------------------ |
| parent       | private MenuView | Parent menu        |
| confirmation | private Label    | Confirmation text  |
| back         | private Button   | Return/back button |
| exit         | private Button   | Exit button        |

### Methods

| Method Name  | Parameters                                 | Return Type | Access  | Description                           |
| ------------ | ------------------------------------------ | ----------- | ------- | ------------------------------------- |
| GameExitView | SceneManager sceneManager, MenuView parent | void        | public  | Builds the exit view with a parent    |
| GameExitView | SceneManager sceneManager                  | void        | public  | Builds the exit view without a parent |
| initialize   | None                                       | void        | private | Creates exit confirmation controls    |
| show         | None                                       | void        | public  | Shows the exit confirmation           |
| hide         | None                                       | void        | public  | Hides the exit confirmation           |
| isVisible    | None                                       | boolean     | public  | Returns current visibility            |

---

## Class Name: ScoreSheetPanel

**Package:**
game.gui.menus

**Type:**
Class extends MenuView

**Description:**
In-game score sheet panel that renders the score grid and can be refreshed from the current score sheet.

### Attributes / Fields

| Field Name | Type             | Description                      |
| ---------- | ---------------- | -------------------------------- |
| scoreGrid  | private GridPane | Grid containing score sheet data |
| parent     | private MenuView | Parent menu                      |
| closePanel | private Button   | Close panel button               |

### Methods

| Method Name     | Parameters                                 | Return Type | Access  | Description                                   |
| --------------- | ------------------------------------------ | ----------- | ------- | --------------------------------------------- |
| ScoreSheetPanel | SceneManager sceneManager, MenuView parent | void        | public  | Builds the score sheet panel with a parent    |
| ScoreSheetPanel | SceneManager sceneManager                  | void        | public  | Builds the score sheet panel without a parent |
| initialize      | None                                       | void        | private | Creates score sheet controls                  |
| refresh         | None                                       | void        | public  | Rebuilds score sheet contents                 |
| show            | None                                       | void        | public  | Shows the score sheet panel                   |
| hide            | None                                       | void        | public  | Hides the score sheet panel                   |

---

# Test Classes

---

## Test Name: CLIGameControllerTest

**Package:**
game.engine

**Type:**
Test Class (JUnit)

**Description:**
Unit tests for GameController creation and basic game flow.

### Test Methods

| Method Name                | Parameters | Description                              |
| -------------------------- | ---------- | ---------------------------------------- |
| testGameControllerCreation | None       | Tests that GameController can be created |
| testStartGameDoesNotCrash  | None       | Tests that startGame runs without errors |

---

## Test Name: BattleResolverTest

**Package:**
game.engine

**Type:**
Test Class (JUnit)

**Description:**
Unit tests for BattleResolver covering all battle resolution scenarios including Leviathan destruction, special unit interactions (Overlord vs Raider, Oracle vs Overlord), clan unit battles, King captures, Shapeshifter identity resolution, and multi-player battles.

### Test Methods

| Method Name                                   | Parameters | Description                                          |
| --------------------------------------------- | ---------- | ---------------------------------------------------- |
| testLeviathanBattleDestroyed                  | None       | Tests that Leviathan destroys battle when present    |
| testOverlordDefeatRaider                      | None       | Tests Overlord defeats Raider scenario               |
| testOracleBeatsOverlord                       | None       | Tests Oracle defeats Overlord scenario               |
| testOverlordDefeatsClanUnit                   | None       | Tests Overlord defeats clan unit                     |
| testOverlordDefeatsKingUnit                   | None       | Tests Overlord defeats King and captures clan        |
| testOverlordDefeatsScout                      | None       | Tests Overlord defeats Scout                         |
| testFirstRaiderWins                           | None       | Tests tiebreaker gives first player win with Raiders |
| testRaiderDefeatsOracle                       | None       | Tests Raider defeats Oracle                          |
| testRaiderDefeatsClanUnit                     | None       | Tests Raider defeats clan unit                       |
| testRaiderDefeatsKingUnit                     | None       | Tests Raider defeats King and captures clan          |
| testRaiderDefeatsScout                        | None       | Tests Raider defeats Scout                           |
| testFirstOracleWins                           | None       | Tests tiebreaker gives first player win with Oracles |
| testOracleDefeatsClanUnit                     | None       | Tests Oracle defeats clan unit                       |
| testOracleDefeatsKingUnit                     | None       | Tests Oracle defeats King and captures clan          |
| testOracleDefeatsScout                        | None       | Tests Oracle defeats Scout                           |
| testShadowKingDefeatsFireKing                 | None       | Tests Shadow King defeats Fire King                  |
| testShadowKingDefeatsClanUnit                 | None       | Tests Shadow King defeats clan unit                  |
| testShadowKingDefeatsScout                    | None       | Tests Shadow King defeats Scout                      |
| testFirstFireKingWinsOverWaterKing            | None       | Tests tiebreaker between Kings                       |
| testFireKingDefeatsClanUnit                   | None       | Tests Fire King defeats clan unit                    |
| testShadowClanUnitDefeatsFireKing             | None       | Tests Shadow clan unit defeats Fire King             |
| testShadowClanUnitDefeatsClanUnit             | None       | Tests Shadow clan unit defeats Water clan unit       |
| testShadowClanUnitDefeatsScout                | None       | Tests clan unit defeats Scout                        |
| testFireUnitWinsOverWaterUnit                 | None       | Tests Fire unit (higher power) wins over Water       |
| testClanUnitDefeatsScout                      | None       | Tests clan unit defeats Scout                        |
| testFirstScoutWins                            | None       | Tests tiebreaker gives first player win with Scouts  |
| testOverlordDefeatShapeshifterAsRaider        | None       | Tests Overlord defeats Shapeshifter as Raider        |
| testShapeshifterAsRaiderVsRaider              | None       | Tests Shapeshifter as Raider vs Raider               |
| testShapeshifterAsScoutVsScout                | None       | Tests Shapeshifter as Scout vs Scout                 |
| testOracleWinsOverlordRaiderThreeWay          | None       | Tests 3-player: Oracle wins vs Overlord and Raider   |
| testOracleWinsFourWayWithOverlord             | None       | Tests 4-player battle with Oracle winning            |
| testFirstOracleWinsTwoOraclesOneOverlord      | None       | Tests 3-player tiebreaker between Oracles            |
| testFirstOverlordWinsTwoOverlordsOneRaider    | None       | Tests 3-player tiebreaker between Overlords          |
| testOverlordDefeatsTwoRaiders                 | None       | Tests Overlord defeats 2 Raiders in 3-player         |
| testShadowKingCapturesBothFireAndWaterKing    | None       | Tests King captures multiple enemy Kings             |
| testHighestPowerFireUnitWinsThreeWayClanTie   | None       | Tests power tiebreaker in clan units                 |
| testLeviathanDestroysFourWayBattle            | None       | Tests Leviathan destroys multi-player battle         |
| testShadowKingDefeatsFireKingAndCapturesIt    | None       | Tests King defeats King and Scout together           |
| testShapeshifterAsRaiderDefeatsOracleAndScout | None       | Tests Shapeshifter as Raider in 3-player             |
| testShapeshifterAsScoutLosesToRaider          | None       | Tests Shapeshifter as Scout loses to Raider          |
| testInvalidShapeshifterDeclaredIdentity       | None       | Tests invalid Shapeshifter identity throws exception |
| testThreeRaider                               | None       | Tests 3-player all Raiders scenario                  |

---

## Test Name: RoundManagerTest

**Package:**
game.engine

**Type:**
Test Class (JUnit)

**Description:**
Unit tests for RoundManager shapeshifter flow, including predeclared identities, declaration-phase transitions, and identity cleanup after battle resolution.

### Test Methods

| Method Name                                             | Parameters | Description                                                         |
| ------------------------------------------------------- | ---------- | ------------------------------------------------------------------- |
| testPredeclaredShapeshifterSkipsDeclarationPhase        | None       | Tests that a predeclared Shapeshifter moves play to the next player |
| testUndeclaredShapeshifterStillRequiresDeclarationPhase | None       | Tests that an undeclared Shapeshifter enters declaration phase      |
| testShapeshifterIdentityResetsAfterBattle               | None       | Tests that Shapeshifter identity is cleared after battle            |

---

## Test Name: ValidatorTest

**Package:**
game.utils

**Type:**
Test Class (JUnit)

**Description:**
Unit tests for Validator follow-rule behavior, covering legal special-unit plays and illegal off-clan unit selections when the battle clan is available.

### Test Methods

| Method Name                                            | Parameters | Description                                                              |
| ------------------------------------------------------ | ---------- | ------------------------------------------------------------------------ |
| testSpecialUnitCanAlwaysBePlayedWhenBattleClanIsInHand | None       | Tests that special units can be played even when a matching clan is held |
| testOffClanUnitCannotBePlayedWhenBattleClanIsInHand    | None       | Tests that off-clan units are rejected when the battle clan is in hand   |

---

# Assumptions / Design Decisions

Document any assumptions or simplifications.

- The game supports multiple players using current player index.
- Each game consists of configured number of rounds (default 10) as configured in game properties.
- The shapeshifter can declare identities configured in game properties (RAIDER, SCOUT, etc.).
- Battle resolution follows a hierarchy with special rules for LEVIATHAN, ORACLE, OVERLORD, RAIDER, SCOUT and clan units.
- The GameStatus is used as a snapshot of the current state of the game.
- Shapeshifter identity is stored as String instead of enum.
- Battle supports multiple players (playedUnits is a List indexed by player).
- Score sheet maintains per-round and final scores for all players.

---

# Final Notes

Any additional comments about your design:

- The game uses a state-based approach where GameStatus and each phase changes it.
- RoundManager orchestrates the game flow while GameController reveals the GameStatus to other classes.
- The architecture separates CLI handling from core game logic for better testability.
- Three save-related exceptions (existentSaveNameException, invalidFileNameOSException, invalidSaveLengthException) extend checked Exception; all others extend RuntimeException.
- Uses Lombok for boilerplate reduction in model classes (GameStatus, Battle, BattleRecord, PlayedUnit, ScoreSheet).
- Battle supports n-player battles via playedUnits list indexed by player index.
- AudioManager, GameConfig, SaveManager, ScoreManager, UnitFactory, and Validator use all-static members.

# Responsibilities

| Team Member      | Classes / Components                                                                                                                                                                                                                                                                          |
| ---------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --- |
| John Remon       | BattleResolver, Battle, BattleRecord, BattleResolutionException, UnitType, unit animations, UnitAnimator, Units, GameConfig BattleDestroyedView, BattleView,                                                                                                                                  |
| Mostafa Mohammed | RoundManager, GameController, GameStatus, RoundRecord, RoundStateException, GameTableView, HandView, ProphecyView, UnitView, AI in Cli, PossibleOpponentHand functionality                                                                                                                    |
| Hossam Ahmed     | CLIInputHandler, CLIColor, CLIEventListener, CLIDisplay(lines 1 to 209), IllegalFollowRuleException, InvalidProphecyException, InvalidShapeshifterIdentityException, InvalidUnitSelectionException, Validator, MainMenuView, SettingsView, RandomAIEngine                                     |
| Mostafa Osama    | [GameCLI, CLIPhaseHandler, CLIDisplay (lines 209 to the end)], UnitFactory, SaveManager, [GameExitView, GameLoaderView, GameMenuView, GameSaveView, MenuView, SaveManagerView], [PathUnwriteableException, existentSaveNameException, invalidFileNameOSException, invalidSaveLengthException] |
| Youssef Tarek    | ScoreManager, ScoreSheet, ScoreFormatter, BarracksManager, EmptyBarracksException, ScoreBar, ScoreSheetPanel                                                                                                                                                                                  |     |
