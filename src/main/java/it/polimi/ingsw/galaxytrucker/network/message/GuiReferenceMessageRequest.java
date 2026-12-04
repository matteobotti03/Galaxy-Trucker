package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class GuiReferenceMessageRequest extends Message {

    public GuiReferenceMessageRequest(String sender, String lobbyId) {
        super(sender, MessageType.GUI_REFERENCE, lobbyId);

    }

    @Override
    public String toString() {
        return "";
    }
}
