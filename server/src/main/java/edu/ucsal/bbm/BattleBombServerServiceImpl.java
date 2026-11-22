package edu.ucsal.bbm;

import java.rmi.RemoteException;
import java.rmi.server.RMIServerSocketFactory;
import java.rmi.server.UnicastRemoteObject;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import static edu.ucsal.bbm.BattleBomb.EXTERNAL_PORT;
import static edu.ucsal.bbm.BattleBomb.INTERNAL_PORT;

public final class BattleBombServerServiceImpl extends UnicastRemoteObject implements BattleBombServerService {

    private static final long PROJECTILE_TICK_MILLIS = 20;

    private final Map<UUID, BattleBombGame> games = new ConcurrentHashMap<>();
    private final BattleBombPlayerServiceImpl playerService;
    private final ProjectileEngine projectileEngine = new ProjectileEngine();
    private final ScheduledExecutorService projectileExecutor;

    public BattleBombServerServiceImpl(BattleBombPlayerServiceImpl playerService) throws RemoteException {
        super(INTERNAL_PORT);
        this.playerService = playerService;
        this.projectileExecutor = startProjectileLoop();
    }

    public BattleBombServerServiceImpl(
            BattleBombPlayerServiceImpl playerService,
            RMIServerSocketFactory serverSocketFactory) throws RemoteException {
        super(EXTERNAL_PORT, null, serverSocketFactory);
        this.playerService = playerService;
        this.projectileExecutor = startProjectileLoop();
    }

    @Override
    public Collection<BattleBombGame> getGames() throws RemoteException {
        return games.values();
    }

    @Override
    public BattleBombGame getGame(UUID uniqueId) throws RemoteException {
        return games.get(uniqueId);
    }

    @Override
    public BattleBombGame getAvailableGame() throws RemoteException {

        for (final var game : getGames()) {

            if (game.getPlayers().size() == 2)
                continue;

            if (game.getState() != BattleBombGameState.WAITING)
                continue;

            return game;

        }

        return registerGame();

    }

    @Override
    public BattleBombGame registerGame() throws RemoteException {

        final var game = new BattleBombGame();

        games.put(game.getUniqueId(), game);

        System.out.println("Game registered: " + game.toJson());
        System.out.println();

        return game;

    }

    @Override
    public void unregisterGame() throws RemoteException {

    }

    @Override
    public void updateGame(BattleBombGame battleBombGame) throws RemoteException {

        games.put(battleBombGame.getUniqueId(), battleBombGame);

        System.out.println("Game updated: " + battleBombGame.toJson());
        System.out.println();

    }

    @Override
    public boolean shoot(UUID gameId, UUID playerId) throws RemoteException {
        final var game = games.get(gameId);
        if (game == null)
            return false;

        synchronized (game) {
            final var player = playerService.getPlayer(playerId);
            return projectileEngine.shoot(game, player, System.currentTimeMillis());
        }
    }

    private ScheduledExecutorService startProjectileLoop() {
        final var executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            final var thread = new Thread(runnable, "battle-bomb-projectiles");
            thread.setDaemon(true);
            return thread;
        });
        executor.scheduleAtFixedRate(this::updateProjectiles, PROJECTILE_TICK_MILLIS,
                PROJECTILE_TICK_MILLIS, TimeUnit.MILLISECONDS);
        return executor;
    }

    private void updateProjectiles() {
        for (final var game : games.values()) {
            try {
                synchronized (game) {
                    projectileEngine.tick(game, playerService::getPlayer, System.currentTimeMillis());
                }
            } catch (Exception e) {
                BattleBomb.LOGGER.log(Level.SEVERE, "Erro ao atualizar projeteis.", e);
            }
        }
    }

}