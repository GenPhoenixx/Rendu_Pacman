package state;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import message.Message;
import message.RequestMsg;
import message.ReturnMsg;
import message.SubmitMsg;
import net.Receiver;

public class HandshakeState implements CliState {

    private static final Logger logger = LogManager.getLogger(HandshakeState.class);

    @Override
    public void handleInput(Receiver receiver, CliState.Button button) {
        switch (button) {
            case UP:
            case LEFT: receiver.connectionNavigatePrevious();break;
            case DOWN:
            case RIGHT: receiver.connectionNavigateNext();break;
            case A:
            case START: receiver.connectionSubmit();break;
            default: break;
        }
    }

    @Override
    public void handle(Receiver receiver, Message message) {
        if (message instanceof RequestMsg) {
            RequestMsg req = (RequestMsg) message;
            if(req.code == RequestMsg.Code.NAME) {
                receiver.showConnection(credentials -> {
                    String pseudo = credentials.getPseudo() == null ? "" : credentials.getPseudo().trim();
                    String password = credentials.getPassword() == null ? "" : credentials.getPassword();
                    receiver.send(new SubmitMsg(SubmitMsg.Code.NAME, pseudo + ":" + password));
                });
                return;
            }
            else {
                logger.warn("Message inattendu pendant le handshake: {}", req.code);
                return;
            }
        }
        else if (message instanceof ReturnMsg) {
            ReturnMsg ret = (ReturnMsg) message;
            if (ret.code == ReturnMsg.Code.NAME_OK) {
                logger.info("Pseudo accepté, transition vers RoomChoiceState");
                receiver.setState(new RoomChoiceState());
                return;
            }
            else if (ret.code == ReturnMsg.Code.NAME_INVALID) {
                receiver.showConnectionError(ret.text == null ? "Pseudo ou mot de passe invalide" : ret.text);
                return;
            }
            else if (ret.code == ReturnMsg.Code.ERROR) {
                receiver.showConnectionError(ret.text == null ? "Erreur serveur" : ret.text);
                return;
            }
            else {
                logger.warn("Message inattendu pendant le handshake: {}", ret.code);
                return;
            }
        }
        else {
            logger.warn("Message inattendu pendant le handshake: {}", message.getClass().getSimpleName());
            return;
        }
    }
}
