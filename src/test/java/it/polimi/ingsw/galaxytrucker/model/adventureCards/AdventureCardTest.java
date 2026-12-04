package it.polimi.ingsw.galaxytrucker.model.adventureCards;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.controller.visitor.ResolveVisitor;
import it.polimi.ingsw.galaxytrucker.controller.visitor.Visitor;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.network.message.GenericMessage;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class AdventureCardTest {
    AdventureCard card = new Epidemic("", "");

    @Test
    void checkCardResolved() {
        assertFalse(card.isCardResolved());
        card.setCardResolved(true);
        assertTrue(card.isCardResolved());
    }

    @Test
    void testAccept() throws InsufficientAstronautsException {
        Message m = new GenericMessage("some message");
        ResolveVisitor rv = new ResolveVisitor(new Game(2), new Player("", new Shipboard()), new GameController(2));
        card.accept(rv, m);
    }

    @Test
    void test_getImagePath() {
        assertEquals("", card.getImagePath());
        AdventureCard card1 = new OpenSpace("openSpace", "testImagePath");
        assertEquals("testImagePath", card1.getImagePath());
    }
}