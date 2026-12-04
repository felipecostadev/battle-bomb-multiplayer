package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBombPlayerService;
import edu.ucsal.bbm.util.Position;
import javafx.scene.input.KeyCode;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static edu.ucsal.bbm.BattleBomb.SCREEN_WIDTH;

final class PlayerCommandDispatcher {

    private static final float TANK_RADIUS = 32.0F;
    private static final float MIN_X = 28.0F + TANK_RADIUS;
    private static final float MAX_X = SCREEN_WIDTH - 28.0F - TANK_RADIUS;
    private static final float MIN_Y = 100.0F + TANK_RADIUS;
    private static final float MAX_Y = 100.0F + 580.0F - TANK_RADIUS;

    private static final Set<KeyCode> MOVEMENT_KEYS = Set.of(
            KeyCode.W, KeyCode.UP,
            KeyCode.A, KeyCode.LEFT,
            KeyCode.S, KeyCode.DOWN,
            KeyCode.D, KeyCode.RIGHT,
            KeyCode.C, KeyCode.V);

    private final Supplier<BattleBombPlayerService> playerService;
    private final ScheduledExecutorService executor;
    private final Consumer<Exception> onError;

    PlayerCommandDispatcher(
            Supplier<BattleBombPlayerService> playerService,
            ScheduledExecutorService executor,
            Consumer<Exception> onError) {
        this.playerService = playerService;
        this.executor = executor;
        this.onError = onError;
    }

    boolean submit(UUID playerId, KeyCode code) {
        return submit(playerId, List.of(code));
    }

    boolean submit(UUID playerId, Collection<KeyCode> codes) {

        final var movements = codes.stream().filter(PlayerCommandDispatcher::isMovementKey).toList();

        if (movements.isEmpty())
            return false;

        executor.execute(() -> move(playerId, movements));

        return true;
    }

    static boolean isMovementKey(KeyCode code) {
        return MOVEMENT_KEYS.contains(code);
    }

    static void applyMovement(Position position, KeyCode code) {

        switch (code) {
            case W, UP -> position.subtract(0.0F, 5.0F, 0.0F);
            case A, LEFT -> position.subtract(5.0F, 0.0F, 0.0F);
            case S, DOWN -> position.add(0.0F, 5.0F, 0.0F);
            case D, RIGHT -> position.add(5.0F, 0.0F, 0.0F);
            case C -> position.subtract(0.0F, 0.0F, 5.0F);
            case V -> position.add(0.0F, 0.0F, 5.0F);
            default -> { }
        }

        position.setX(Math.max(MIN_X, Math.min(MAX_X, position.getX())));
        position.setY(Math.max(MIN_Y, Math.min(MAX_Y, position.getY())));

    }

    private void move(UUID playerId, List<KeyCode> codes) {
        try {

            final var player = playerService.get().getPlayer(playerId);

            if (player == null || player.getTeam() == null)
                return;

            final var position = player.getTeam().getPosition();

            for (final var code : codes)
                applyMovement(position, code);

            playerService.get().updatePlayer(player);

        } catch (Exception e) {
            onError.accept(e);
        }

    }

}