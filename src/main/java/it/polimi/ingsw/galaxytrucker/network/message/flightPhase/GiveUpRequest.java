package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class GiveUpRequest extends Message {
    boolean giveUp;

    public GiveUpRequest(String sender, boolean giveUp, String lobbyId) {
        super(sender, MessageType.GIVEUP_REQUEST, lobbyId);
        this.giveUp = giveUp;
    }

    public boolean getGiveUp() {
        return giveUp;
    }
}
