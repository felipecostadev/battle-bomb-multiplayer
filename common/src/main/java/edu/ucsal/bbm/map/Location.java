package edu.ucsal.bbm.map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public final class Location {

    private float x;
    private float y;
    private float z;

    private Direction direction;

}