package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;


public class ShowShipboardResponse extends Message {
    Shipboard shipboard;
    Integer credits;
    Integer lastCredit;

    public ShowShipboardResponse(Shipboard shipboard, Integer credits, Integer lastCredit) {
        super(Server.SERVER_NAME, MessageType.SHOW_SHIPBOARD_RESPONSE, null);
        this.shipboard = shipboard;
        this.credits = credits;
        this.lastCredit = lastCredit;
    }

    public Shipboard getShipboard() {return shipboard;}

    public Integer getCredits() {return credits;}

    public Integer getLastCredit() {return lastCredit;}
}
