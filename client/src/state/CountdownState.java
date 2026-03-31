package state;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import message.ActionMsg;
import message.GameCountdownMsg;
import message.GameNewMsg;
import message.Message;
import net.Receiver;

public class CountdownState implements CliState {

    private static final Logger logger = LogManager.getLogger(CountdownState.class);
    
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
        if (message instanceof GameCountdownMsg) {
            GameCountdownMsg gm = (GameCountdownMsg) message;
            receiver.updateCountdown(gm.text);
            if (gm.text == null || gm.text.isEmpty())
                receiver.setState(new PlayingState());
            return;
        }
        else if (message instanceof GameNewMsg) {
            GameNewMsg gm = (GameNewMsg) message;
            receiver.ensureView(gm.maze);
            return;
        }
        else {
            logger.warn("Message inattendu en compte à rebours: {}", message.getClass().getSimpleName());
            return;
        }
    }
}
