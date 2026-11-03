package edu.ucsal.bbm;

import edu.ucsal.bbm.entity.Player;
import edu.ucsal.bbm.util.Pair;

import java.rmi.RemoteException;
import java.rmi.server.RMIServerSocketFactory;
import java.rmi.server.UnicastRemoteObject;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BattleBombPlayerServiceImpl extends UnicastRemoteObject implements BattleBombPlayerService {

    private final Map<UUID, Player> players = new ConcurrentHashMap<>();

    public BattleBombPlayerServiceImpl() throws RemoteException {
        super(1099);
    }

    public BattleBombPlayerServiceImpl(int port, RMIServerSocketFactory serverSocketFactory) throws RemoteException {
        super(port, null, serverSocketFactory);
    }

    @Override
    public Collection<Player> getPlayers() throws RemoteException {
        return players.values();
    }

    @Override
    public Player getPlayer(UUID uniqueId) throws RemoteException {
        return players.get(uniqueId);
    }

    @Override
    public Pair<Player, BattleBombGame> registerPlayer(String name) throws Exception {

        final var serverService = BattleBombServices.serverService();

        final var game = serverService.getAvailableGame();

        final var uniqueId = UUID.randomUUID();

        final var player = new Player(game.getUniqueId(), uniqueId, name);
        player.setHealth(10.0F);

        players.put(uniqueId, player);

        game.addPlayer(player);
        game.start();

        serverService.updateGame(game);

        System.out.println("Player registered: " + player.toJson());
        System.out.println();

        return new Pair<>(player, game);

    }

    @Override
    public Pair<Player, BattleBombGame> registerPlayer(String name, UUID gameId) throws RemoteException {
        return null;
    }

    @Override
    public void unregisterPlayer(UUID uniqueId) throws RemoteException {

        final var player = players.remove(uniqueId);

        System.out.println("Player unregistered: " + player.toJson());
        System.out.println();

    }

    @Override
    public void updatePlayer(Player player) throws RemoteException {

        players.put(player.getUniqueId(), player);

        System.out.println("Player updated: " + player.toJson());
        System.out.println();

    }

}