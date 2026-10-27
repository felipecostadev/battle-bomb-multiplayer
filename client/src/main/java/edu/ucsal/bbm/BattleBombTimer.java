package edu.ucsal.bbm;

import javafx.animation.AnimationTimer;

public final class BattleBombTimer extends AnimationTimer {

    private final Runnable runnable;

    public BattleBombTimer(Runnable runnable) {
        this.runnable = runnable;
    }

    @Override
    public void handle(long now) {
        runnable.run();
    }

}