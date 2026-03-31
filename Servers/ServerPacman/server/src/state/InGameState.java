package state;

import message.ActionMsg;
import message.Message;
import message.ReturnMsg;
import lobby.ClientHandler;

public class InGameState implements ServerState {
    @Override
    public void enter(ClientHandler handler) {
        // rien a faire
    }

    @Override
    public void handle(ClientHandler handler, Message message) {
        if (message instanceof ActionMsg) {
            handler.handleGameMessage((ActionMsg) message);
            return;
        } else 
            handler.sendLine(handler.toJson(new ReturnMsg(ReturnMsg.Code.ERROR, "Message invalide")));
    }
}
