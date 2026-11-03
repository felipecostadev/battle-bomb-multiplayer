package edu.ucsal.bbm;

import edu.ucsal.bbm.element.Element;
import edu.ucsal.bbm.screen.ScreenService;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

public final class BattleBombClientApp extends Application {

    public static final double TANK_SIZE = 64;

    public static final Map<Byte, Image> TANK_IMAGES = new HashMap<>();

    public static void boot(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {

        final var blueTank = Element.loadImage("/tank_blue.png");

        if (blueTank != null)
            TANK_IMAGES.put((byte) 0, blueTank);

        final var redTank = Element.loadImage("/tank_red.png");

        if (redTank != null)
            TANK_IMAGES.put((byte) 1, redTank);

        final var image = Element.loadImage("/icon.png");

        if (image != null)
            stage.getIcons().add(image);

        final var screenManager = new ScreenService();

        stage.setTitle("Battle Bomb Multiplayer");
        stage.setScene(screenManager.getScene());
        stage.setResizable(false);
        stage.show();

        screenManager.showMain();

    }

}