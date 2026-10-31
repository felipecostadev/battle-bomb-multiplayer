package edu.ucsal.bbm.util;

import edu.ucsal.bbm.BattleBomb;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@AllArgsConstructor
public final class Position implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private float x;
    private float y;

    private float angle;

    public Position(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void add(float x, float y, float angle) {
        this.x += x;
        this.y += y;
        this.angle += angle;
    }

    public void subtract(float x, float y, float angle) {
        this.x -= x;
        this.y -= y;
        this.angle -= angle;
    }

    public String toJson() {
        return BattleBomb.GSON.toJson(this);
    }

}