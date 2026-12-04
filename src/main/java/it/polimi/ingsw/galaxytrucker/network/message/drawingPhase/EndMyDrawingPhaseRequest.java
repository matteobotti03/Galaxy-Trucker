package it.polimi.ingsw.galaxytrucker.network.message.drawingPhase;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;


public class EndMyDrawingPhaseRequest extends Message {
    public EndMyDrawingPhaseRequest(String sender, String lobbyId) {super(sender, MessageType.END_MY_DRAWING_PHASE_REQUEST, lobbyId);}
}
