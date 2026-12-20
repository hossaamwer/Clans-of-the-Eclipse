package game.model;

import java.io.Serializable;
import java.util.List;

import game.enums.Clan;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BattleRecord implements Serializable{
    Player winner;
    boolean battleDestroyed;

    // Bonuses
    List<Clan> capturedEnemyKingClans;
    boolean overlordDefeatRaider;
    boolean oracleDefeatOverlord;
}
