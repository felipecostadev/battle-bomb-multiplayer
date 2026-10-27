package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBomb;
import edu.ucsal.bbm.BattleBombServerService;
import edu.ucsal.bbm.element.Element;
import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.rmi.registry.LocateRegistry;
import java.util.logging.Level;

public final class PlayScreen implements Screen {

    private final VBox root = new VBox(20);

    private final TextField nickField = Element.createField("seu nome", 16);

    private final Label statusLabel = Element.createText("", 20);

    private final ScreenService screenService;

    public PlayScreen(ScreenService screenService) {

        this.screenService = screenService;

        root.setAlignment(Pos.CENTER);
        root.setStyle(Element.BACKGROUND);

        final var enterName = Element.createText("DIGITE SEU NOME", 40);

        final var searchMatch = Element.createButton("PROCURAR PARTIDA", this::searchMatch);

        final var back = Element.createButton("VOLTAR", () -> {

            statusLabel.setText("");

            screenService.showMain();

        });

        root.getChildren().addAll(enterName, nickField, statusLabel, searchMatch, back);

    }

    private void searchMatch() {

        final var name = nickField.getText().trim();

        if (name.isEmpty()) {
            statusLabel.setText("Digite um nick para continuar.");
            return;
        }

        final var delay = new PauseTransition(Duration.seconds(0.5D));

        statusLabel.setText("Procurando partida...");

        try {

            final var registry = LocateRegistry.getRegistry("localhost", 1099);

            final var battleBombServerService = (BattleBombServerService) registry.lookup("BattleBombServerService");

            final var battleBombPair = battleBombServerService.registerPlayer(name);

            delay.setOnFinished(ignore -> {

                statusLabel.setText("");

                screenService.showGame(battleBombPair.right());

            });

        } catch (Exception e) {

            BattleBomb.LOGGER.log(Level.SEVERE, "Error find match.", e);

            statusLabel.setText("Nenhum servidor encontrado!");

            delay.setOnFinished(ignore -> statusLabel.setText(""));

        }

        delay.play();

    }

    @Override
    public Parent root() {
        return root;
    }

}