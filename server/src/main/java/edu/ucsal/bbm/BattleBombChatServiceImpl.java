package edu.ucsal.bbm;

import edu.ucsal.bbm.util.ChatHistory;

import java.rmi.RemoteException;
import java.rmi.server.RMIServerSocketFactory;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

import static edu.ucsal.bbm.BattleBomb.EXTERNAL_PORT;
import static edu.ucsal.bbm.BattleBomb.INTERNAL_PORT;

public final class BattleBombChatServiceImpl extends UnicastRemoteObject implements BattleBombChatService {

    private final ArrayList<ChatHistory> history = new ArrayList<>();

    public BattleBombChatServiceImpl() throws RemoteException {
        super(INTERNAL_PORT);
    }

    public BattleBombChatServiceImpl(RMIServerSocketFactory serverSocketFactory) throws RemoteException {
        super(EXTERNAL_PORT, null, serverSocketFactory);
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