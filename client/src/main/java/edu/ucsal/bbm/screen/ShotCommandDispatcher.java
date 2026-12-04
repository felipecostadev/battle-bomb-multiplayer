package edu.ucsal.bbm.screen;

import edu.ucsal.bbm.BattleBombServerService;

import java.util.UUID;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class ShotCommandDispatcher {

    private final Supplier<BattleBombServerService> serverService;
    private final ScheduledExecutorService executor;
    private final Consumer<Exception> onError;

    ShotCommandDispatcher(
            Supplier<BattleBombServerService> serverService,
            ScheduledExecutorService executor,
            Consumer<Exception> onError) {
        this.serverService = serverService;
        this.executor = executor;
        this.onError = onError;
    }

    void submit(UUID gameId, UUID playerId) {
        executor.execute(() -> {
            try {
                serverService.get().shoot(gameId, playerId);
            } catch (Exception e) {
                onError.accept(e);
            }
        });
    }
}
