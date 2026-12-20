# Clans of the Eclipse

A strategy card game developed by Team Titans for CSEN 401, Spring 2026. Players lead rival clans through battles under the Eternal Eclipse. The JavaFX interface and command-line mode share a Java game engine.

## Run locally

Use JDK 11 and Maven. Run `mvn javafx:run` from the project root for the command-line game. For JavaFX, set `useGUI` to `true` in `src/main/java/game/Main.java` and run the same command.

## Explore the project

- [Game engine](src/main/java/game/engine) and [units](src/main/java/game/units)
- [JavaFX screens and animations](src/main/java/game/gui)
- [Command-line interface](src/main/java/game/cli)
- [Monte Carlo tree search](src/main/java/game/pure_mcts)

## Credits

Hossam Mohamed and Team Titans. Portfolio snapshot of the team repository at commit `25f96fb`. Course assessments, saved sessions and the third-party menu soundtrack are excluded. The audio manager skips the missing track.

Source code under the [MIT License](LICENSE), copyright 2026 CSEN 401 Computer Programming Lab Course.
