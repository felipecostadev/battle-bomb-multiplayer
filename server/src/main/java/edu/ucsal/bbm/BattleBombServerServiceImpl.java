package edu.ucsal.bbm;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BattleBombServerServiceImpl extends UnicastRemoteObject implements BattleBombServerService {

    private final Map<UUID, BattleBombGame> games = new ConcurrentHashMap<>();

    public BattleBombServerServiceImpl() throws RemoteException {
        super(1099);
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

        return registerGame(false);

    }

    @Override
    public BattleBombGame registerGame(boolean onlyFriends) throws RemoteException {

        final var game = new BattleBombGame(onlyFriends);

        games.put(game.getUniqueId(), game);

        System.out.println("Game registered: " + game.toJson());

        return game;

    }

    @Override
    public void unregisterGame() throws RemoteException {

    }

    @Override
    public void updateGame() throws RemoteException {

    }

}