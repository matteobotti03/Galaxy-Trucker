package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class ChooseLandingPlanetRequest extends Message {
    int maxNumber;
    private final Shipboard shipboard;
    private final AdventureCard card;

    public ChooseLandingPlanetRequest(int maxNumber, Shipboard shipboard, AdventureCard card) {
        super(Server.SERVER_NAME, MessageType.CHOOSE_LANDING_PLANET_REQUEST, null);
        this.maxNumber = maxNumber;
        this.shipboard = shipboard;
        this.card = card;
    }

    public int getMaxNumber() {return maxNumber;}

    public Shipboard getShipboard() {return shipboard;}

    public AdventureCard getCard() {return card;}
}
