package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.*;
import edu.ucsal.bbm.dialog.ChatDialog;
import edu.ucsal.bbm.entity.Bullet;
import edu.ucsal.bbm.entity.Player;
import edu.ucsal.bbm.util.Position;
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
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Supplier;
import java.util.logging.Level;

import static edu.ucsal.bbm.BattleBomb.SCREEN_HEIGHT;
import static edu.ucsal.bbm.BattleBomb.SCREEN_WIDTH;
import static edu.ucsal.bbm.BattleBombClientApp.TANK_IMAGES;
import static edu.ucsal.bbm.BattleBombClientApp.TANK_SIZE;

public final class GameScreen implements Screen {

    private static final long MOVE_INTERVAL_NANOS = 33_000_000L;
    private static final long POLL_INTERVAL_MILLIS = 100;
    private static final double ARENA_X = 28;
    private static final double ARENA_Y = 100;
    private static final double ARENA_WIDTH = SCREEN_WIDTH - ARENA_X * 2;
    private static final double ARENA_HEIGHT = 580;
    private static final Color BACKGROUND_COLOR = Color.web("#101719");
    private static final Color ARENA_COLOR = Color.web("#27382F");
    private static final Color ARENA_TILE_COLOR = Color.web("#2C3F34");
    private static final Color ARENA_GRID_COLOR = Color.web("#35483B");
    private static final Color HUD_COLOR = Color.web("#172124");
    private static final Color BLUE_COLOR = Color.web("#55A9E8");
    private static final Color RED_COLOR = Color.web("#E66A59");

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
    private final ShotCommandDispatcher shotCommandDispatcher;
    private final PlayerMovementPrediction movementPrediction = new PlayerMovementPrediction();

    private Scene scene;

    private long lastMoveSentNanos;

    private final Set<KeyCode> pressedKeys = EnumSet.noneOf(KeyCode.class);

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
                error -> {
                    movementPrediction.clear();
                    BattleBomb.LOGGER.log(Level.SEVERE, "Erro ao enviar comando.", error);
                });
        this.shotCommandDispatcher = new ShotCommandDispatcher(
                serverService,
                networkExecutor,
                error -> BattleBomb.LOGGER.log(Level.SEVERE, "Erro ao disparar.", error));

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

    private GameStatePoller.Snapshot fetchState(BattleBombServerService serverService, BattleBombPlayerService playerService) throws Exception {

        final var game = serverService.getGame(gameId);

        if (game == null)
            return GameStatePoller.Snapshot.empty();

        final var players = new ArrayList<Player>();

        for (final var id : game.getPlayers()) {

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
            scene.setOnKeyReleased(null);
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

            final var game = statePoller.snapshot().game();

            if (game.getState() == BattleBombGameState.WAITING)
                return;

            final var code = event.getCode();

            if (code == KeyCode.ENTER) {
                pressedKeys.clear();
                chatDialog.open();
                return;
            }

            if (code == KeyCode.ESCAPE) {
                screenManager.showMain();
                return;
            }

            if (PlayerCommandDispatcher.isMovementKey(code))
                pressedKeys.add(code);

        });

        scene.setOnKeyReleased(event -> pressedKeys.remove(event.getCode()));
    }

    private void registerMouse(Scene scene) {
        scene.setOnMousePressed(event -> {
            if (chatDialog.isOpen())
                return;
            switch (event.getButton()) {
                case PRIMARY -> shotCommandDispatcher.submit(gameId, playerId);
                case SECONDARY -> {
                }
            }
        });
    }

    private void sendHeldMovement() {
        if (pressedKeys.isEmpty())
            return;

        final var window = scene == null ? null : scene.getWindow();

        if (chatDialog.isOpen() || (window != null && !window.isFocused())) {
            pressedKeys.clear();
            return;
        }

        final var now = System.nanoTime();

        if (now - lastMoveSentNanos < MOVE_INTERVAL_NANOS)
            return;

        lastMoveSentNanos = now;

        final var player = statePoller.snapshot().players().stream()
                .filter(candidate -> playerId.equals(candidate.getUniqueId()))
                .findFirst()
                .orElse(null);

        if (player == null || player.getTeam() == null)
            return;

        final var keys = EnumSet.copyOf(pressedKeys);

        movementPrediction.predict(player.getTeam().getPosition(), keys);
        commandDispatcher.submit(playerId, keys);

    }

    private void draw(GraphicsContext graphicsContext) {

        sendHeldMovement();

        drawArena(graphicsContext);
        drawHud(graphicsContext);

        final var snapshot = statePoller.snapshot();
        if (snapshot.game() != null) {
            for (final var bullet : snapshot.game().getBullets())
                createBullet(graphicsContext, bullet);
        }

        for (final var player : snapshot.players()) {
            final var team = player.getTeam();
            if (team == null)
                continue;

            final Position authoritativePosition = team.getPosition();
            final var mapPosition = playerId.equals(player.getUniqueId())
                    ? movementPrediction.resolve(authoritativePosition)
                    : authoritativePosition;
            createTank(graphicsContext, mapPosition.getX(), mapPosition.getY(), mapPosition.getAngle(), team.getImageId(), Color.web(team.getColor()));
        }

        drawControls(graphicsContext);
    }

    private void createBullet(GraphicsContext graphicsContext, Bullet bullet) {
        graphicsContext.save();
        graphicsContext.setStroke(Color.web("#FFF1A8"));
        graphicsContext.setLineWidth(4);
        graphicsContext.strokeLine(
                bullet.getX() - bullet.getVelocityX() * 0.025,
                bullet.getY() - bullet.getVelocityY() * 0.025,
                bullet.getX(),
                bullet.getY());
        graphicsContext.setFill(Color.web("#FFD85A"));
        graphicsContext.fillOval(bullet.getX() - 6, bullet.getY() - 6, 12, 12);
        graphicsContext.restore();
    }

    private void drawArena(GraphicsContext graphicsContext) {
        graphicsContext.setFill(BACKGROUND_COLOR);
        graphicsContext.fillRect(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        graphicsContext.setFill(ARENA_COLOR);
        graphicsContext.fillRect(ARENA_X, ARENA_Y, ARENA_WIDTH, ARENA_HEIGHT);

        graphicsContext.save();
        graphicsContext.beginPath();
        graphicsContext.rect(ARENA_X, ARENA_Y, ARENA_WIDTH, ARENA_HEIGHT);
        graphicsContext.closePath();
        graphicsContext.clip();

        final var tileSize = 48;
        final var columns = (int) Math.ceil(ARENA_WIDTH / tileSize);
        final var rows = (int) Math.ceil(ARENA_HEIGHT / tileSize);
        graphicsContext.setFill(ARENA_TILE_COLOR);
        for (var row = 0; row < rows; row++) {
            for (var column = 0; column < columns; column++) {
                if ((row + column) % 2 == 0)
                    graphicsContext.fillRect(ARENA_X + column * tileSize, ARENA_Y + row * tileSize, tileSize, tileSize);
            }
        }

        graphicsContext.setStroke(ARENA_GRID_COLOR);
        graphicsContext.setLineWidth(1);
        for (var x = ARENA_X; x <= ARENA_X + ARENA_WIDTH; x += tileSize)
            graphicsContext.strokeLine(x, ARENA_Y, x, ARENA_Y + ARENA_HEIGHT);
        for (var y = ARENA_Y; y <= ARENA_Y + ARENA_HEIGHT; y += tileSize)
            graphicsContext.strokeLine(ARENA_X, y, ARENA_X + ARENA_WIDTH, y);

        graphicsContext.setStroke(Color.web("#405347"));
        graphicsContext.setLineWidth(2);
        graphicsContext.strokeOval(SCREEN_WIDTH / 2.0 - 44, ARENA_Y + ARENA_HEIGHT / 2.0 - 44, 88, 88);
        graphicsContext.strokeLine(SCREEN_WIDTH / 2.0, ARENA_Y + 18, SCREEN_WIDTH / 2.0, ARENA_Y + ARENA_HEIGHT - 18);
        graphicsContext.restore();

        graphicsContext.setStroke(Color.web("#718477"));
        graphicsContext.setLineWidth(3);
        graphicsContext.strokeRect(ARENA_X, ARENA_Y, ARENA_WIDTH, ARENA_HEIGHT);
    }

    private void drawHud(GraphicsContext graphicsContext) {
        graphicsContext.setFill(BACKGROUND_COLOR);
        graphicsContext.fillRect(0, 0, SCREEN_WIDTH, 84);

        Player bluePlayer = null;
        Player redPlayer = null;
        for (final var player : statePoller.snapshot().players()) {
            if (player.getTeam() == null)
                continue;
            if (player.getTeam().getImageId() == 0)
                bluePlayer = player;
            else
                redPlayer = player;
        }

        drawPlayerCard(graphicsContext, 24, "AZUL", bluePlayer, BLUE_COLOR);
        drawPlayerCard(graphicsContext, SCREEN_WIDTH - 384, "VERMELHO", redPlayer, RED_COLOR);

        graphicsContext.save();
        graphicsContext.setFill(Color.web("#E9E3C9"));
        graphicsContext.setFont(Font.font("Monospaced", FontWeight.BOLD, 25));
        graphicsContext.setTextAlign(TextAlignment.CENTER);
        graphicsContext.fillText("BATTLE BOMB", SCREEN_WIDTH / 2.0, 34);
        graphicsContext.setFill(Color.web("#A7B7A9"));
        graphicsContext.setFont(Font.font("Monospaced", FontWeight.BOLD, 12));
        graphicsContext.fillText(gameStatus(), SCREEN_WIDTH / 2.0, 59);
        graphicsContext.restore();
    }

    private void drawPlayerCard(GraphicsContext graphicsContext, double x, String teamName, Player player, Color accent) {
        final var y = 10.0;
        final var width = 360.0;
        final var height = 66.0;

        graphicsContext.save();
        graphicsContext.setFill(HUD_COLOR);
        graphicsContext.fillRect(x, y, width, height);
        graphicsContext.setStroke(accent);
        graphicsContext.setLineWidth(2);
        graphicsContext.strokeRect(x, y, width, height);
        graphicsContext.setFill(accent);
        graphicsContext.fillRect(x, y, 5, height);

        graphicsContext.setFont(Font.font("Monospaced", FontWeight.BOLD, 13));
        graphicsContext.fillText(teamName, x + 15, y + 23);
        graphicsContext.setFill(Color.web("#E9E3C9"));
        graphicsContext.setFont(Font.font("Monospaced", FontWeight.BOLD, 14));
        graphicsContext.fillText(player == null ? "AGUARDANDO JOGADOR" : player.getName(), x + 105, y + 23, 235);

        final var barX = x + 15;
        final var barY = y + 39;
        final var barWidth = width - 30;
        graphicsContext.setFill(Color.web("#344143"));
        graphicsContext.fillRect(barX, barY, barWidth, 13);
        if (player != null) {
            final var health = Math.max(0.0F, Math.min(10.0F, player.getHealth()));
            graphicsContext.setFill(accent);
            graphicsContext.fillRect(barX, barY, barWidth * health / 10.0F, 13);
            graphicsContext.setFill(Color.WHITE);
            graphicsContext.setFont(Font.font("Monospaced", FontWeight.BOLD, 11));
            graphicsContext.fillText(Math.round(health) + " HP", x + width - 64, y + 35);
        }
        graphicsContext.restore();
    }

    private String gameStatus() {
        final var snapshot = statePoller.snapshot();
        final var game = snapshot.game();

        if (game == null)
            return "CONECTANDO...";

        final var durationTime = game.getDurationTime();

        return switch (game.getState()) {
            case WAITING -> "AGUARDANDO JOGADOR";
            case MIDDLE_GAME -> "DUELO EM ANDAMENTO";
            case END_GAME -> snapshot.players().stream()
                    .filter(Player::isAlive)
                    .map(Player::getName)
                    .findFirst()
                    .map(name -> "VITÓRIA: " + name + " (" + durationTime + "s)")
                    .orElse("FIM DE JOGO");
        };
    }

    private void drawControls(GraphicsContext graphicsContext) {
        graphicsContext.save();
        graphicsContext.setFill(Color.web("#A7B7A9"));
        graphicsContext.setFont(Font.font("Monospaced", FontWeight.BOLD, 12));
        graphicsContext.setTextAlign(TextAlignment.CENTER);
        graphicsContext.fillText("WASD / SETAS: MOVER         C / V: GIRAR     CLIQUE ESQUERDO: ATIRAR     ENTER: CHAT     ESC: MENU",
                SCREEN_WIDTH / 2.0, SCREEN_HEIGHT - 10);
        graphicsContext.restore();
    }

    private void createTank(GraphicsContext graphicsContext, float x, float y, float angle, byte imageId, Color fallback) {
        graphicsContext.save();
        graphicsContext.translate(x, y);
        graphicsContext.rotate(angle - 90);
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

    @FunctionalInterface
    private interface CheckedSupplier<T> {
        T get() throws Exception;
    }
}
