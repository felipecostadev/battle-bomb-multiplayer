package edu.ucsal.bbm;

import edu.ucsal.bbm.util.ChatHistory;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public final class BattleBombChatServiceImpl extends UnicastRemoteObject implements BattleBombChatService {

    private final ArrayList<ChatHistory> history = new ArrayList<>();

    public BattleBombChatServiceImpl() throws RemoteException {
        super(1099);
    }

    @Override
    public List<ChatHistory> getHistory() throws RemoteException {
        return history;
    }

    @Override
    public void updateHistory(ChatHistory chatHistory) throws RemoteException {
        history.add(chatHistory);
    }

}