package edu.ucsal.bbm;

import edu.ucsal.bbm.entity.Player;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public final class BattleBombServerServiceImpl extends UnicastRemoteObject implements BattleBombServerService {

    private final Map<UUID, Player> players = new ConcurrentHashMap<>();

    private final Map<UUID, BattleBombGame> games = new ConcurrentHashMap<>();

    public BattleBombServerServiceImpl() throws RemoteException {
        super(1099);
    }

    @Override
    public BattleBombPair<Player, BattleBombGame> registerPlayer(String name) throws RemoteException {

        final var game = getAvailableGame();

        final var uniqueId = UUID.randomUUID();

        final var player = new Player(game.getUniqueId(), uniqueId, name);
        player.setHealth(10.0F);

        game.addPlayer(player);
        game.start();

        players.put(uniqueId, player);

        IO.println("Player registered: " + player.toJson());

        return new BattleBombPair<>(player, game);

    }

    @Override
    public void unregisterPlayer(UUID uniqueId) throws RemoteException {

        final var player = players.remove(uniqueId);

        IO.println("Player unregistered: " + player.toJson());

    }

    @Override
    public BattleBombGame registerGame() throws RemoteException {

        final var game = new BattleBombGame();

        games.put(game.getUniqueId(), game);

        IO.println("Game registered: " + game.toJson());

        return game;

    }

    @Override
    public void unregisterGame() throws RemoteException {

    }

    @Override
    public void handler(UUID uniqueId, Consumer<Player> consumer) throws RemoteException {

        final var player = players.get(uniqueId);

        if (player != null)
            consumer.accept(player);

    }

    @Override
    public void sendMessage(String channel, String message) throws RemoteException {

    }

    @Override
    public BattleBombGame getAvailableGame() throws RemoteException {

        for (final var game : games.values()) {

            if (game.getPlayers().size() == 2)
                continue;

            if (game.getState() != BattleBombGameState.WAITING)
                continue;

            return game;

        }

        return registerGame();

    }

}