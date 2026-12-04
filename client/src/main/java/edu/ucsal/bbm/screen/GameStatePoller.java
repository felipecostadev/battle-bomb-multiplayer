package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBombGame;
import edu.ucsal.bbm.entity.Player;

import java.util.List;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

final class GameStatePoller {

    private final SnapshotSource source;
    private final ScheduledExecutorService executor;
    private final long intervalMillis;
    private final Consumer<Exception> onError;
    private final AtomicReference<Snapshot> snapshot = new AtomicReference<>(Snapshot.empty());
    private final AtomicBoolean active = new AtomicBoolean();
    private volatile ScheduledFuture<?> scheduledPoll;

    GameStatePoller(SnapshotSource source, ScheduledExecutorService executor, long intervalMillis, Consumer<Exception> onError) {
        this.source = source;
        this.executor = executor;
        this.intervalMillis = intervalMillis;
        this.onError = onError;
    }

    void start() {
        if (!active.compareAndSet(false, true))
            return;

        scheduledPoll = executor.scheduleWithFixedDelay(this::poll, 0, intervalMillis, TimeUnit.MILLISECONDS);
    }

    Snapshot snapshot() {
        return snapshot.get();
    }

    void stop() {
        active.set(false);

        final var poll = scheduledPoll;
        if (poll != null)
            poll.cancel(true);

        executor.shutdownNow();
    }

    private void poll() {
        if (!active.get())
            return;

        try {
            final var fetched = source.fetch();
            if (active.get())
                snapshot.set(fetched == null ? Snapshot.empty() : fetched);
        } catch (Exception e) {
            if (active.get()) {
                try {
                    onError.accept(e);
                } catch (RuntimeException ignored) {
                    // Keep the scheduled poll alive if diagnostic handling fails.
                }
            }
        }
    }

    @FunctionalInterface
    interface SnapshotSource {
        Snapshot fetch() throws Exception;
    }

    record Snapshot(BattleBombGame game, List<Player> players) {
        Snapshot {
            players = List.copyOf(players);
        }

        static Snapshot empty() {
            return new Snapshot(null, List.of());
        }
    }
}
