package edu.ucsal.bbm.screen;

import javafx.scene.Parent;
import javafx.scene.Scene;

public interface Screen {

    Parent root();

    default void show(Scene scene) {

    }

    default void hide() {

    }

}