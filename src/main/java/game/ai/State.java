package game.ai;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import game.engine.RoundManager;
import game.enums.Clan;
import game.enums.RoundPhase;
import game.exceptions.IllegalFollowRuleException;
import game.model.GameStatus;
import game.model.ScoreSheet;
import game.units.ClanUnit;
import game.units.KingUnit;
import game.units.Leviathan;
import game.units.Oracle;
import game.units.Overlord;
import game.units.Raider;
import game.units.Scout;
import game.units.Shapeshifter;
import game.units.Unit;
import game.utils.GameConfig;
import game.utils.UnitFactory;
import game.utils.Validator;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class State {
    private GameStatus status;
    private int visitCount;
    private double winScore;
    private int playerIndex;
    private int rootPlayerIndex;
    private List<List<Unit>> possiblePlayerHands;

    private Unit unitPlayed;
    private String declaredIdentity;
    private int prophecy;

    public List<State> getAllPossibleStates() {
        RoundManager roundManager = new RoundManager();
        List<State> possibleStates = new ArrayList<>();
        RoundPhase currentPhase = status.getRoundPhase();
        List<List<Unit>> currentPossibleHands = getCurrentPossiblePlayerHands();

        switch (currentPhase) {
            case PROPHECY: {
                int maxProphecy = getProphecyLimit(status, playerIndex);
                for (int prophecy = 0; prophecy <= maxProphecy; prophecy++) {
                    GameStatus copy = deepCopy(status);
                    GameStatus next = roundManager.enterProphecy(copy, prophecy);

                    State newState = State.builder()
                            .status(next)
                            .playerIndex(next.getCurrentPlayerIdx())
                            .rootPlayerIndex(rootPlayerIndex)
                            .possiblePlayerHands(copyPossibleHands(currentPossibleHands))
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

                State newState = State.builder()
                        .status(next)
                        .playerIndex(next.getCurrentPlayerIdx())
                        .rootPlayerIndex(rootPlayerIndex)
                        .possiblePlayerHands(copyPossibleHands(currentPossibleHands))
                        .visitCount(0)
                        .winScore(0)
                        .build();

                possibleStates.add(newState);
                break;
            }
            case PLAY_UNIT: {
                List<Unit> hand = currentPossibleHands.get(playerIndex);
                Clan currentClan = status.getCurrentClan();
                List<Unit> validUnits = hand.stream()
                        .filter(u -> canPlayUnit(status, playerIndex, u, hand, currentClan))
                        .collect(Collectors.toList());

                for (Unit unit : validUnits) {
                    GameStatus copy = deepCopy(status);
                    Unit unitForCopy = prepareHandForPlay(copy, hand, playerIndex, unit);
                    if (unitForCopy == null) {
                        continue;
                    }

                    GameStatus next = roundManager.playUnit(copy, unitForCopy);
                    List<List<Unit>> nextPossibleHands = copyPossibleHands(currentPossibleHands);
                    removeFirstUnitOfType(nextPossibleHands.get(playerIndex), unit);
                    applyRevealedVoid(nextPossibleHands.get(playerIndex), playerIndex, unit, currentClan);

                    State newState = State.builder()
                            .status(next)
                            .playerIndex(next.getCurrentPlayerIdx())
                            .rootPlayerIndex(rootPlayerIndex)
                            .possiblePlayerHands(nextPossibleHands)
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

                    State newState = State.builder()
                            .status(next)
                            .playerIndex(next.getCurrentPlayerIdx())
                            .rootPlayerIndex(rootPlayerIndex)
                            .possiblePlayerHands(copyPossibleHands(currentPossibleHands))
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

                State newState = State.builder()
                        .status(next)
                        .playerIndex(next.getCurrentPlayerIdx())
                        .rootPlayerIndex(rootPlayerIndex)
                        .possiblePlayerHands(initialPossiblePlayerHands(next, rootPlayerIndex))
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
        List<List<Unit>> simulatedPossibleHands = copyPossibleHands(getCurrentPossiblePlayerHands());

        while (tempStatus.getRoundPhase() != RoundPhase.GAME_OVER) {
            int currentPlayer = tempStatus.getCurrentPlayerIdx();

            switch (tempStatus.getRoundPhase()) {
                case PROPHECY: {
                    int max = getProphecyLimit(tempStatus, currentPlayer);
                    int prophecy = (int) (Math.random() * (max + 1));
                    tempStatus = roundManager.enterProphecy(tempStatus, prophecy);
                    break;
                }
                case PLAY_UNIT: {
                    List<Unit> hand = simulatedPossibleHands.get(currentPlayer);
                    Clan currentClan = tempStatus.getCurrentClan();
                    GameStatus ruleStatus = tempStatus;

                    List<Unit> validUnits = hand.stream()
                            .filter(u -> canPlayUnit(ruleStatus, currentPlayer, u, hand, currentClan))
                            .collect(Collectors.toList());

                    if (validUnits.isEmpty()) {
                        return tempStatus;
                    }

                    Unit unit = validUnits.get((int) (Math.random() * validUnits.size()));
                    Unit unitForStatus = prepareHandForPlay(tempStatus, hand, currentPlayer, unit);
                    if (unitForStatus == null) {
                        return tempStatus;
                    }

                    tempStatus = roundManager.playUnit(tempStatus, unitForStatus);
                    removeFirstUnitOfType(simulatedPossibleHands.get(currentPlayer), unit);
                    applyRevealedVoid(simulatedPossibleHands.get(currentPlayer), currentPlayer, unit, currentClan);
                    break;
                }
                case DECLARE_SHAPESHIFTER_IDENTITY: {
                    String[] identities = GameConfig.getDeclaredIdentitites();
                    String identity = identities[(int) (Math.random() * identities.length)];
                    Unit played = tempStatus.getPlayedUnits().get(currentPlayer);
                    tempStatus = roundManager.declareShapeshifterIdentity(tempStatus, (Shapeshifter) played, identity);
                    break;
                }
                case BATTLE:
                    tempStatus = roundManager.battle(tempStatus);
                    break;
                case ROUND_SUMMARY:
                    tempStatus = roundManager.startRound(tempStatus);
                    simulatedPossibleHands = initialPossiblePlayerHands(tempStatus, rootPlayerIndex);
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

    static List<List<Unit>> initialPossiblePlayerHands(GameStatus status, int perspectivePlayerIndex) {
        List<List<Unit>> hands = new ArrayList<>();

        for (int i = 0; i < status.getPlayerHands().size(); i++) {
            if (i == perspectivePlayerIndex) {
                hands.add(new ArrayList<>(status.getPlayerHands().get(i)));
            } else {
                hands.add(inferPossibleHand(status, perspectivePlayerIndex, i));
            }
        }

        return hands;
    }

    private List<List<Unit>> getCurrentPossiblePlayerHands() {
        if (possiblePlayerHands != null) {
            return possiblePlayerHands;
        }
        return initialPossiblePlayerHands(status, rootPlayerIndex);
    }

    private static List<Unit> inferPossibleHand(GameStatus status, int perspectivePlayerIndex, int playerToInfer) {
        if (expectedCardsInHand(status, playerToInfer) == 0) {
            return new ArrayList<>();
        }

        List<Unit> candidates = new ArrayList<>(UnitFactory.initializeUnits());
        List<Unit> perspectiveHand = status.getPlayerHands().get(perspectivePlayerIndex);
        List<Unit> playedUnits = status.getPlayedUnits();

        for (Unit unit : perspectiveHand) {
            removeFirstUnitOfType(candidates, unit);
        }

        for (Unit unit : playedUnits) {
            if (unit != null && !containsReference(perspectiveHand, unit)) {
                removeFirstUnitOfType(candidates, unit);
            }
        }

        Clan currentClan = status.getCurrentClan();
        if (currentClan != null && playerToInfer < playedUnits.size() && playedUnits.get(playerToInfer) != null) {
            Unit playedByInferredPlayer = playedUnits.get(playerToInfer);
            if (!isSpecialUnit(playedByInferredPlayer) && !unitBelongsToClan(playedByInferredPlayer, currentClan)) {
                removeAllUnitsOfClan(candidates, currentClan);
            }
        }

        return candidates;
    }

    private Unit prepareHandForPlay(GameStatus copy, List<Unit> possibleHand, int actorIndex, Unit selectedUnit) {
        List<Unit> actorHandCopy = copyUnitList(possibleHand);
        Unit unitForCopy = findFirstUnitOfType(actorHandCopy, selectedUnit);
        if (unitForCopy == null) {
            return null;
        }

        List<List<Unit>> copiedHands = copy.getPlayerHands().stream()
                .map(ArrayList::new)
                .collect(Collectors.toCollection(ArrayList::new));
        while (copiedHands.size() <= actorIndex) {
            copiedHands.add(new ArrayList<>());
        }
        copiedHands.set(actorIndex, actorHandCopy);
        copy.setPlayerHands(copiedHands);
        return unitForCopy;
    }

    private boolean canPlayUnit(GameStatus ruleStatus, int actorIndex, Unit selectedUnit, List<Unit> hand,
            Clan currentClan) {
        if (!isHiddenCandidateHand(ruleStatus, actorIndex, hand)) {
            try {
                Validator.validateFollowRule(currentClan, selectedUnit, hand);
                return true;
            } catch (IllegalFollowRuleException e) {
                return false;
            }
        }

        return true;
    }

    private boolean isHiddenCandidateHand(GameStatus ruleStatus, int actorIndex, List<Unit> hand) {
        return actorIndex != rootPlayerIndex && hand.size() > expectedCardsInHand(ruleStatus, actorIndex);
    }

    private void applyRevealedVoid(List<Unit> hand, int actorIndex, Unit unit, Clan currentClan) {
        if (actorIndex == rootPlayerIndex || currentClan == null) {
            return;
        }

        if (!isSpecialUnit(unit) && !unitBelongsToClan(unit, currentClan)) {
            removeAllUnitsOfClan(hand, currentClan);
        }
    }

    private static int getProphecyLimit(GameStatus status, int playerIndex) {
        if (status.getRoundNumber() > 0) {
            return getBattleCountForRound(status.getRoundNumber());
        }

        if (playerIndex >= 0 && playerIndex < status.getPlayerHands().size()) {
            return status.getPlayerHands().get(playerIndex).size();
        }

        return 0;
    }

    private static int expectedCardsInHand(GameStatus status, int playerIndex) {
        if (status.getRoundNumber() <= 0) {
            if (playerIndex >= 0 && playerIndex < status.getPlayerHands().size()) {
                return status.getPlayerHands().get(playerIndex).size();
            }
            return 0;
        }

        int remaining = getBattleCountForRound(status.getRoundNumber()) - Math.max(0, status.getBattleNumber() - 1);
        if (playerIndex >= 0
                && playerIndex < status.getPlayedUnits().size()
                && status.getPlayedUnits().get(playerIndex) != null) {
            remaining--;
        }
        return Math.max(0, remaining);
    }

    private static int getBattleCountForRound(int roundNumber) {
        return GameConfig.getStartingDrawCount()
                + ((roundNumber - 1) * GameConfig.getDrawIncrementPerRound());
    }

    private GameStatus deepCopy(GameStatus original) {
        Map<Unit, Unit> copiedUnits = new IdentityHashMap<>();

        return original.toBuilder()
                .players(new ArrayList<>(original.getPlayers()))
                .playerHands(
                        original.getPlayerHands().stream()
                                .map(list -> list.stream()
                                        .map(u -> copyUnit(u, copiedUnits))
                                        .collect(Collectors.toCollection(ArrayList::new)))
                                .collect(Collectors.toCollection(ArrayList::new)))
                .playerProphecies(new ArrayList<>(original.getPlayerProphecies()))
                .playerWins(new ArrayList<>(original.getPlayerWins()))
                .playedUnits(original.getPlayedUnits().stream()
                        .map(u -> copyUnit(u, copiedUnits))
                        .collect(Collectors.toCollection(ArrayList::new)))
                .battleRecords(new ArrayList<>(original.getBattleRecords()))
                .scoreSheet(copyScoreSheet(original.getScoreSheet()))
                .isAIPlayers(original.getIsAIPlayers().clone())
                .build();
    }

    private static List<List<Unit>> copyPossibleHands(List<List<Unit>> hands) {
        Map<Unit, Unit> copiedUnits = new IdentityHashMap<>();
        return hands.stream()
                .map(list -> list.stream()
                        .map(u -> copyUnit(u, copiedUnits))
                        .collect(Collectors.toCollection(ArrayList::new)))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private static List<Unit> copyUnitList(List<Unit> units) {
        Map<Unit, Unit> copiedUnits = new IdentityHashMap<>();
        return units.stream()
                .map(u -> copyUnit(u, copiedUnits))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private static Unit copyUnit(Unit original, Map<Unit, Unit> copiedUnits) {
        if (original == null) {
            return null;
        }

        Unit copy = copiedUnits.get(original);
        if (copy == null) {
            copy = copyUnit(original);
            copiedUnits.put(original, copy);
        }
        return copy;
    }

    private static Unit copyUnit(Unit original) {
        if (original instanceof ClanUnit) {
            ClanUnit clanUnit = (ClanUnit) original;
            return new ClanUnit(clanUnit.getUnitType(), clanUnit.getClan(), clanUnit.getPower());
        }
        if (original instanceof KingUnit) {
            KingUnit kingUnit = (KingUnit) original;
            return new KingUnit(kingUnit.getUnitType(), kingUnit.getClan());
        }
        if (original instanceof Shapeshifter) {
            Shapeshifter shapeshifter = new Shapeshifter();
            String identity = ((Shapeshifter) original).getDeclaredIdentity();
            if (identity != null) {
                shapeshifter.setDeclaredIdentity(identity);
            }
            return shapeshifter;
        }
        if (original instanceof Overlord) {
            return new Overlord();
        }
        if (original instanceof Oracle) {
            return new Oracle();
        }
        if (original instanceof Raider) {
            return new Raider();
        }
        if (original instanceof Scout) {
            return new Scout();
        }
        if (original instanceof Leviathan) {
            return new Leviathan();
        }

        throw new IllegalArgumentException("Unsupported unit type: " + original.getClass().getName());
    }

    private static Unit findFirstUnitOfType(List<Unit> units, Unit unit) {
        for (Unit candidate : units) {
            if (isSameUnitType(candidate, unit)) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean removeFirstUnitOfType(List<Unit> units, Unit unit) {
        for (int i = 0; i < units.size(); i++) {
            if (isSameUnitType(units.get(i), unit)) {
                units.remove(i);
                return true;
            }
        }
        return false;
    }

    private static boolean isSameUnitType(Unit unit1, Unit unit2) {
        if (unit1 == null || unit2 == null || unit1.getClass() != unit2.getClass()) {
            return false;
        }

        if (unit1 instanceof ClanUnit && unit2 instanceof ClanUnit) {
            ClanUnit cu1 = (ClanUnit) unit1;
            ClanUnit cu2 = (ClanUnit) unit2;
            return cu1.getClan() == cu2.getClan() && cu1.getPower() == cu2.getPower();
        }

        if (unit1 instanceof KingUnit && unit2 instanceof KingUnit) {
            KingUnit ku1 = (KingUnit) unit1;
            KingUnit ku2 = (KingUnit) unit2;
            return ku1.getClan() == ku2.getClan();
        }

        return true;
    }

    private static boolean containsReference(List<Unit> units, Unit unit) {
        for (Unit candidate : units) {
            if (candidate == unit) {
                return true;
            }
        }
        return false;
    }

    private static boolean isSpecialUnit(Unit unit) {
        return unit instanceof Scout || unit instanceof Raider ||
                unit instanceof Oracle || unit instanceof Overlord ||
                unit instanceof Shapeshifter || unit instanceof Leviathan;
    }

    private static boolean unitBelongsToClan(Unit unit, Clan clan) {
        if (unit instanceof ClanUnit) {
            return ((ClanUnit) unit).getClan() == clan;
        }
        if (unit instanceof KingUnit) {
            return ((KingUnit) unit).getClan() == clan;
        }
        return false;
    }

    private static void removeAllUnitsOfClan(List<Unit> units, Clan clan) {
        units.removeIf(u -> {
            if (u instanceof ClanUnit) {
                return ((ClanUnit) u).getClan() == clan;
            }
            if (u instanceof KingUnit) {
                return ((KingUnit) u).getClan() == clan;
            }
            return false;
        });
    }

    private ScoreSheet copyScoreSheet(ScoreSheet original) {
        if (original == null)
            return null;

        return original.toBuilder()
                .prophecy(copy2D(original.getProphecy()))
                .wins(copy2D(original.getWins()))
                .correct(copy2DBoolean(original.getCorrect()))
                .BaseScore(copy2D(original.getBaseScore()))
                .BonusScore(copy2D(original.getBonusScore()))
                .FinalScore(original.getFinalScore().clone())
                .build();
    }

    private int[][] copy2D(int[][] original) {
        int[][] copy = new int[original.length][];

        for (int i = 0; i < original.length; i++) {
            copy[i] = original[i].clone();
        }

        return copy;
    }

    private boolean[][] copy2DBoolean(boolean[][] original) {
        boolean[][] copy = new boolean[original.length][];

        for (int i = 0; i < original.length; i++) {
            copy[i] = original[i].clone();
        }

        return copy;
    }
}