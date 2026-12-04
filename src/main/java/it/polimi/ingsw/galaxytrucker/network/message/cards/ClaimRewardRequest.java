package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ClaimRewardRequest extends Message {
    private final AdventureCard card;

    public ClaimRewardRequest(AdventureCard card) {
        super(Server.SERVER_NAME, MessageType.CLAIM_REWARD_REQUEST, null);
        this.card = card;
    }

    public AdventureCard getCard() {
        return card;
    }
}
