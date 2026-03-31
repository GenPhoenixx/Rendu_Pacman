package state;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import message.ActionMsg;
import message.GameNewMsg;
import message.Message;
import net.Receiver;

public class EndedState implements CliState {

    private static final Logger logger = LogManager.getLogger(EndedState.class);

    @Override
    public void handleInput(Receiver receiver, CliState.Button button) {
        switch (button) {
            case A:
            case B: receiver.send(new ActionMsg(ActionMsg.Action.ACTION));break;
            case START:
            case SELECT: receiver.send(new ActionMsg(ActionMsg.Action.ACTION));break;
            default: break;
        }
    }

    @Override
    public void handle(Receiver receiver, Message message) {
        if (message instanceof GameNewMsg) {
            GameNewMsg gm = (GameNewMsg) message;
            receiver.ensureView(gm.maze);
            receiver.setState(new WaitingState());
            return;
        }
        else {
            logger.warn("Message inattendu en fin: {}", message.getClass().getSimpleName());
            return;
        }
    }
}
