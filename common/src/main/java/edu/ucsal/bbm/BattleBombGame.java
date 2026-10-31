package edu.ucsal.bbm;

import edu.ucsal.bbm.entity.Player;
import edu.ucsal.bbm.team.BlueTeam;
import edu.ucsal.bbm.team.RedTeam;
import edu.ucsal.bbm.team.Team;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.UUID;

@Getter
@Setter
public final class BattleBombGame implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final UUID uniqueId = UUID.randomUUID();

    private final boolean onlyFriends;

    private long startTime;
    private long durationTime;

    private BattleBombGameState state = BattleBombGameState.WAITING;

    private final ArrayList<Team> teams = new ArrayList<>();

    private final ArrayList<UUID> players = new ArrayList<>();

    public BattleBombGame(boolean onlyFriends) {
        this.onlyFriends = onlyFriends;
        this.teams.add(new BlueTeam());
        this.teams.add(new RedTeam());

        Collections.shuffle(this.teams);
    }

    public void start() {

        final var playerCount = players.size();

        if (playerCount < 2)
            return;

        this.startTime = System.currentTimeMillis();

        this.state = BattleBombGameState.MIDDLE_GAME;

        System.out.println("Game started (" + uniqueId + ") | Players: " + playerCount);

    }

    public void addPlayer(Player player) {

        final var uniqueId = player.getUniqueId();

        if (!players.contains(uniqueId))
            players.add(uniqueId);

        final var team = teams.getLast();
        teams.remove(team);

        if (!player.hasTeam())
            player.setTeam(team);

    }

    public void removePlayer(UUID uniqueId) {
        players.remove(uniqueId);
    }

    public String toJson() {
        return BattleBomb.GSON.toJson(this);
    }

}