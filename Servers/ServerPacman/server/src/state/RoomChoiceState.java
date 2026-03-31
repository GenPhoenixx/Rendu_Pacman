package state;

import message.Message;
import message.RequestMsg;
import message.ReturnMsg;
import message.SubmitMsg;
import lobby.ClientHandler;

public class RoomChoiceState implements ServerState {
    @Override
    public void enter(ClientHandler handler) {
        handler.sendRequestRoom();
    }

    @Override
    public void handle(ClientHandler handler, Message message) {
        if (message instanceof SubmitMsg) {
            SubmitMsg sm = (SubmitMsg) message;
            if (sm.code != SubmitMsg.Code.ROOM) {
                handler.sendLine(handler.toJson(new ReturnMsg(ReturnMsg.Code.ERROR, "Attendu: ROOM")));
                handler.sendRequestRoom();
                return;
            }
            String room = sm.data;
            if (room == null || (!room.equals("solo") && !room.equals("duel"))) {
                handler.sendLine(handler.toJson(new ReturnMsg(ReturnMsg.Code.ROOM_INVALID, "Salle invalide")));
                handler.sendRequestRoom();
                return;
            }
            handler.sendLine(handler.toJson(new ReturnMsg(ReturnMsg.Code.ROOM_OK, null)));
            handler.assignRoom(room);
            handler.setState(new InGameState());
            return;
        }
        if (message instanceof RequestMsg) {
            handler.sendLine(handler.toJson(new ReturnMsg(ReturnMsg.Code.ERROR, "Attendu: ROOM")));
            handler.sendRequestRoom();
            return;
        }
        handler.sendLine(handler.toJson(new ReturnMsg(ReturnMsg.Code.ERROR, "Attendu: ROOM")));
        handler.sendRequestRoom();
    }
}
