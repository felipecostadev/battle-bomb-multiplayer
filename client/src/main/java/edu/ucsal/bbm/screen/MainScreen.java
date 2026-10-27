package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.element.Element;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public final class MainScreen implements Screen {

    private final VBox root = new VBox(18);

    public MainScreen(ScreenService screenService) {

        root.setAlignment(Pos.CENTER);
        root.setStyle(Element.BACKGROUND);

        final var title = title();

        final var play = Element.createButton("JOGAR", screenService::showPlay);

        final var about = Element.createButton("SOBRE", screenService::showAbout);

        final var exit = Element.createButton("FECHAR", Platform::exit);

        root.getChildren().addAll(title, play, about, exit);

    }

    @Override
    public Parent root() {
        return root;
    }

    private Node title() {

        final var resourceAsStream = getClass().getResourceAsStream("/logo.png");

        if (resourceAsStream == null)
            return Element.createText("BATTLE BOMB", 72);

        final var imageView = new ImageView(new Image(resourceAsStream));

        imageView.setFitWidth(640);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(false);

        return imageView;

    }

}