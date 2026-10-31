package edu.ucsal.bbm.team;

import edu.ucsal.bbm.util.Position;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;

import static edu.ucsal.bbm.BattleBomb.SCREEN_HEIGHT;

@Getter
public final class BlueTeam implements Team, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final byte imageId;

    private final String name;
    private final String color;

    private final Position mapPosition;
    private final Position healthPosition;

    public BlueTeam() {
        this.imageId = 0;
        this.name = "Azul";
        this.color = "#4E6890";
        this.mapPosition = new Position(150.0F, SCREEN_HEIGHT / 2.0F, -90.0F);
        this.healthPosition = new Position(20.0F, 20.0F);
    }

}