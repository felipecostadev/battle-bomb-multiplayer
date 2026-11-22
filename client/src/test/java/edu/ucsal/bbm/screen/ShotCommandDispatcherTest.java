package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBombGame;
import edu.ucsal.bbm.BattleBombServerService;
import org.junit.jupiter.api.Test;

import java.rmi.RemoteException;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShotCommandDispatcherTest {

    @Test
    void shootingIsSentOffTheCallingThread() throws Exception {
        final var callerThread = Thread.currentThread();
        final var callWasBackground = new AtomicBoolean();
        final var receivedGameId = new AtomicReference<UUID>();
        final var receivedPlayerId = new AtomicReference<UUID>();
        final var shotSent = new CountDownLatch(1);
        final var gameId = UUID.randomUUID();
        final var playerId = UUID.randomUUID();
        final var executor = Executors.newSingleThreadScheduledExecutor();
        final var dispatcher = new ShotCommandDispatcher(() -> new BattleBombServerService() {
            @Override public Collection<BattleBombGame> getGames() { return List.of(); }
            @Override public BattleBombGame getGame(UUID id) { return null; }
            @Override public BattleBombGame getAvailableGame() { return null; }
            @Override public BattleBombGame registerGame() { return null; }
            @Override public void unregisterGame() {}
            @Override public void updateGame(BattleBombGame game) {}
            @Override public boolean shoot(UUID receivedGame, UUID receivedPlayer) throws RemoteException {
                callWasBackground.set(Thread.currentThread() != callerThread);
                receivedGameId.set(receivedGame);
                receivedPlayerId.set(receivedPlayer);
                shotSent.countDown();
                return true;
            }
        }, executor, ignored -> {});

        try {
            dispatcher.submit(gameId, playerId);

            assertTrue(shotSent.await(2, TimeUnit.SECONDS));
            assertTrue(callWasBackground.get());
            assertEquals(gameId, receivedGameId.get());
            assertEquals(playerId, receivedPlayerId.get());
        } finally {
            executor.shutdownNow();
        }
    }
}
