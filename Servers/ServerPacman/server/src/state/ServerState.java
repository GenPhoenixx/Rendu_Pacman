package state;

import message.Message;
import lobby.ClientHandler;

public interface ServerState {
    void enter(ClientHandler handler);
    void handle(ClientHandler handler, Message message);
}
