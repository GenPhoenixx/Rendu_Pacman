package state;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import message.Message;
import message.RequestMsg;
import message.ReturnMsg;
import message.SubmitMsg;
import message.RequestMsg.LevelInfo;
import net.Receiver;

public class RoomChoiceState implements CliState {

    private static final Logger logger = LogManager.getLogger(RoomChoiceState.class);

    @Override
    public void handleInput(Receiver receiver, CliState.Button button) {
        switch (button) {
            case LEFT: receiver.selectorNavigateLeft();break;
            case RIGHT: receiver.selectorNavigateRight();break;
            case A: receiver.selectorConfirmLevel();break;
            case START: receiver.selectorConfirmLevel();break;
        
            default: break;
        }
    }

    @Override
    public void handle(Receiver receiver, Message message) {
        if (message instanceof RequestMsg) {
            RequestMsg req = (RequestMsg) message;
            if(req.code == RequestMsg.Code.ROOM) {
                receiver.ensureView(req.levels);
                receiver.showLevelSelector(selectedLevel -> {
                    String room = mapLevelToRoom(selectedLevel);
                    receiver.send(new SubmitMsg(SubmitMsg.Code.ROOM, room));
                });
                return;
            }
            else {
                logger.warn("Message inattendu pendant le choix de room: {}", req.code);
                return;
            }
        }
        else if (message instanceof ReturnMsg) {
            ReturnMsg ret = (ReturnMsg) message;
            if (ret.code == ReturnMsg.Code.ROOM_OK) {
                logger.info("Salle acceptée, en attente d'autres joueurs...");
                receiver.setState(new WaitingState());
                return;
            }
            else if (ret.code == ReturnMsg.Code.ROOM_INVALID) {
                logger.warn("Salle invalide.");
                return;
            }
            else if (ret.code == ReturnMsg.Code.ERROR) {
                logger.error("Erreur serveur: {}", ret.text == null ? "" : ret.text);
                return;
            }
        }
        else {
            logger.warn("Message inattendu pendant le choix de room: {}", message.getClass().getSimpleName());
            return;
        }
    }

    /**
     * Mappe un niveau sélectionné à une salle de jeu. Si le nom du niveau contient des indices de duel, retourne "duel", sinon retourne "solo".
     * 
     * @param selectedLevel
     * @return
     */
    private String mapLevelToRoom(LevelInfo selectedLevel) {
        if (selectedLevel == null || selectedLevel.name == null) {
            return "solo";
        }
        String lowerName = selectedLevel.name.toLowerCase();
        if (lowerName.contains("twopacman") || lowerName.contains("duel") || lowerName.contains("2")) {
            return "duel";
        }
        return "solo";
    }
}
