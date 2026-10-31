package edu.ucsal.bbm.entity;

import edu.ucsal.bbm.BattleBomb;
import edu.ucsal.bbm.team.Team;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@RequiredArgsConstructor
public final class Player implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final UUID gameId;

    private final UUID uniqueId;

    private final String name;

    private float health;

    private long specialChargerMillis;

    private Team team;

    public boolean isAlive() {
        return this.health > 0.0F;
    }

    public boolean hasTeam() {
        return this.team != null;
    }

    public void die() {
        this.health = 0.0F;
    }

    public String toJson() {
        return BattleBomb.GSON.toJson(this);
    }

}