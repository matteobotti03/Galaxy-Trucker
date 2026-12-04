package it.polimi.ingsw.galaxytrucker.network.message.errorCheckingPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;



public class StartErrorCheckingPhaseNotification extends Message {
    public StartErrorCheckingPhaseNotification() {
        super(Server.SERVER_NAME, MessageType.START_ERROR_CHECKING_PHASE_NOTIFICATION, null);
    }
}
