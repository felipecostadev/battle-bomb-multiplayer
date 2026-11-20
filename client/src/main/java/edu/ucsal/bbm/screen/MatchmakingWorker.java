package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBombGame;
import edu.ucsal.bbm.BattleBombPlayerService;
import edu.ucsal.bbm.entity.Player;
import edu.ucsal.bbm.util.Pair;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class MatchmakingWorker {

    private final ExecutorService executor;
    private final Supplier<BattleBombPlayerService> playerService;
    private final Consumer<Runnable> uiDispatcher;
    private final Consumer<Pair<Player, BattleBombGame>> onSuccess;
    private final Consumer<Exception> onError;
    private final AtomicBoolean active = new AtomicBoolean();
    private final AtomicBoolean searching = new AtomicBoolean();
    private final AtomicBoolean stopped = new AtomicBoolean();

    MatchmakingWorker(
            ExecutorService executor,
            Supplier<BattleBombPlayerService> playerService,
            Consumer<Runnable> uiDispatcher,
            Consumer<Pair<Player, BattleBombGame>> onSuccess,
            Consumer<Exception> onError) {
        this.executor = executor;
        this.playerService = playerService;
        this.uiDispatcher = uiDispatcher;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    void start() {
        if (stopped.get())
            return;
        active.set(true);
    }

    boolean search(String name) {
        if (!active.get() || stopped.get() || !searching.compareAndSet(false, true))
            return false;

        try {
            executor.execute(() -> {
                try {
                    final var pair = playerService.get().registerPlayer(name);
                    dispatchIfActive(() -> onSuccess.accept(pair));
                } catch (Exception e) {
                    dispatchIfActive(() -> onError.accept(e));
                }
            });
            return true;
        } catch (RejectedExecutionException e) {
            searching.set(false);
            return false;
        }
    }

    void stop() {
        if (!stopped.compareAndSet(false, true))
            return;

        active.set(false);
        searching.set(false);
        executor.shutdownNow();
        try {
            executor.awaitTermination(1, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void dispatchIfActive(Runnable completion) {
        uiDispatcher.accept(() -> {
            if (!active.get() || stopped.get())
                return;

            searching.set(false);
            completion.run();
        });
    }
}
