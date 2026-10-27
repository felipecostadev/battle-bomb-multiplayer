package edu.ucsal.bbm.client;

import edu.ucsal.bbm.screen.ScreenService;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public final class ClientApp extends Application {

    public static void boot() {
        launch();
    }

    @Override
    public void start(Stage stage) {

        final var resourceAsStream = getClass().getResourceAsStream("/icon.png");

        if (resourceAsStream != null)
            stage.getIcons().add(new Image(resourceAsStream));

        final var screenManager = new ScreenService();

        stage.setTitle("Battle Bomb Multiplayer");
        stage.setScene(screenManager.getScene());
        stage.setResizable(false);
        stage.show();

        screenManager.showMain();

    }

}