package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ClaimRewardResponse extends Message {
    private boolean response;
    public ClaimRewardResponse(String sender, boolean response, String lobbyId) {
        super(sender, MessageType.CLAIM_REWARD_RESPONSE, lobbyId);
        this.response = response;
    }

    public boolean getResponse() {return response;}

    @Override
    public String toString() {
        return "ClaimRewardResponse{" +
                "sender=" + sender +
                ", response=" + response +
                '}';
    }
}
