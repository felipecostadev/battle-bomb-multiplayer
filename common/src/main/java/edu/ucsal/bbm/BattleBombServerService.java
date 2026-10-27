package edu.ucsal.bbm;

import edu.ucsal.bbm.entity.Player;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

public interface BattleBombServerService extends Remote {

    BattleBombPair<Player, BattleBombGame> registerPlayer(String name) throws RemoteException;

    void unregisterPlayer(UUID uniqueId) throws RemoteException;

    BattleBombGame registerGame() throws RemoteException;

    void unregisterGame() throws RemoteException;

    void handler(UUID uniqueId, Consumer<Player> consumer) throws RemoteException;

    void sendMessage(String channel, String message) throws RemoteException;

    BattleBombGame getAvailableGame() throws RemoteException;

}