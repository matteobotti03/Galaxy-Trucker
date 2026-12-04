package it.polimi.ingsw.galaxytrucker.network.message.flightPhase;

import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;
import it.polimi.ingsw.galaxytrucker.model.FlightBoard;
import it.polimi.ingsw.galaxytrucker.network.Server;
import it.polimi.ingsw.galaxytrucker.network.message.Message;

public class ShowFlightboardResponse extends Message {
    FlightBoard flightBoard;

    public ShowFlightboardResponse(FlightBoard flightBoard) {
        super(Server.SERVER_NAME, MessageType.SHOW_FLIGHT_BOARD_RESPONSE, null);
        this.flightBoard = flightBoard;
    }

    public FlightBoard getFlightBoard() {return flightBoard;}
}
