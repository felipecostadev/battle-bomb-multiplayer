package edu.ucsal.bbm.util;

import java.io.Serial;
import java.io.Serializable;

public record Pair<L, R>(L left, R right) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

}