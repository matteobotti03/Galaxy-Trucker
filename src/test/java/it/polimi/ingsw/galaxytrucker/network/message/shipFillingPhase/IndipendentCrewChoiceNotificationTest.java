package it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IndipendentCrewChoiceNotificationTest {
    @Test
    void constructor_setsCorrectSender() {
        IndipendentCrewChoiceNotification message = new IndipendentCrewChoiceNotification();
        assertEquals(Server.SERVER_NAME, message.getSender());
    }

    @Test
    void constructor_setsCorrectMessageType() {
        IndipendentCrewChoiceNotification message = new IndipendentCrewChoiceNotification();
        assertEquals(MessageType.INDIPENDENT_CREW_CHOICE_NOTIFICATION, message.getType());
    }
}