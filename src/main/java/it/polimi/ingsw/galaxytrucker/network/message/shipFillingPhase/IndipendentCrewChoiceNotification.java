package it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class IndipendentCrewChoiceNotification extends Message {
    public IndipendentCrewChoiceNotification() {
        super(Server.SERVER_NAME, MessageType.INDIPENDENT_CREW_CHOICE_NOTIFICATION, null);
    }
}
