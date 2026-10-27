package edu.ucsal.bbm.entity;

import edu.ucsal.bbm.BattleBomb;
import edu.ucsal.bbm.map.Location;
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

    private Location location;

    public boolean isAlive() {
        return this.health > 0.0F;
    }

    public void die() {
        this.health = 0.0F;
    }

    public String toJson() {
        return BattleBomb.GSON.toJson(this);
    }

}