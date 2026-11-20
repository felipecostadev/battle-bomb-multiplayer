package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBombGame;
import edu.ucsal.bbm.BattleBombPlayerService;
import edu.ucsal.bbm.entity.Player;
import edu.ucsal.bbm.team.BlueTeam;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerCommandDispatcherTest {

    @Test
    void remoteMovementRunsOffCallerThreadAndPreservesExistingDelta() throws Exception {
        final var callerThread = Thread.currentThread();
        final var callWasBackground = new AtomicBoolean();
        final var updatedPlayer = new AtomicReference<Player>();
        final var updateFinished = new CountDownLatch(1);
        final var player = new Player(UUID.randomUUID(), UUID.randomUUID(), "Tank");
        player.setTeam(new BlueTeam());
        final var executor = Executors.newSingleThreadScheduledExecutor();
        final var dispatcher = new PlayerCommandDispatcher(() -> new BattleBombPlayerService() {
            @Override public java.util.Collection<Player> getPlayers() { return java.util.List.of(); }
            @Override public Player getPlayer(UUID id) {
                callWasBackground.set(Thread.currentThread() != callerThread);
                return player;
            }
            @Override public edu.ucsal.bbm.util.Pair<Player, BattleBombGame> registerPlayer(String name) { return null; }
            @Override public void unregisterPlayer(UUID id) {}
            @Override public void updatePlayer(Player value) {
                updatedPlayer.set(value);
                updateFinished.countDown();
            }
        }, executor, ignored -> {});

        try {
            assertTrue(dispatcher.submit(player.getUniqueId(), KeyCode.W));
            assertTrue(updateFinished.await(2, TimeUnit.SECONDS));
            assertTrue(callWasBackground.get());
            assertEquals(355.0F, updatedPlayer.get().getTeam().getMapPosition().getY());
            assertEquals(-90.0F, updatedPlayer.get().getTeam().getMapPosition().getAngle());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void nonMovementKeyDoesNotCreateRemoteWork() {
        final var executor = Executors.newSingleThreadScheduledExecutor();
        try {
            final var dispatcher = new PlayerCommandDispatcher(() -> {
                throw new AssertionError("service must not be resolved for a non-movement key");
            }, executor, ignored -> {});

            assertFalse(dispatcher.submit(UUID.randomUUID(), KeyCode.ENTER));
        } finally {
            executor.shutdownNow();
        }
    }
}
