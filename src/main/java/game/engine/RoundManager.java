package game.engine;

import java.util.ArrayList;
import java.util.List;

import game.enums.Clan;
import game.enums.RoundPhase;
import game.exceptions.RoundStateException;
import game.model.Battle;
import game.model.BattleRecord;
import game.model.GameStatus;
import game.model.PlayedUnit;
import game.model.Player;
import game.units.ClanUnit;
import game.units.KingUnit;
import game.units.Shapeshifter;
import game.units.Unit;
import game.utils.GameConfig;
import game.utils.ScoreFormatter;
import game.utils.UnitFactory;

public class RoundManager {
    BattleResolver battleResolver = new BattleResolver();
    private BarracksManager barracksManager = new BarracksManager(UnitFactory.initializeUnits());
    private ScoreFormatter scoreFormatter = new ScoreFormatter();

    public GameStatus enterProphecy(GameStatus state, int prophecy) {
        RoundPhase phase = state.getRoundPhase();

        if (phase != RoundPhase.PROPHECY) {
            throw new RoundStateException("enterProphecy requires PROPHECY phase");
        }

        List<Integer> playerProphecies = new ArrayList<>(state.getPlayerProphecies());
        int currentPlayerIndex = state.getCurrentPlayerIdx();
        int nextPlayerIndex = (currentPlayerIndex + 1) % state.getPlayers().size();
        boolean allPropheciesEntered = true;

        playerProphecies.set(currentPlayerIndex, prophecy);

        for (int playerProphecy : playerProphecies) {
            if (playerProphecy == -1) {
                allPropheciesEntered = false;
                break;
            }
        }

        return state.toBuilder()
                .roundPhase(allPropheciesEntered ? RoundPhase.PLAY_UNIT : RoundPhase.PROPHECY)
                .currentPlayerIdx(allPropheciesEntered ? state.getPreviousRoundStarterIdx() : nextPlayerIndex)
                .playerProphecies(playerProphecies)
                .build();
    }

    public GameStatus playUnit(GameStatus state, Unit unit) {
        RoundPhase phase = state.getRoundPhase();

        if (phase != RoundPhase.PLAY_UNIT)
            throw new RoundStateException("play unit requires PLAY_UNIT state");

        List<Unit> playedUnits = new ArrayList<>(state.getPlayedUnits());
        int currentPlayerIndex = state.getCurrentPlayerIdx();
        int nextPlayerIndex = (currentPlayerIndex + 1) % state.getPlayers().size();
        Clan currentClan = state.getCurrentClan();
        boolean allUnitsPlayed = true;

        playedUnits.set(currentPlayerIndex, unit);
        if (currentClan == null && (unit instanceof ClanUnit || (unit instanceof KingUnit))) {
            currentClan = unit instanceof ClanUnit ? ((ClanUnit) unit).getClan() : ((KingUnit) unit).getClan();
        }

        for (Unit playedUnit : playedUnits) {
            if (playedUnit == null) {
                allUnitsPlayed = false;
                break;
            }
        }

        RoundPhase nextPhase = allUnitsPlayed ? RoundPhase.BATTLE : RoundPhase.PLAY_UNIT;
        int nextCurrentPlayerIdx = allUnitsPlayed ? state.getPreviousRoundStarterIdx() : nextPlayerIndex;

        if (unit instanceof Shapeshifter && !hasDeclaredIdentity((Shapeshifter) unit)) {
            nextPhase = RoundPhase.DECLARE_SHAPESHIFTER_IDENTITY;
            nextCurrentPlayerIdx = state.getCurrentPlayerIdx();
        }

        return state.toBuilder()
                .roundPhase(nextPhase)
                .currentPlayerIdx(nextCurrentPlayerIdx)
                .currentClan(currentClan)
                .playedUnits(playedUnits)
                .build();
    }

    public GameStatus declareShapeshifterIdentity(GameStatus state, Shapeshifter shapeshifter,
            String identity) {
        RoundPhase phase = state.getRoundPhase();

        if (phase != RoundPhase.DECLARE_SHAPESHIFTER_IDENTITY)
            throw new RoundStateException("declare shapeshifter requires DECLARE_SHAPESHIFTER_IDENTITY state");

        shapeshifter.setDeclaredIdentity(identity);

        int currentPlayerIndex = state.getCurrentPlayerIdx();
        int nextPlayerIndex = (currentPlayerIndex + 1) % state.getPlayers().size();
        boolean allUnitsPlayed = true;

        for (Unit playedUnit : state.getPlayedUnits()) {
            if (playedUnit == null) {
                allUnitsPlayed = false;
                break;
            }
        }

        return state.toBuilder()
                .roundPhase(allUnitsPlayed ? RoundPhase.BATTLE : RoundPhase.PLAY_UNIT)
                .currentPlayerIdx(allUnitsPlayed ? state.getPreviousRoundStarterIdx() : nextPlayerIndex)
                .build();
    }

    public GameStatus battle(GameStatus state) {
        RoundPhase phase = state.getRoundPhase();

        if (phase != RoundPhase.BATTLE)
            throw new RoundStateException("battle requires BATTLE state");

        List<BattleRecord> battleRecords = new ArrayList<>(state.getBattleRecords());
        List<Integer> playerWins = new ArrayList<>(state.getPlayerWins());
        List<Unit> playedUnits = new ArrayList<>(state.getPlayedUnits());
        int currentPlayerIndex = state.getCurrentPlayerIdx();
        int startingPlayerIndex = currentPlayerIndex;

        List<PlayedUnit> battleUnits = new ArrayList<>();
        for (int offset = 0; offset < state.getPlayers().size(); offset++) {
            int i = (startingPlayerIndex + offset) % state.getPlayers().size();
            battleUnits.add(new PlayedUnit(state.getPlayers().get(i), state.getPlayedUnits().get(i)));
        }

        Battle battle = Battle.builder().playedUnits(battleUnits).build();
        BattleRecord battleRecord = battleResolver.resolve(battle);
        battleRecords.add(battleRecord);

        for (int i = 0; i < state.getPlayers().size(); i++) {
            Unit playedUnit = state.getPlayedUnits().get(i);
            resetShapeshifterIdentity(playedUnit);
            barracksManager.returnUnit(playedUnit, state.getPlayerHands().get(i));
            playedUnits.set(i, null);
        }

        if (!battleRecord.isBattleDestroyed()) {
            int winnerIndex = battleRecord.getWinner().getIdx();
            playerWins.set(winnerIndex, playerWins.get(winnerIndex) + 1);
        }

        RoundPhase nextPhase;
        int nextCurrentPlayerIdx;
        int lastBattleInRound = getBattleCountForRound(state.getRoundNumber());

        if (state.getRoundNumber() == GameConfig.getGameRounds()
                && state.getBattleNumber() == lastBattleInRound) {
            nextPhase = RoundPhase.GAME_OVER;
            nextCurrentPlayerIdx = -1;
        } else if (state.getBattleNumber() == lastBattleInRound) {
            nextPhase = RoundPhase.ROUND_SUMMARY;
            nextCurrentPlayerIdx = battleRecord.isBattleDestroyed() ? state.getCurrentPlayerIdx()
                    : battleRecord.getWinner().getIdx();
        } else if (battleRecord.isBattleDestroyed()) {
            nextPhase = RoundPhase.PLAY_UNIT;
            nextCurrentPlayerIdx = state.getCurrentPlayerIdx();
        } else {
            nextPhase = RoundPhase.PLAY_UNIT;
            nextCurrentPlayerIdx = battleRecord.getWinner().getIdx();
        }
        GameStatus newState = state.toBuilder()
                .roundPhase(nextPhase)
                .currentPlayerIdx(nextCurrentPlayerIdx)
                .playerWins(playerWins)
                .battleNumber(state.getBattleNumber() + 1)
                .currentClan(null)
                .battleRecords(battleRecords)
                .playedUnits(playedUnits)
                .build();

        if (nextPhase == RoundPhase.ROUND_SUMMARY || nextPhase == RoundPhase.GAME_OVER) {
            ScoreManager.calculate(newState);
            scoreFormatter.generateScoreSheet(newState);
        }

        return newState;
    }

    public GameStatus startRound(GameStatus state) {
        int newRoundNumber = state.getRoundNumber() + 1;
        List<Player> players = new ArrayList<>(state.getPlayers());
        int nextRoundStarterIdx = state.getPreviousRoundStarterIdx() == -1
                ? 0
                : (state.getPreviousRoundStarterIdx() + 1) % players.size();
        List<List<Unit>> playerHands = new ArrayList<>();
        List<Integer> playerProphecies = new ArrayList<>();
        List<Integer> playerWins = new ArrayList<>();
        List<Unit> playedUnits = new ArrayList<>();

        barracksManager.shuffleUnits();
        int unitsPerPlayer = getBattleCountForRound(newRoundNumber);

        for (int i = 0; i < players.size(); i++) {
            playerHands.add(barracksManager.drawUnits(unitsPerPlayer));
            playerProphecies.add(-1);
            playerWins.add(0);
            playedUnits.add(null);
        }

        return state.toBuilder()
                .roundNumber(newRoundNumber)
                .battleNumber(1)
                .currentPlayerIdx(nextRoundStarterIdx)
                .previousRoundStarterIdx(nextRoundStarterIdx)
                .roundPhase(RoundPhase.PROPHECY)
                .currentClan(null)
                .players(players)
                .playerHands(playerHands)
                .playerProphecies(playerProphecies)
                .playerWins(playerWins)
                .playedUnits(playedUnits)
                .battleRecords(new ArrayList<>())
                .scoreSheet(state.getScoreSheet())
                .build();
    }

    private int getBattleCountForRound(int roundNumber) {
        return GameConfig.getStartingDrawCount()
                + ((roundNumber - 1) * GameConfig.getDrawIncrementPerRound());
    }

    private void resetShapeshifterIdentity(Unit unit) {
        if (unit instanceof Shapeshifter) {
            ((Shapeshifter) unit).clearDeclaredIdentity();
        }
    }

    private boolean hasDeclaredIdentity(Shapeshifter shapeshifter) {
        String identity = shapeshifter.getDeclaredIdentity();
        return identity != null && !identity.trim().isEmpty();
    }
}
