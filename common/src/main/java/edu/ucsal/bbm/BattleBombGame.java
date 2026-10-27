package edu.ucsal.bbm;

import edu.ucsal.bbm.entity.Player;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.UUID;

@Getter
@Setter
public final class BattleBombGame implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final UUID uniqueId = UUID.randomUUID();

    private long startTime;
    private long durationTime;

    private BattleBombGameState state = BattleBombGameState.WAITING;

    private final ArrayList<UUID> players = new ArrayList<>();

    public void start() {

        final var playerCount = players.size();

        if (playerCount < 2)
            return;

        startTime = System.currentTimeMillis();

        state = BattleBombGameState.MIDDLE_GAME;

        IO.println("Game started (" + uniqueId + ") | Players: " + playerCount);

    }

    public void addPlayer(Player player) {

        final var uniqueId = player.getUniqueId();

        if (!players.contains(uniqueId))
            players.add(uniqueId);

    }

    public void removePlayer(UUID uniqueId) {
        players.remove(uniqueId);
    }

    public String toJson() {
        return BattleBomb.GSON.toJson(this);
    }

}