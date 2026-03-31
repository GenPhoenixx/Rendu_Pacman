package state;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import message.GameCountdownMsg;
import message.GameNewMsg;
import message.Message;
import net.Receiver;

public class WaitingState implements CliState {

    private static final Logger logger = LogManager.getLogger(WaitingState.class);
    @Override
    public void handle(Receiver receiver, Message message) {
        if (message instanceof GameNewMsg) {
            GameNewMsg gm = (GameNewMsg) message;
            receiver.ensureView(gm.maze);
            return;
        }
        else if (message instanceof GameCountdownMsg) {
            GameCountdownMsg gm = (GameCountdownMsg) message;
            receiver.updateCountdown(gm.text);
            receiver.setState(new CountdownState());
            return;
        }
        else {
            logger.warn("Message inattendu en attente: {}", message.getClass().getSimpleName());
            return;
        }
    }
}
