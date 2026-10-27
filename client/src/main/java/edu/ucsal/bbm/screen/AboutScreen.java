package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.element.Element;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;

public final class AboutScreen implements Screen {

    private final VBox root = new VBox(20);

    public AboutScreen(ScreenService screenService) {

        root.setAlignment(Pos.CENTER);
        root.setStyle(Element.BACKGROUND);
        root.setMaxWidth(900);

        final var title = title();

        final var about = Element.createText("SOBRE", 48);

        final var project = Element.createText("Battle Bomb Multiplayer é um jogo de duelo entre canhões (baseado nos títulos: Asteroids - 1979, Battle City - 1985) desenvolvido na Universidade Católica do Salvador para a disciplina de Sistemas Distribuídos usando protocolos de comunicação remota (RMI/gRPC) no Java 25.", 22);

        final var students = Element.createText("\nAlunos:\n- Kaique Silva Aquino\n- Felipe Costa Gomes Menezes", 22);

        final var button = Element.createButton("VOLTAR", screenService::showMain);

        root.getChildren().addAll(title, about, project, students, button);

        root.setPadding(new Insets(0, 190, 0, 190));

    }

    @Override
    public Parent root() {
        return root;
    }

    private Node title() {

        final var resourceAsStream = getClass().getResourceAsStream("/ucsal.png");

        if (resourceAsStream == null)
            return Element.createText("UCSAL", 48);

        final var imageView = new ImageView(new Image(resourceAsStream));

        imageView.setFitWidth(280);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(false);

        return imageView;

    }

}