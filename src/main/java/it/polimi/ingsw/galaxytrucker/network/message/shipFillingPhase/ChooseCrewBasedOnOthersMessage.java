package it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ChooseCrewBasedOnOthersMessage extends Message {
    private final boolean choice;

    public ChooseCrewBasedOnOthersMessage(String sender, boolean choice, String lobbyId) {
        super(sender, MessageType.CHOOSE_CREW_BASED_ON_OTHERS_MESSAGE, lobbyId);
        this.choice = choice;
    }

    public boolean getChoice() {
        return choice;
    }
}
