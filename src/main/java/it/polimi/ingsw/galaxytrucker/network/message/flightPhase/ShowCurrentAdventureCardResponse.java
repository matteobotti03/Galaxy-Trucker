package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ShowCurrentAdventureCardResponse extends Message {
    private final AdventureCard adventureCard;

    public ShowCurrentAdventureCardResponse(AdventureCard adventureCard) {
        super(Server.SERVER_NAME, MessageType.SHOW_CURRENT_ADVENTURE_CARD_RESPONSE, null);
        this.adventureCard = adventureCard;
    }

    public AdventureCard getAdventureCard() {
        return adventureCard;
    }
}
