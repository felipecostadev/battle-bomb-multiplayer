package edu.ucsal.bbm;

import java.io.Serial;
import java.io.Serializable;

public record BattleBombPair<L, R>(L left, R right) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

}