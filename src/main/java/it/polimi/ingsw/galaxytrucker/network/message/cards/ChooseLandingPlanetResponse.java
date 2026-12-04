package it.polimi.ingsw.galaxytrucker.network.message.cards;

import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.enumerations.MessageType;

public class ChooseLandingPlanetResponse extends Message {
    private int numberOfPlanet;

    public ChooseLandingPlanetResponse(String sender, int numberOfPlanet, String lobbyId) {
        super(sender, MessageType.CHOOSE_LANDING_PLANET_RESPONSE, lobbyId);
        this.numberOfPlanet = numberOfPlanet;
    }

    public int getNumberOfPlanet() {return numberOfPlanet;}

    @Override
    public String toString() {
        return "ChooseLandingPlanetResponse{" +
                "sender=" + sender +
                ", numberOfPlanet=" + numberOfPlanet +
                '}';
    }
}
