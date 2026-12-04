package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class NumDoubleCannonsActivationResponse extends Message {
    private int numDoubleCannons;

    public NumDoubleCannonsActivationResponse(String sender, int numDoubleCannons, String lobbyId) {
        super(sender, MessageType.NUM_DOUBLE_CANNONS_ACTIVATION_RESPONSE, lobbyId);
        this.numDoubleCannons = numDoubleCannons;
    }

    public int getNumDoubleCannons() {
        return numDoubleCannons;
    }

    @Override
    public String toString() {
        return "NumDoubleCannonsActivationResponse{" +
                "sender=" + sender +
                ", numDoubleCannons=" + numDoubleCannons +
                '}';
    }
}
