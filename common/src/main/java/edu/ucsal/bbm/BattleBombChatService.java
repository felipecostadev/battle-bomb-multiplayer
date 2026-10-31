package edu.ucsal.bbm;

import edu.ucsal.bbm.util.ChatHistory;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface BattleBombChatService extends Remote {

    List<ChatHistory> getHistory() throws RemoteException;

    void updateHistory(ChatHistory chatHistory) throws RemoteException;

}