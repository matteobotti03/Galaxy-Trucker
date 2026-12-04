package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class NewAdventureCardDrawnNotification extends Message {
    private AdventureCard adventureCard;

    public NewAdventureCardDrawnNotification(AdventureCard adventureCard) {
        super(Server.SERVER_NAME, MessageType.NEW_ADVENTURE_CARD_DRAWN_NOTIFICATION, null);
        this.adventureCard = adventureCard;
    }

    public AdventureCard getAdventureCard() {return adventureCard;}

    @Override
    public String toString() {
        return "NewAdventureCardDrawnNotification{" +
                "Server.SERVER_NAME=" + Server.SERVER_NAME +
                ", adventureCard=" + adventureCard +
                '}';
    }
}
