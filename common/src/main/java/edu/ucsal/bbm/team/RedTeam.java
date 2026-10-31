package edu.ucsal.bbm.team;

import edu.ucsal.bbm.util.Position;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;

import static edu.ucsal.bbm.BattleBomb.SCREEN_HEIGHT;
import static edu.ucsal.bbm.BattleBomb.SCREEN_WIDTH;

@Getter
public final class RedTeam implements Team, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final byte imageId;

    private final String name;
    private final String color;

    private final Position mapPosition;
    private final Position healthPosition;

    public RedTeam() {
        this.imageId = 1;
        this.name = "Vermelho";
        this.color = "#904E4E";
        this.mapPosition = new Position(SCREEN_WIDTH - 150.0F, SCREEN_HEIGHT / 2.0F, 90.0F);
        this.healthPosition = new Position(SCREEN_WIDTH - 180.0F, 20.0F);
    }

}