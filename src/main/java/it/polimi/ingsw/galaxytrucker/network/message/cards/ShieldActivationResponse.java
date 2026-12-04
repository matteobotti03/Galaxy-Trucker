package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ShieldActivationResponse extends Message {
    private boolean response;

    public ShieldActivationResponse(String sender, boolean response, String lobbyId) {
        super(sender, MessageType.SHIELD_ACTIVATION_RESPONSE, lobbyId);
        this.response = response;
    }

    public boolean getResponse() {return response;}

    @Override
    public String toString() {
        return "ShieldActivationResponse{" +
                "sender=" + sender +
                ", response=" + response +
                '}';
    }
}
