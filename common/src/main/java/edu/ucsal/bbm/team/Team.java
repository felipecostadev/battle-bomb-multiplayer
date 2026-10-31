package edu.ucsal.bbm.team;

import edu.ucsal.bbm.util.Position;

public interface Team {

    byte getImageId();

    String getName();

    String getColor();

    Position getMapPosition();

    Position getHealthPosition();

}