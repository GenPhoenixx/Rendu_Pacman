package state;

import message.Message;
import message.RequestMsg;
import message.ReturnMsg;
import message.SubmitMsg;
import lobby.ClientHandler;
import lobby.ApiClient;

public class HandshakeState implements ServerState {

    @Override
    public void enter(ClientHandler handler) {
        handler.sendRequestName();
    }

    @Override
    public void handle(ClientHandler handler, Message message) {
        if (message instanceof SubmitMsg) {
            SubmitMsg sm = (SubmitMsg) message;
            if (sm.code != SubmitMsg.Code.NAME) {
                handler.sendLine(handler.toJson(new ReturnMsg(ReturnMsg.Code.ERROR, "Attendu: NAME")));
                handler.sendRequestName();
                return;
            }
            String payload = sm.data == null ? "" : sm.data;
            int separator = payload.indexOf(':');
            String name = separator >= 0 ? payload.substring(0, separator) : payload;
            String password = separator >= 0 ? payload.substring(separator + 1) : "";
            int res = handler.Connect(name, password);
            if (res == ApiClient.ERROR || res == ApiClient.BAD_REQUEST || res == ApiClient.INTERNAL_ERROR) {
                handler.sendLine(handler.toJson(new ReturnMsg(ReturnMsg.Code.ERROR, "Erreur de connexion au serveur d'authentification")));
                handler.sendRequestName();
                return;
            }
            else if (res == ApiClient.UNAUTHORIZED) {
                handler.sendLine(handler.toJson(new ReturnMsg(ReturnMsg.Code.NAME_INVALID, "Pseudo ou mot de passe invalide")));
                handler.sendRequestName();
                return;
            }
            else if (res != ApiClient.OK) {
                handler.sendLine(handler.toJson(new ReturnMsg(ReturnMsg.Code.NAME_INVALID, "ON VAS TOUS MOURIR")));
                handler.sendRequestName();
                return;
            }
            handler.setPseudo(name);
            handler.sendLine(handler.toJson(new ReturnMsg(ReturnMsg.Code.NAME_OK, null)));
            handler.setState(new RoomChoiceState());
            return;
        }
        if (message instanceof RequestMsg) {
            handler.sendLine(handler.toJson(new ReturnMsg(ReturnMsg.Code.ERROR, "Attendu: NAME")));
            handler.sendRequestName();
            return;
        }
        handler.sendLine(handler.toJson(new ReturnMsg(ReturnMsg.Code.ERROR, "Attendu: NAME")));
        handler.sendRequestName();
    }
}
