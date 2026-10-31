package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBombGame;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import lombok.Getter;

import java.util.UUID;

import static edu.ucsal.bbm.BattleBomb.SCREEN_HEIGHT;
import static edu.ucsal.bbm.BattleBomb.SCREEN_WIDTH;

public final class ScreenService {

    @Getter
    private final Scene scene;

    private Screen screen;

    private MainScreen mainScreen;

    private AboutScreen aboutScreen;

    private PlayScreen playScreen;

    public ScreenService() {
        this.scene = new Scene(new StackPane(), SCREEN_WIDTH, SCREEN_HEIGHT);
    }

    public void show(Screen next) {

        if (screen != null)
            screen.hide();

        screen = next;

        scene.setRoot(next.root());

        next.show(scene);

    }

    public void showMain() {

        if (mainScreen == null)
            mainScreen = new MainScreen(this);

        show(mainScreen);

    }

    public void showAbout() {

        if (aboutScreen == null)
            aboutScreen = new AboutScreen(this);

        show(aboutScreen);

    }

    public void showPlay() {

        if (playScreen == null)
            playScreen = new PlayScreen(this);

        show(playScreen);

    }

    public void showGame(BattleBombGame battleBombGame, UUID uniqueId) {
        show(new GameScreen(this, battleBombGame, uniqueId));
    }

}