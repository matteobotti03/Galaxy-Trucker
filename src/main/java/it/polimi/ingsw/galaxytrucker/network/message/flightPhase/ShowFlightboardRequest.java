package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class ShowFlightboardRequest extends Message {
    public ShowFlightboardRequest(String Sender, String lobbyId) {super(Sender, MessageType.SHOW_FLIGHT_BOARD_REQUEST, lobbyId);}
}
