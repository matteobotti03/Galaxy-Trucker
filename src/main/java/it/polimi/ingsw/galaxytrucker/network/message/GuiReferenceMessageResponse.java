package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.Server;

public class GuiReferenceMessageResponse extends Message {
    private Shipboard shipboard;
    private Integer credits;


    public GuiReferenceMessageResponse(Shipboard shipboard, Integer credits) {
        super(Server.SERVER_NAME, MessageType.GUI_REFERENCE, null);
        this.shipboard = shipboard;
        this.credits = credits;

    }

    public Shipboard getShipboard() {return shipboard;}

    public Integer getCredits() {return credits;}
}
