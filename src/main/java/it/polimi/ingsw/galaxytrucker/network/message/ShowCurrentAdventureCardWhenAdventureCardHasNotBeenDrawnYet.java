package it.polimi.ingsw.galaxytrucker.network.message;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;

public class ShowCurrentAdventureCardWhenAdventureCardHasNotBeenDrawnYet extends Message {

    public ShowCurrentAdventureCardWhenAdventureCardHasNotBeenDrawnYet (){
        super(Server.SERVER_NAME, MessageType.SHOW_CURRENT_ADVENTURE_CARD_RESPONSE, null);
    }

}
