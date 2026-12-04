package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ChooseFromStandbyPiecesRequest extends Message {

    public ChooseFromStandbyPiecesRequest(String sender, String lobbyId) {
        super(sender, MessageType.CHOOSE_FROM_STANDBY_PIECES_REQUEST, lobbyId);

    }

}
