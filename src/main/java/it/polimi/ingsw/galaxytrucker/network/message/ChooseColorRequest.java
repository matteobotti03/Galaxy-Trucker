package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class ChooseColorRequest extends Message {
    String color;

    public ChooseColorRequest(String sender, String color, String lobbyId) {
        super(sender, MessageType.CHOOSE_COLOR, lobbyId);
        this.color = color;
    }

    public String getColor() {
        return color;
    }

}
