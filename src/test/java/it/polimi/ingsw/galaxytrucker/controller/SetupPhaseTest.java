package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.StartFirstTimerRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SetupPhaseTest {
    SetupPhase setupPhase = new SetupPhase();

    @Test
    void testSetupPhase() {
        assertDoesNotThrow(() -> setupPhase.handleMessage(new StartFirstTimerRequest("", "")));
    }

}