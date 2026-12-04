package edu.ucsal.bbm;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.Collection;
import java.util.UUID;

public interface BattleBombServerService extends Remote {

    Collection<BattleBombGame> getGames() throws RemoteException;

    BattleBombGame getGame(UUID uniqueId) throws RemoteException;

    BattleBombGame getAvailableGame() throws RemoteException;

    BattleBombGame registerGame() throws RemoteException;

    void unregisterGame() throws RemoteException;

    void updateGame(BattleBombGame battleBombGame) throws RemoteException;

    boolean shoot(UUID gameId, UUID playerId) throws RemoteException;

}