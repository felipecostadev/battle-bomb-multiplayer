package edu.ucsal.bbm;

import java.rmi.RemoteException;
import java.rmi.server.RMIServerSocketFactory;
import java.rmi.server.UnicastRemoteObject;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static edu.ucsal.bbm.BattleBomb.EXTERNAL_PORT;
import static edu.ucsal.bbm.BattleBomb.INTERNAL_PORT;

public final class BattleBombServerServiceImpl extends UnicastRemoteObject implements BattleBombServerService {

    private final Map<UUID, BattleBombGame> games = new ConcurrentHashMap<>();

    public BattleBombServerServiceImpl() throws RemoteException {
        super(INTERNAL_PORT);
    }

    public BattleBombServerServiceImpl(RMIServerSocketFactory serverSocketFactory) throws RemoteException {
        super(EXTERNAL_PORT, null, serverSocketFactory);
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

}