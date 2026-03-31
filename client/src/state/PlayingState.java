package state;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import message.ActionMsg;
import message.GameEndMsg;
import message.GameNewMsg;
import message.GameUpdateMsg;
import message.Message;
import net.Receiver;

public class PlayingState implements CliState {

    private static final Logger logger = LogManager.getLogger(PlayingState.class);
    
    @Override
    public void handleInput(Receiver receiver, CliState.Button button) {
        switch (button) {
            case UP: receiver.send(new ActionMsg(ActionMsg.Action.HAUT));break;
            case DOWN: receiver.send(new ActionMsg(ActionMsg.Action.BAS));break;
            case LEFT: receiver.send(new ActionMsg(ActionMsg.Action.GAUCHE));break;
            case RIGHT: receiver.send(new ActionMsg(ActionMsg.Action.DROITE));break;
            default: break;
        }
    }

    @Override
    public void handle(Receiver receiver, Message message) {
        if (message instanceof GameUpdateMsg) {
            GameUpdateMsg gm = (GameUpdateMsg) message;
            receiver.updateView(gm);
            return;
        }
        else if (message instanceof GameEndMsg) {
            GameEndMsg gm = (GameEndMsg) message;
            logger.info("Partie terminée, résultat: {}, score: {}", gm.result, gm.score);
            receiver.updateEnd(gm.result, gm.score);
            receiver.setState(new EndedState());
            return;
        }
        else if (message instanceof GameNewMsg) {
            GameNewMsg gm = (GameNewMsg) message;
            receiver.ensureView(gm.maze);
            receiver.setState(new WaitingState());
            return;
        }
        else {
            logger.warn("Message inattendu pendant la partie: {}", message.getClass().getSimpleName());
            return;
        }
    }
}
