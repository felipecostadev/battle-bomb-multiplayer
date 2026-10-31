package edu.ucsal.bbm;

import edu.ucsal.bbm.entity.Player;
import edu.ucsal.bbm.util.Pair;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Collection;
import java.util.UUID;

public interface BattleBombPlayerService extends Remote {

    Collection<Player> getPlayers() throws RemoteException;

    Player getPlayer(UUID uniqueId) throws RemoteException;

    Pair<Player, BattleBombGame> registerPlayer(String name) throws Exception;

    Pair<Player, BattleBombGame> registerPlayer(String name, UUID gameId) throws RemoteException;

    void unregisterPlayer(UUID uniqueId) throws RemoteException;

    void updatePlayer(Player player) throws RemoteException;

}