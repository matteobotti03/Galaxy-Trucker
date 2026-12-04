package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

import javax.smartcardio.Card;

public class StartResolvingCardPhaseNotification extends Message {
    private final String activePlayer;
    private final AdventureCard cardDrawn;

    public StartResolvingCardPhaseNotification(String activePlayer, AdventureCard cardDrawn) {
        super(Server.SERVER_NAME, MessageType.START_RESOLVING_CARD_PHASE_NOTIFICATION, null);
        this.activePlayer = activePlayer;
        this.cardDrawn = cardDrawn;
    }

    public String getActivePlayer() {
        return activePlayer;
    }

    public AdventureCard getCardDrawn() {
        return cardDrawn;
    }
}
