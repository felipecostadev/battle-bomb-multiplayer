package edu.ucsal.bbm;

import edu.ucsal.bbm.entity.Player;
import edu.ucsal.bbm.entity.Bullet;
import edu.ucsal.bbm.team.BlueTeam;
import edu.ucsal.bbm.team.RedTeam;
import edu.ucsal.bbm.team.Team;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
@Setter
public final class BattleBombGame implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final UUID uniqueId = UUID.randomUUID();

    private long startTime;
    private long durationTime;

    private BattleBombGameState state = BattleBombGameState.WAITING;

    private final ArrayList<Team> teams = new ArrayList<>();

    private final ArrayList<UUID> players = new ArrayList<>();

    private final CopyOnWriteArrayList<Bullet> bullets = new CopyOnWriteArrayList<>();

    public BattleBombGame() {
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
        System.out.println();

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

    public List<Bullet> getBullets() {
        return List.copyOf(bullets);
    }

    public void addBullet(Bullet bullet) {
        bullets.add(bullet);
    }

    public void replaceBullet(Bullet current, Bullet next) {
        if (bullets.remove(current))
            bullets.add(next);
    }

    public void removeBullet(Bullet bullet) {
        bullets.remove(bullet);
    }

    public void clearBullets() {
        bullets.clear();
    }

    public String toJson() {
        return BattleBomb.GSON.toJson(this);
    }

}