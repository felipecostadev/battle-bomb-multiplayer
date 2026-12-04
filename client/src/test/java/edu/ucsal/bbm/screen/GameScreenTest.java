package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBombGame;
import edu.ucsal.bbm.entity.Player;
import edu.ucsal.bbm.team.BlueTeam;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameScreenTest {

    @Test
    void cachedSnapshotRemainsReadableWhileRemoteRefreshIsBlocked() throws Exception {
        final var firstSnapshot = snapshot("first");
        final var refreshStarted = new CountDownLatch(1);
        final var releaseRefresh = new CountDownLatch(1);
        final var fetchCount = new AtomicInteger();
        final var scheduler = Executors.newSingleThreadScheduledExecutor();
        final var poller = new GameStatePoller(() -> {
            if (fetchCount.incrementAndGet() == 1)
                return firstSnapshot;

            refreshStarted.countDown();
            awaitUninterruptibly(releaseRefresh);
            return firstSnapshot;
        }, scheduler, 10, ignored -> {});

        try {
            poller.start();
            assertTrue(refreshStarted.await(2, TimeUnit.SECONDS), "second remote refresh should start");

            assertDoesNotThrow(() -> org.junit.jupiter.api.Assertions.assertTimeoutPreemptively(Duration.ofMillis(100),
                    () -> assertSame(firstSnapshot, poller.snapshot())));
            assertEquals(1, poller.snapshot().players().size());
        } finally {
            releaseRefresh.countDown();
            poller.stop();
        }
    }

    @Test
    void stoppedScreenDoesNotPublishLatePollingResult() throws Exception {
        final var remoteStarted = new CountDownLatch(1);
        final var releaseRemote = new CountDownLatch(1);
        final var lateSnapshot = snapshot("late");
        final var scheduler = Executors.newSingleThreadScheduledExecutor();
        final var poller = new GameStatePoller(() -> {
            remoteStarted.countDown();
            awaitUninterruptibly(releaseRemote);
            return lateSnapshot;
        }, scheduler, 100, ignored -> {});

        poller.start();
        try {
            assertTrue(remoteStarted.await(2, TimeUnit.SECONDS), "remote refresh should be in flight");
            poller.stop();
            releaseRemote.countDown();

            assertTrue(await(scheduler::isTerminated, Duration.ofSeconds(2)), "polling worker should terminate");
            assertTrue(poller.snapshot().players().isEmpty(), "late result must not replace the empty snapshot");
        } finally {
            releaseRemote.countDown();
            poller.stop();
        }
    }

    @Test
    void pollRetriesAfterRemoteException() throws Exception {
        final var attempts = new AtomicInteger();
        final var errors = new AtomicInteger();
        final var expected = snapshot("ready");
        final var scheduler = Executors.newSingleThreadScheduledExecutor();
        final var poller = new GameStatePoller(() -> {
            if (attempts.incrementAndGet() == 1)
                throw new java.rmi.RemoteException("temporary failure");
            return expected;
        }, scheduler, 10, ignored -> errors.incrementAndGet());

        try {
            poller.start();
            assertTrue(await(() -> poller.snapshot() == expected, Duration.ofSeconds(2)),
                    "a later poll should publish the recovered state");
            assertEquals(1, errors.get());
            assertTrue(attempts.get() >= 2);
        } finally {
            poller.stop();
        }
    }

    @Test
    void snapshotCopiesPlayerListSoRefreshCannotMutatePublishedCollection() {
        final var mutablePlayers = new java.util.ArrayList<Player>();
        final var snapshot = new GameStatePoller.Snapshot(new BattleBombGame(), mutablePlayers);

        mutablePlayers.add(player("later"));

        assertTrue(snapshot.players().isEmpty());
    }

    private static GameStatePoller.Snapshot snapshot(String name) {
        final var game = new BattleBombGame();
        final var player = player(name);
        player.setTeam(new BlueTeam());
        game.addPlayer(player);
        return new GameStatePoller.Snapshot(game, List.of(player));
    }

    private static Player player(String name) {
        return new Player(UUID.randomUUID(), UUID.randomUUID(), name);
    }

    private static boolean await(java.util.function.BooleanSupplier condition, Duration timeout) throws InterruptedException {
        final var deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            if (condition.getAsBoolean())
                return true;
            Thread.sleep(5);
        }
        return condition.getAsBoolean();
    }

    private static void awaitUninterruptibly(CountDownLatch latch) {
        var interrupted = false;
        while (true) {
            try {
                latch.await();
                break;
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }
        if (interrupted)
            Thread.currentThread().interrupt();
    }
}
