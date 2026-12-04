package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBomb;
import edu.ucsal.bbm.BattleBombServices;
import edu.ucsal.bbm.element.Element;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.concurrent.Executors;
import java.util.logging.Level;

public final class PlayScreen implements Screen {

    private final VBox root = new VBox(20);

    private final TextField nickField = Element.createField("seu nome", 16);

    private final Label statusLabel = Element.createText("", 20);

    private final ScreenService screenService;
    private MatchmakingWorker matchmakingWorker;
    private boolean visible;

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
        if (matchmakingWorker == null)
            return;
        final var name = nickField.getText().trim();
        if (name.isEmpty()) {
            statusLabel.setText("Digite um nick para continuar.");
            return;
        }
        statusLabel.setText("Procurando partida...");
        if (!matchmakingWorker.search(name))
            statusLabel.setText("Já procurando...");
    }

    @Override
    public void show(Scene scene) {
        this.visible = true;
        this.matchmakingWorker = new MatchmakingWorker(
                Executors.newSingleThreadExecutor(runnable -> {
                    final var thread = new Thread(runnable, "battle-bomb-matchmaking");
                    thread.setDaemon(true);
                    return thread;
                }),
                () -> {
                    try {
                        return BattleBombServices.playerService();
                    } catch (Exception e) {
                        throw new IllegalStateException("Unable to resolve player service", e);
                    }
                },
                Platform::runLater,
                pair -> {
                    if (!visible)
                        return;
                    statusLabel.setText("");
                    screenService.showGame(pair.right().getUniqueId(), pair.left().getUniqueId());
                },
                error -> {
                    BattleBomb.LOGGER.log(Level.SEVERE, "Error find match.", error);
                    if (visible)
                        statusLabel.setText("Nenhum servidor encontrado!");
                });
        matchmakingWorker.start();
    }

    @Override
    public Parent root() {
        return root;
    }

    @Override
    public void hide() {
        visible = false;
        if (matchmakingWorker != null)
            matchmakingWorker.stop();
    }

}