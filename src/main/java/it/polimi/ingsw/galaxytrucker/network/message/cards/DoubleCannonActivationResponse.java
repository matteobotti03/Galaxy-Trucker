package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class DoubleCannonActivationResponse extends Message {
    private boolean response;

    public DoubleCannonActivationResponse(String sender, boolean response, String lobbyId) {
        super(sender, MessageType.DOUBLE_CANNON_ACTIVATION_RESPONSE, lobbyId);
        this.response = response;
    }

    public boolean getResponse() {return response;}

    @Override
    public String toString() {
        return "DoubleCannonActivationResponse{" +
                "sender=" + sender +
                ", response=" + response +
                '}';
    }
}
