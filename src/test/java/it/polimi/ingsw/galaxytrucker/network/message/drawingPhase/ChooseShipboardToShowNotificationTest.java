package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChooseShipboardToShowNotificationTest {
    @Test
    void testConstructor() {
        List<String> names = new ArrayList<>();
        names.add("Giuseppe");
        names.add("Emanuele");

        ChooseShipboardToShowNotification message = new ChooseShipboardToShowNotification(names);

        assertEquals(Server.SERVER_NAME, message.getSender());
        assertEquals(MessageType.CHOOSE_SHIPBOARD_TO_SHOW_NOTIFICATION, message.getType());
        assertNull(message.getLobbyId());
        assertEquals(names, message.getPlayerNames());

    }

}