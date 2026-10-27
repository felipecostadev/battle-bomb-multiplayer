package edu.ucsal.bbm;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface BattleBombPlayerService extends Remote {

    void receiveMessage(String channel, String message) throws RemoteException;

}