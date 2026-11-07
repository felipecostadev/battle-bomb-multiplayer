package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBomb;
import edu.ucsal.bbm.BattleBombServices;
import edu.ucsal.bbm.BattleBombTimer;
import edu.ucsal.bbm.dialog.ChatDialog;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.UUID;
import java.util.logging.Level;

import static edu.ucsal.bbm.BattleBomb.SCREEN_HEIGHT;
import static edu.ucsal.bbm.BattleBomb.SCREEN_WIDTH;
import static edu.ucsal.bbm.BattleBombClientApp.TANK_IMAGES;
import static edu.ucsal.bbm.BattleBombClientApp.TANK_SIZE;

public final class GameScreen implements Screen {

    private final ScreenService screenManager;

    private final UUID gameId;
    private final UUID playerId;

    private final StackPane root;
    private final GraphicsContext graphicsContext;
    private final BattleBombTimer gameLoop;
    private final ChatDialog chatDialog;

    private Scene scene;

    public GameScreen(ScreenService screenManager, UUID gameId, UUID playerId) {
        this.screenManager = screenManager;
        this.gameId = gameId;
        this.playerId = playerId;

        final var canvas = new Canvas(SCREEN_WIDTH, SCREEN_HEIGHT);

        this.graphicsContext = canvas.getGraphicsContext2D();
        this.chatDialog = new ChatDialog(this::sendChatMessage);
        this.root = new StackPane(canvas, chatDialog);
        this.gameLoop = new BattleBombTimer(() -> draw(graphicsContext));

        StackPane.setAlignment(chatDialog, Pos.BOTTOM_LEFT);
        StackPane.setMargin(chatDialog, new Insets(0, 0, 20, 20));

    }

    @Override
    public Parent root() {
        return root;
    }

    @Override
    public void show(Scene scene) {
        this.scene = scene;

        registerKeyboard(scene);
        registerMouse(scene);

        gameLoop.start();

    }

    @Override
    public void hide() {

        gameLoop.stop();

        if (scene != null) {
            scene.setOnKeyPressed(null);
            scene.setOnMousePressed(null);
        }

    }

    private void sendChatMessage(String message) {

        try {

            final var player = BattleBombServices.playerService().getPlayer(playerId);

            if (player == null)
                return;

            chatDialog.addMessage(player.getName(), message);

        } catch (Exception e) {
            BattleBomb.LOGGER.log(Level.SEVERE, "Error sending chat message", e);
        }

    }

    private void registerKeyboard(Scene scene) {

        scene.setOnKeyPressed(event -> {

            if (chatDialog.isOpen())
                return;

            final var code = event.getCode();

            if (code == KeyCode.ENTER)
                chatDialog.open();

            try {

                final var playerService = BattleBombServices.playerService();
                final var player = playerService.getPlayer(playerId);

                if (player == null)
                    return;

                final var team = player.getTeam();

                if (team == null)
                    return;

                final var mapPosition = team.getMapPosition();

                if (code == KeyCode.W || code == KeyCode.UP)
                    mapPosition.subtract(0.0F, 5.0F, 0.0F); // TODO: ir para cima

                if (code == KeyCode.A || code == KeyCode.LEFT)
                    mapPosition.subtract(5.0F, 0.0F, 0.0F); // TODO: ir para a esquerda

                if (code == KeyCode.S || code == KeyCode.DOWN)
                    mapPosition.add(0.0F, 5.0F, 0.0F); // TODO: ir para baixo

                if (code == KeyCode.D || code == KeyCode.RIGHT)
                    mapPosition.add(5.0F, 0.0F, 0.0F); // TODO: ir para a direita

                if (code == KeyCode.Q)
                    mapPosition.subtract(0.0F, 0.0F, 5.0F);

                if (code == KeyCode.SPACE)
                    mapPosition.add(0.0F, 0.0F, 5.0F);

                playerService.updatePlayer(player);

            } catch (Exception e) {
                BattleBomb.LOGGER.log(Level.SEVERE, "Error.", e);
            }

            if (code == KeyCode.ESCAPE)
                screenManager.showMain();

        });

    }

    private void registerMouse(Scene scene) {

        scene.setOnMousePressed(event -> {

            if (chatDialog.isOpen())
                return;

            switch (event.getButton()) {

                case PRIMARY -> {

                    // TODO: atirar

                }

                case SECONDARY -> {

                    // TODO: soltar o especial

                }

            }

        });

    }

    private void draw(GraphicsContext graphicsContext) {

        graphicsContext.setFill(Color.BLACK);
        graphicsContext.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        try {

            final var game = BattleBombServices.serverService().getGame(gameId);

            if (game == null)
                return;

            final var playerService = BattleBombServices.playerService();

            for (final var uniqueId : game.getPlayers()) {

                final var player = playerService.getPlayer(uniqueId);

                if (player == null)
                    continue;

                final var team = player.getTeam();

                if (team == null)
                    continue;

                final var mapPosition = team.getMapPosition();

                final var healthPosition = team.getHealthPosition();

                createTank(graphicsContext, mapPosition.getX(), mapPosition.getY(), mapPosition.getAngle(), team.getImageId(), Color.web(team.getColor()));

                createHealthBar(graphicsContext, healthPosition.getX(), healthPosition.getY(), player.getHealth());

                graphicsContext.setFill(Color.WHITE);
                graphicsContext.setFont(Font.font(16));
                graphicsContext.fillText(player.getName(), healthPosition.getX(), 55);

            }

        } catch (Exception e) {
            BattleBomb.LOGGER.log(Level.SEVERE, "Error.", e);
        }

    }

    private void createTank(GraphicsContext graphicsContext, float x, float y, float angle, byte imageId, Color fallback) {

        graphicsContext.save();
        graphicsContext.translate(x, y);
        graphicsContext.rotate(angle + 90);

        final var image = TANK_IMAGES.get(imageId);

        if (image != null) {

            final var width = TANK_SIZE;
            final var height = TANK_SIZE * image.getHeight() / image.getWidth();

            graphicsContext.drawImage(image, -width / 2, -height / 2, width, height);

        } else {

            graphicsContext.setFill(fallback);
            graphicsContext.fillRect(-20, -20, 40, 40);
            graphicsContext.setFill(Color.WHITE);
            graphicsContext.fillRect(-4, -36, 8, 30);

        }

        graphicsContext.restore();
    }

    private void createHealthBar(GraphicsContext graphicsContext, float x, float y, float health) {
        graphicsContext.setFill(Color.WHITE);
        graphicsContext.fillRect(x, y, 160, 16);
        graphicsContext.setFill(Color.RED);
        graphicsContext.fillRect(x, y, 160 * health / 10.0F, 16);
        graphicsContext.setFill(Color.BLACK);
        graphicsContext.setFont(Font.font(12));
        graphicsContext.fillText(String.valueOf(health), x + 70, y + 12);
    }

}