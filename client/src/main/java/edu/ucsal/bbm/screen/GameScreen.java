package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBomb;
import edu.ucsal.bbm.BattleBombGame;
import edu.ucsal.bbm.BattleBombPlayerService;
import edu.ucsal.bbm.BattleBombServerService;
import edu.ucsal.bbm.BattleBombServices;
import edu.ucsal.bbm.BattleBombTimer;
import edu.ucsal.bbm.entity.Player;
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

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.logging.Level;

import static edu.ucsal.bbm.BattleBomb.SCREEN_HEIGHT;
import static edu.ucsal.bbm.BattleBomb.SCREEN_WIDTH;
import static edu.ucsal.bbm.BattleBombClientApp.TANK_IMAGES;
import static edu.ucsal.bbm.BattleBombClientApp.TANK_SIZE;

public final class GameScreen implements Screen {

    private static final long POLL_INTERVAL_MILLIS = 100;

    private final ScreenService screenManager;
    private final UUID gameId;
    private final UUID playerId;
    private final StackPane root;
    private final GraphicsContext graphicsContext;
    private final BattleBombTimer gameLoop;
    private final ChatDialog chatDialog;
    private final ScheduledExecutorService networkExecutor;
    private final GameStatePoller statePoller;
    private final PlayerCommandDispatcher commandDispatcher;
    private final AtomicReference<Map<UUID, Player>> pendingMovement = new AtomicReference<>(Map.of());

    private Scene scene;

    public GameScreen(ScreenService screenManager, UUID gameId, UUID playerId) {
        this(screenManager, gameId, playerId,
                service(BattleBombServices::serverService),
                service(BattleBombServices::playerService),
                newNetworkExecutor());
    }

    GameScreen(
            ScreenService screenManager,
            UUID gameId,
            UUID playerId,
            Supplier<BattleBombServerService> serverService,
            Supplier<BattleBombPlayerService> playerService,
            ScheduledExecutorService networkExecutor) {
        this.screenManager = screenManager;
        this.gameId = gameId;
        this.playerId = playerId;
        this.networkExecutor = networkExecutor;
        this.statePoller = new GameStatePoller(
                () -> fetchState(serverService.get(), playerService.get()),
                networkExecutor,
                POLL_INTERVAL_MILLIS,
                error -> BattleBomb.LOGGER.log(Level.SEVERE, "Erro ao atualizar estado.", error));
        this.commandDispatcher = new PlayerCommandDispatcher(
                playerService,
                networkExecutor,
                error -> BattleBomb.LOGGER.log(Level.SEVERE, "Erro ao enviar comando.", error));

        final var canvas = new Canvas(SCREEN_WIDTH, SCREEN_HEIGHT);
        this.graphicsContext = canvas.getGraphicsContext2D();
        this.chatDialog = new ChatDialog(this::sendChatMessage);
        this.root = new StackPane(canvas, chatDialog);
        this.gameLoop = new BattleBombTimer(() -> draw(graphicsContext));

        StackPane.setAlignment(chatDialog, Pos.BOTTOM_LEFT);
        StackPane.setMargin(chatDialog, new Insets(0, 0, 20, 20));
    }

    private static <T> Supplier<T> service(CheckedSupplier<T> supplier) {
        return () -> {
            try {
                return supplier.get();
            } catch (Exception e) {
                throw new IllegalStateException("Servico remoto indisponivel.", e);
            }
        };
    }

    private static ScheduledExecutorService newNetworkExecutor() {
        return Executors.newSingleThreadScheduledExecutor(runnable -> {
            final var thread = new Thread(runnable, "battle-bomb-game-network");
            thread.setDaemon(true);
            return thread;
        });
    }

    private GameStatePoller.Snapshot fetchState(
            BattleBombServerService serverService,
            BattleBombPlayerService playerService) throws Exception {
        final BattleBombGame game = serverService.getGame(gameId);
        if (game == null)
            return GameStatePoller.Snapshot.empty();

        final var players = new ArrayList<Player>();
        for (final UUID id : game.getPlayers()) {
            final var player = playerService.getPlayer(id);
            if (player != null)
                players.add(player);
        }
        return new GameStatePoller.Snapshot(game, players);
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
        statePoller.start();
        gameLoop.start();
    }

    @Override
    public void hide() {
        statePoller.stop();
        networkExecutor.shutdownNow();
        gameLoop.stop();
        if (scene != null) {
            scene.setOnKeyPressed(null);
            scene.setOnMousePressed(null);
        }
    }

    private void sendChatMessage(String message) {
        final var author = statePoller.snapshot().players().stream()
                .filter(player -> playerId.equals(player.getUniqueId()))
                .map(Player::getName)
                .findFirst()
                .orElse("Jogador");
        chatDialog.addMessage(author, message);
    }

    private void registerKeyboard(Scene scene) {
        scene.setOnKeyPressed(event -> {
            if (chatDialog.isOpen())
                return;

            final var code = event.getCode();
            if (code == KeyCode.ENTER) {
                chatDialog.open();
                return;
            }
            if (code == KeyCode.ESCAPE) {
                screenManager.showMain();
                return;
            }

            final var player = statePoller.snapshot().players().stream()
                    .filter(candidate -> playerId.equals(candidate.getUniqueId()))
                    .findFirst()
                    .orElse(null);
            if (player == null || player.getTeam() == null)
                return;

            final var position = player.getTeam().getMapPosition();
            switch (code) {
                case W, UP -> position.subtract(0.0F, 5.0F, 0.0F);
                case A, LEFT -> position.subtract(5.0F, 0.0F, 0.0F);
                case S, DOWN -> position.add(0.0F, 5.0F, 0.0F);
                case D, RIGHT -> position.add(5.0F, 0.0F, 0.0F);
                case Q -> position.subtract(0.0F, 0.0F, 5.0F);
                case SPACE -> position.add(0.0F, 0.0F, 5.0F);
                default -> { return; }
            }

            commandDispatcher.submit(playerId, code);
        });
    }

    private void registerMouse(Scene scene) {
        scene.setOnMousePressed(event -> {
            if (chatDialog.isOpen())
                return;
            switch (event.getButton()) {
                case PRIMARY -> { }
                case SECONDARY -> { }
            }
        });
    }

    private void draw(GraphicsContext graphicsContext) {
        graphicsContext.setFill(Color.BLACK);
        graphicsContext.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        for (final var player : statePoller.snapshot().players()) {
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

    @FunctionalInterface
    private interface CheckedSupplier<T> {
        T get() throws Exception;
    }
}
