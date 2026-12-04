package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.adventureCardDecks.ThreeCardsDeck;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class WatchingCardsNotification extends Message {
    private final ThreeCardsDeck threeCardsDeck;
    private final int index;

    public WatchingCardsNotification(ThreeCardsDeck threeCardsDeck, int index) {
        super(Server.SERVER_NAME, MessageType.WATCHING_CARDS_NOTIFICATION, null);
        this.threeCardsDeck = threeCardsDeck;
        this.index = index;
    }

    public ThreeCardsDeck getThreeCardsDeck() {
        return threeCardsDeck;
    }

    public int getIndex() {
        return index;
    }
}
