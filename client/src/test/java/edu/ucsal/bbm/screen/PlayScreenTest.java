package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBombGame;
import edu.ucsal.bbm.BattleBombPlayerService;
import edu.ucsal.bbm.entity.Player;
import edu.ucsal.bbm.util.Pair;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayScreenTest {

    @Test
    void registrationRunsOffCallerThreadAndCompletionUsesDispatcher() throws Exception {
        final var callerThread = Thread.currentThread();
        final var callWasBackground = new AtomicBoolean();
        final var successOnCallerThread = new AtomicBoolean();
        final var registerStarted = new CountDownLatch(1);
        final var releaseRegister = new CountDownLatch(1);
        final var queuedUiAction = new AtomicReference<Runnable>();
        final var expected = pair();
        final var executor = Executors.newSingleThreadExecutor();
        final var worker = new MatchmakingWorker(executor, () -> fakePlayerService(name -> {
            callWasBackground.set(Thread.currentThread() != callerThread);
            registerStarted.countDown();
            awaitUninterruptibly(releaseRegister);
            return expected;
        }), queuedUiAction::set, ignored -> successOnCallerThread.set(Thread.currentThread() == callerThread), ignored -> {});

        worker.start();
        try {
            assertTrue(worker.search("Kai"));
            assertTrue(registerStarted.await(2, TimeUnit.SECONDS));
            assertTrue(callWasBackground.get());
            assertTrue(queuedUiAction.get() == null, "completion must wait until remote registration returns");
            releaseRegister.countDown();
            assertTrue(await(() -> queuedUiAction.get() != null, 2));
            queuedUiAction.get().run();
            assertTrue(successOnCallerThread.get(), "completion should be executed through the injected dispatcher");
        } finally {
            releaseRegister.countDown();
            worker.stop();
        }
    }

    @Test
    void doesNotNavigateAfterPlayScreenIsHidden() throws Exception {
        final var started = new CountDownLatch(1);
        final var release = new CountDownLatch(1);
        final var queuedUiAction = new AtomicReference<Runnable>();
        final var navigations = new AtomicInteger();
        final var executor = Executors.newSingleThreadExecutor();
        final var worker = new MatchmakingWorker(executor, () -> fakePlayerService(name -> {
            started.countDown();
            awaitUninterruptibly(release);
            return pair();
        }), queuedUiAction::set, ignored -> navigations.incrementAndGet(), ignored -> {});

        worker.start();
        try {
            assertTrue(worker.search("Kai"));
            assertTrue(started.await(2, TimeUnit.SECONDS));
            worker.stop();
            release.countDown();

            assertTrue(await(() -> queuedUiAction.get() != null, 2));
            queuedUiAction.get().run();
            assertEquals(0, navigations.get(), "callback queued before hide must be ignored when it eventually runs");
            assertTrue(await(executor::isTerminated, 2), "hidden screen should terminate the worker");
        } finally {
            release.countDown();
            worker.stop();
        }
    }

    @Test
    void repeatedSearchDoesNotStartSecondRemoteRegistration() throws Exception {
        final var calls = new AtomicInteger();
        final var started = new CountDownLatch(1);
        final var release = new CountDownLatch(1);
        final var executor = Executors.newSingleThreadExecutor();
        final var worker = new MatchmakingWorker(executor, () -> fakePlayerService(name -> {
            calls.incrementAndGet();
            started.countDown();
            awaitUninterruptibly(release);
            return pair();
        }), Runnable::run, ignored -> {}, ignored -> {});

        worker.start();
        try {
            assertTrue(worker.search("Kai"));
            assertTrue(started.await(2, TimeUnit.SECONDS));
            assertFalse(worker.search("Outro nome"));
            assertEquals(1, calls.get());
        } finally {
            worker.stop();
            release.countDown();
        }
    }

    @Test
    void stoppedWorkerCannotBeRestarted() {
        final var executor = Executors.newSingleThreadExecutor();
        final var worker = new MatchmakingWorker(executor, () -> fakePlayerService(name -> pair()), Runnable::run,
                ignored -> {}, ignored -> {});

        worker.start();
        worker.stop();
        worker.start();

        assertFalse(worker.search("Kai"), "a stopped worker cannot accept a new attempt");
        assertTrue(executor.isTerminated());
    }

    @Test
    void stopDoesNotWaitForInFlightRegistration() throws Exception {
        final var started = new CountDownLatch(1);
        final var release = new CountDownLatch(1);
        final var executor = Executors.newSingleThreadExecutor();
        final var stopExecutor = Executors.newSingleThreadExecutor();
        final var worker = new MatchmakingWorker(executor, () -> fakePlayerService(name -> {
            started.countDown();
            awaitUninterruptibly(release);
            return pair();
        }), Runnable::run, ignored -> {}, ignored -> {});

        worker.start();
        try {
            assertTrue(worker.search("Kai"));
            assertTrue(started.await(2, TimeUnit.SECONDS));
            stopExecutor.submit(worker::stop).get(500, TimeUnit.MILLISECONDS);
        } finally {
            release.countDown();
            worker.stop();
            stopExecutor.shutdownNow();
        }
    }

    @Test
    void failedRegistrationAllowsAnotherSearch() throws Exception {
        final var calls = new AtomicInteger();
        final var failureDelivered = new CountDownLatch(1);
        final var successDelivered = new CountDownLatch(1);
        final var executor = Executors.newSingleThreadExecutor();
        final var worker = new MatchmakingWorker(executor, () -> fakePlayerService(name -> {
            if (calls.incrementAndGet() == 1)
                throw new java.rmi.RemoteException("temporary failure");
            return pair();
        }), Runnable::run, ignored -> successDelivered.countDown(), ignored -> failureDelivered.countDown());

        worker.start();
        try {
            assertTrue(worker.search("Kai"));
            assertTrue(failureDelivered.await(2, TimeUnit.SECONDS));
            assertTrue(worker.search("Kai"), "the user should be able to retry after a failure");
            assertTrue(successDelivered.await(2, TimeUnit.SECONDS));
            assertEquals(2, calls.get());
        } finally {
            worker.stop();
        }
    }

    @Test
    void staleRegistrationIsIgnoredAfterHide() throws Exception {
        final var queuedUiAction = new AtomicReference<Runnable>();
        final var unregisters = new AtomicInteger();
        final var navigations = new AtomicInteger();
        final var executor = Executors.newSingleThreadExecutor();
        final var remotePair = pair();
        final var worker = new MatchmakingWorker(executor, () -> fakePlayerService(name -> remotePair, ignored -> unregisters.incrementAndGet()),
                queuedUiAction::set, ignored -> navigations.incrementAndGet(), ignored -> {});

        worker.start();
        assertTrue(worker.search("Kai"));
        assertTrue(await(() -> queuedUiAction.get() != null, 2));
        worker.stop();

        assertTrue(await(executor::isTerminated, 2));
        queuedUiAction.get().run();
        assertEquals(0, navigations.get(), "a stale success callback must not navigate");
        assertEquals(0, unregisters.get(), "server cleanup remains out of scope for this client-only change");
    }

    private static Pair<Player, BattleBombGame> pair() {
        final var player = new Player(UUID.randomUUID(), UUID.randomUUID(), "Kai");
        return new Pair<>(player, new BattleBombGame());
    }

    private static BattleBombPlayerService fakePlayerService(Registration registration) {
        return fakePlayerService(registration, ignored -> {});
    }

    private static BattleBombPlayerService fakePlayerService(Registration registration, java.util.function.Consumer<UUID> onUnregister) {
        return new BattleBombPlayerService() {
            @Override public java.util.Collection<Player> getPlayers() { return java.util.List.of(); }
            @Override public Player getPlayer(UUID id) { return null; }
            @Override public Pair<Player, BattleBombGame> registerPlayer(String name) throws Exception { return registration.call(name); }
            @Override public void unregisterPlayer(UUID id) { onUnregister.accept(id); }
            @Override public void updatePlayer(Player player) {}
        };
    }

    private static boolean await(java.util.function.BooleanSupplier condition, long timeoutSeconds) throws InterruptedException {
        final var deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds);
        while (System.nanoTime() < deadline) {
            if (condition.getAsBoolean()) return true;
            Thread.sleep(5);
        }
        return condition.getAsBoolean();
    }

    private static void awaitUninterruptibly(CountDownLatch latch) {
        var interrupted = false;
        while (true) {
            try { latch.await(); break; }
            catch (InterruptedException e) { interrupted = true; }
        }
        if (interrupted) Thread.currentThread().interrupt();
    }

    @FunctionalInterface private interface Registration {
        Pair<Player, BattleBombGame> call(String name) throws Exception;
    }
}
