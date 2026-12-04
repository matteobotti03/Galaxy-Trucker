package it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ChooseToFillCabinRequest extends Message {

    public ChooseToFillCabinRequest(String sender, String lobbyId) {
        super(sender, MessageType.CHOOSE_TO_FILL_CABIN_REQUEST, lobbyId);
    }
}
