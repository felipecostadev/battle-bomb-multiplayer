package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBombGame;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import lombok.Getter;

public final class ScreenService {

    public static final int LARGURA = 1280;
    public static final int ALTURA = 720;

    @Getter
    private final Scene scene;

    private Screen screen;

    private MainScreen mainScreen;

    private AboutScreen aboutScreen;

    private PlayScreen playScreen;

    public ScreenService() {
        this.scene = new Scene(new StackPane(), LARGURA, ALTURA);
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

    public void showGame(BattleBombGame battleBombGame) {
        show(new GameScreen(this, battleBombGame));
    }

}