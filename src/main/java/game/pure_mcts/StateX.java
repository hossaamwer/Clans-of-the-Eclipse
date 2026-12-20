package game.pure_mcts;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import game.engine.RoundManager;
import game.enums.Clan;
import game.enums.RoundPhase;
import game.exceptions.IllegalFollowRuleException;
import game.model.GameStatus;
import game.model.ScoreSheet;
import game.units.Shapeshifter;
import game.units.Unit;
import game.utils.GameConfig;
import game.utils.Validator;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class StateX {
    private GameStatus status;
    private int visitCount;
    private double winScore;
    private int playerIndex;

    private Unit unitPlayed;
    private String declaredIdentity;
    private int prophecy;

    public List<StateX> getAllPossibleStates() {
        RoundManager roundManager = new RoundManager();
        List<StateX> possibleStates = new ArrayList<>();
        RoundPhase currentPhase = status.getRoundPhase();

        switch (currentPhase) {
            case PROPHECY: {
                int maxProphecy = status.getPlayerHands().get(playerIndex).size();
                for (int prophecy = 0; prophecy <= maxProphecy; prophecy++) {
                    GameStatus copy = deepCopy(status);
                    GameStatus next = roundManager.enterProphecy(copy, prophecy);

                    StateX newState = StateX.builder()
                            .status(next)
                            .playerIndex(next.getCurrentPlayerIdx())
                            .visitCount(0)
                            .prophecy(prophecy)
                            .winScore(0)
                            .build();

                    possibleStates.add(newState);
                }
                break;
            }
            case BATTLE: {
                GameStatus copy = deepCopy(status);
                GameStatus next = roundManager.battle(copy);

                StateX newState = StateX.builder()
                        .status(next)
                        .playerIndex(next.getCurrentPlayerIdx())
                        .visitCount(0)
                        .winScore(0)
                        .build();

                possibleStates.add(newState);
                break;
            }
            case PLAY_UNIT: {
                List<Unit> hand = status.getPlayerHands().get(playerIndex);
                Clan currentClan = status.getCurrentClan();
                List<Unit> validUnits = hand.stream()
                        .filter(u -> {
                            try {
                                Validator.validateFollowRule(currentClan, u, hand);
                                return true;
                            } catch (IllegalFollowRuleException e) {
                                return false;
                            }
                        })
                        .collect(Collectors.toList());

                for (Unit unit : validUnits) {
                    GameStatus copy = deepCopy(status);
                    GameStatus next = roundManager.playUnit(copy, unit);

                    StateX newState = StateX.builder()
                            .status(next)
                            .playerIndex(next.getCurrentPlayerIdx())
                            .visitCount(0)
                            .winScore(0)
                            .unitPlayed(unit)
                            .build();

                    possibleStates.add(newState);
                }
                break;
            }
            case DECLARE_SHAPESHIFTER_IDENTITY: {
                String[] identities = GameConfig.getDeclaredIdentitites();

                for (String identity : identities) {
                    GameStatus copy = deepCopy(status);
                    Shapeshifter sh = (Shapeshifter) copy.getPlayedUnits().get(playerIndex);
                    GameStatus next = roundManager.declareShapeshifterIdentity(copy, sh, identity);

                    StateX newState = StateX.builder()
                            .status(next)
                            .playerIndex(next.getCurrentPlayerIdx())
                            .visitCount(0)
                            .winScore(0)
                            .declaredIdentity(identity)
                            .build();

                    possibleStates.add(newState);
                }
                break;
            }
            case ROUND_SUMMARY: {
                GameStatus copy = deepCopy(status);
                GameStatus next = roundManager.startRound(copy);

                StateX newState = StateX.builder()
                        .status(next)
                        .playerIndex(next.getCurrentPlayerIdx())
                        .visitCount(0)
                        .winScore(0)
                        .build();

                possibleStates.add(newState);
                break;
            }
            case GAME_OVER:
                break;
        }

        return possibleStates;
    }

    public GameStatus playRandom() {
        RoundManager roundManager = new RoundManager();
        GameStatus tempStatus = deepCopy(status);

        while (tempStatus.getRoundPhase() != RoundPhase.GAME_OVER) {
            switch (tempStatus.getRoundPhase()) {
                case PROPHECY: {
                    int max = tempStatus.getPlayerHands().get(tempStatus.getCurrentPlayerIdx()).size();
                    int prophecy = (int) (Math.random() * (max + 1));
                    tempStatus = roundManager.enterProphecy(tempStatus, prophecy);
                    break;
                }
                case PLAY_UNIT: {
                    List<Unit> hand = tempStatus.getPlayerHands().get(tempStatus.getCurrentPlayerIdx());
                    Clan currentClan = tempStatus.getCurrentClan();

                    List<Unit> validUnits = hand.stream()
                            .filter(u -> {
                                try {
                                    Validator.validateFollowRule(currentClan, u, hand);
                                    return true;
                                } catch (IllegalFollowRuleException e) {
                                    return false;
                                }
                            })
                            .collect(Collectors.toList());

                    Unit unit = validUnits.get((int) (Math.random() * validUnits.size()));
                    tempStatus = roundManager.playUnit(tempStatus, unit);
                    break;
                }
                case DECLARE_SHAPESHIFTER_IDENTITY: {
                    String[] identities = GameConfig.getDeclaredIdentitites();
                    String identity = identities[(int) (Math.random() * identities.length)];
                    Unit played = tempStatus.getPlayedUnits().get(tempStatus.getCurrentPlayerIdx());
                    tempStatus = roundManager.declareShapeshifterIdentity(tempStatus, (Shapeshifter) played, identity);
                    break;
                }
                case BATTLE:
                    tempStatus = roundManager.battle(tempStatus);
                    break;
                case ROUND_SUMMARY:
                    tempStatus = roundManager.startRound(tempStatus);
                    break;
                case GAME_OVER:
                    break;
            }
        }
        return tempStatus;
    }

    public static int determineWinner(GameStatus status) {
        int[] scores = status.getScoreSheet().getFinalScore();
        int best = Integer.MIN_VALUE;
        int winnerIdx = 0;
        for (int i = 0; i < scores.length; i++) {
            if (scores[i] > best) {
                best = scores[i];
                winnerIdx = i;
            }
        }
        return winnerIdx;
    }

    public boolean isLeaf() {
        return status.getRoundPhase() == RoundPhase.GAME_OVER;
    }

    public void incrementVisit() {
        this.visitCount++;
    }

    public void addScore(double score) {
        this.winScore += score;
    }

    private GameStatus deepCopy(GameStatus original) {
        return original.toBuilder()
                .players(new ArrayList<>(original.getPlayers()))
                .playerHands(
                        original.getPlayerHands().stream()
                                .map(list -> list.stream()
                                        .map(u -> u instanceof Shapeshifter ? copyShapeshifter((Shapeshifter) u) : u)
                                        .collect(Collectors.toCollection(ArrayList::new)))
                                .collect(Collectors.toList()))
                .playerProphecies(new ArrayList<>(original.getPlayerProphecies()))
                .playerWins(new ArrayList<>(original.getPlayerWins()))
                .playedUnits(original.getPlayedUnits().stream()
                        .map(u -> u instanceof Shapeshifter ? copyShapeshifter((Shapeshifter) u) : u)
                        .collect(Collectors.toList()))
                .battleRecords(new ArrayList<>(original.getBattleRecords()))
                .scoreSheet(copyScoreSheet(original.getScoreSheet()))
                .build();
    }

    private ScoreSheet copyScoreSheet(ScoreSheet original) {
        if (original == null)
            return null;

        return original.toBuilder()
                .FinalScore(original.getFinalScore().clone())
                .build();
    }

    private static Shapeshifter copyShapeshifter(Shapeshifter original) {
        Shapeshifter copy = new Shapeshifter();
        if (original.getDeclaredIdentity() != null) {
            copy.setDeclaredIdentity(original.getDeclaredIdentity());
        }
        return copy;
    }
}
