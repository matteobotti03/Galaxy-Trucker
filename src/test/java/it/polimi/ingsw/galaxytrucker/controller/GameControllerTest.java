package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.enumerations.Color;
import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.enumerations.GameState;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.*;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cabins;
import it.polimi.ingsw.galaxytrucker.model.pieces.DoubleCannon;
import it.polimi.ingsw.galaxytrucker.model.pieces.Engine;
import it.polimi.ingsw.galaxytrucker.network.message.ChooseColorRequest;
import it.polimi.ingsw.galaxytrucker.network.message.ChooseColorResponse;
import it.polimi.ingsw.galaxytrucker.network.message.GuiReferenceMessageRequest;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.GiveUpRequest;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.LoginRequestMessage;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GameControllerTest {
    GameController controller;
    Player player1;
    Player player2;
    String player1Name;
    String player2Name;
    Shipboard shipboard1;
    Shipboard shipboard2;
    Game game;
    VirtualView virtualView1;
    VirtualView virtualView2;

    @BeforeEach
    void setUp() {
        controller = new GameController(2);
        controller.setNumPlayers(2);
        virtualView1 = mock(VirtualView.class);
        virtualView2 = mock(VirtualView.class);
        player1Name = "player1";
        player2Name = "player2";
        game = controller.getGame();
        game.addPlayer(player1Name, virtualView1);
        game.addPlayer(player2Name, virtualView2);
        player1 = controller.getGame().getFlightBoard().getPlayerByNickname(player1Name);
        player2 = controller.getGame().getFlightBoard().getPlayerByNickname(player2Name);
        shipboard1 = player1.getShipboard();
        shipboard2 = player2.getShipboard();
        controller.setVirtualViews(game.getVirtualViews());

    }

    @Test
    void testConstructor() {
        assertNotNull(controller.getVirtualViews());
        assertNotNull(controller.getGame());
        assertEquals(2, controller.getNumPlayers());
        assertEquals(GameState.LOGIN_PHASE, controller.getCurrentState());
        assertTrue(controller.getVirtualViewsOfPlayersWhoGaveUp().isEmpty());
    }

    @Test
    void testSetAndGetActivePlayer() {
        controller.setActivePlayer(player1);
        assertEquals(player1, controller.getActivePlayer());
    }

    @Test
    void testSetAndGetNumPlayers() {
        controller.setNumPlayers(3);
        assertEquals(3, controller.getNumPlayers());
    }

    @Test
    void testChangeGameState() {
        controller.changeGameState(GameState.DRAW_PHASE);

        assertEquals(GameState.DRAW_PHASE, controller.getCurrentState());
    }

    @Test
    void testSetterAndGetterOfCurrentAdventureCard() {
        AdventureCard adventureCard1 = mock(AdventureCard.class);
        controller.setCurrentAdventureCard(adventureCard1);
        assertEquals(adventureCard1, controller.getCurrentAdventureCard());
    }

    @Test
    void testAddAndRemovePlayer() {
        controller.removePlayer(player1Name, null);
        assertFalse(controller.getGame().getPlayers().contains(controller.getGame().getFlightBoard().getPlayerByNickname(player1Name)));

        controller.addPlayer(player1Name, null);
        assertTrue(controller.getGame().getPlayers().contains(controller.getGame().getFlightBoard().getPlayerByNickname(player1Name)));

        //Now the lobby is full

        controller.addPlayer("Mirko", null);
        assertFalse(controller.getGame().getPlayers().contains(controller.getGame().getFlightBoard().getPlayerByNickname("Mirko")));

        controller.removePlayer("Mirko", null);
        assertFalse(controller.getGame().getPlayers().contains(controller.getGame().getFlightBoard().getPlayerByNickname("Mirko")));


        controller.removePlayer(player1Name, null);
        controller.removePlayer(player2Name, null);

        //Now the lobby is empty

        controller.setNumPlayers(0);
        controller.addPlayer(player1Name, null);
        assertTrue(controller.getGame().getPlayers().contains(controller.getGame().getFlightBoard().getPlayerByNickname(player1Name)));


    }

    @Test
    void testCheckNameAvailability() {
        assertFalse(controller.checkNameAvailability(player1Name, null));
        assertFalse(controller.checkNameAvailability("", null));
        assertTrue(controller.checkNameAvailability("Mario", null));

    }

    @Test
    void testGetNicknameFromVirtualView() {
        assertEquals(player1Name, controller.getNicknameFromVirtualView(virtualView1));
        VirtualView vv = mock(VirtualView.class);
        assertNull(controller.getNicknameFromVirtualView(vv));
    }

    @Test
    void testStartTimer() {
        controller.startTimer(virtualView1);

        verify(virtualView1).showGenericMessage(TUI.YELLOW_BG + "The hourglass has been turned for the first time!" + TUI.RESET);
        verify(virtualView2).showGenericMessage(TUI.YELLOW_BG + "The hourglass has been turned for the first time!" + TUI.RESET);

        verify(virtualView1).startDrawingPhaseNotification();
        verify(virtualView2).startDrawingPhaseNotification();
    }

    @Test
    void testHandleAllPlayersConnected() {
        controller.handleAllPlayersConnected();

        assertEquals(GameState.DRAW_PHASE, controller.getCurrentState());
    }

    @Test
    void testSwitchToErrorCheckingPhase() {

        Engine engine = new Engine("", 3, 3, 3, 3, 1, "");
        engine.turnRight();
        shipboard1.placePiece(3, 3 , engine);

        Cabins cabins2 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins2.setCabinWithAstronauts();
        shipboard2.placePiece(3, 4, cabins2);

        Cabins cabins1 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins1.setCabinWithAstronauts();
        shipboard1.placePiece(3, 4, cabins1);

        controller.switchToErrorCheckingPhase();

        // The direction of the engine is wrong

        assertEquals(GameState.ERROR_CHECKING_PHASE, controller.getCurrentState());
    }

    @Test
    void testSwitchToShipFillingPhase() {
        controller.switchToShipFillingPhase();

        assertEquals(GameState.SHIP_FILLING_PHASE, controller.getCurrentState());
    }


    @Test
    void testSwitchToEliminationCheckingPhase_bothPlayersElimination_reasonNoAstronauts() {
        controller.switchToEliminationCheckingPhase();

        assertEquals(GameState.END_GAME_PHASE, controller.getCurrentState());
    }

    @Test
    void testSwitchToEliminationCheckingPhase() {
        Cabins cabins = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins.setCabinWithAstronauts();
        shipboard1.placePiece(3, 3 , cabins);
        controller.switchToEliminationCheckingPhase();

        assertEquals(GameState.ELIMINATION_CHECKING_PHASE, controller.getCurrentState());
    }

    @Test
    void testSwitchToEndPhase() {
        controller.switchToEndPhase();

        assertEquals(GameState.END_GAME_PHASE, controller.getCurrentState());
    }


    @Test
    void testIsGamePaused() {
        assertFalse(controller.isGamePaused());
    }

    @Test
    void testHandleGiveUpRequest() {
        controller.handleGiveUpRequest(new GiveUpRequest(player1Name, true, null));
        assertFalse(controller.getGame().getPlayers().contains(player1));

        controller.handleGiveUpRequest(new GiveUpRequest(player2Name, true, null));
        assertFalse(controller.getGame().getPlayers().contains(player2));

        assertEquals(GameState.END_GAME_PHASE, controller.getCurrentState());

    }

    @Test
    void testReadMessage() throws InsufficientAstronautsException {
        controller.readMessage(new LoginRequestMessage("", ""));

        assertFalse(controller.isGamePaused());
    }

    @Test
    void testReadMessage_nullState() throws InsufficientAstronautsException {
        controller.changeGameState(null);
        controller.readMessage(new LoginRequestMessage("", ""));
        // Executes the System.out.println("No handler for current state.");
    }

    @Test
    void testHandleResolvingCardPhase() throws InsufficientAstronautsException {
        Message message = mock(Message.class);
        AdventureCard card = mock(AdventureCard.class);

        controller.handleResolvingCardPhase(message, card);

        verify(card).accept(controller.getResolveVisitor(), message);
    }

    @Test
    void testHandleLogin() {
        controller.handleLogin(player1Name, virtualView1);
        verify(virtualView1).showGenericMessage("No more players allowed.");

        controller.removePlayer(player1Name,  virtualView1);
        controller.removePlayer(player2Name, virtualView2);

        // Now the lobby is empty

        controller.handleLogin(player1Name, virtualView1);
        verify(virtualView1).askNumberOfPlayers();
        verify(virtualView1).showGenericMessage("Still waiting for players...");

        // Now there is 1 out of 2 players in the lobby

        controller.handleLogin(player2Name, virtualView2);
        verify(virtualView1).showGenericMessage("Players connected: " + controller.getVirtualViews().size() + "/" + controller.getNumPlayers());
        verify(virtualView2).showGenericMessage("Players connected: " + controller.getVirtualViews().size() + "/" + controller.getNumPlayers());

        verify(virtualView2).waitToStartFirstTimerNotification();

        verify(virtualView1).showGenericMessage("All players are connected. Initializing the game...");
        verify(virtualView2).showGenericMessage("All players are connected. Initializing the game...");

    }

    @Test
    void startResolvingCardPhase_nullCard() {
        controller.startResolvingCardPhase();

        assertEquals(GameState.END_GAME_PHASE, controller.getCurrentState());
    }

    @Test
    void testSendFirstMessageRequest_wrongTypeOfCard() {
        controller.setCurrentAdventureCard(new AdventureCard("", ""){});
        controller.setActivePlayer(player1);

        controller.sendFirstMessageRequest();
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! This type of adventure card does not exist!" + TUI.RESET);

    }

    @Test
    void testSendFirstMessageRequest_allCards() {
        controller.sendFirstMessage(player1, mock(AbandonedShip.class));
        controller.sendFirstMessage(player1, mock(AbandonedStation.class));
        controller.sendFirstMessage(player1, mock(PlanetCard.class));
        verify(virtualView1, times(3)).askToPlayCard();

        controller.sendFirstMessage(player1, mock(OpenSpace.class));
        verify(virtualView1).askNumDoubleEnginesActivation(shipboard1);

        controller.sendFirstMessage(player1, mock(Pirates.class));
        controller.sendFirstMessage(player1, mock(Slavers.class));
        controller.sendFirstMessage(player1, mock(Smugglers.class));
        controller.sendFirstMessage(player1, mock(CombatZone2.class));
        verify(virtualView1, times(4)).askNumDoubleCannonsActivation(shipboard1);

        controller.sendFirstMessage(player1, mock(MeteorSwarm.class));
        verify(virtualView1).askToRollDice();

        controller.sendFirstMessage(player1, mock(Epidemic.class));

        controller.sendFirstMessage(player1, mock(StarDust.class));


        player1.getShipboard().getRocket().setCurrentPosition(game.getFlightBoard().getPath()[9]);
        player2.getShipboard().getRocket().setCurrentPosition(game.getFlightBoard().getPath()[7]);
        player1.getShipboard().getRocket().setTotFlightDays(9);
        player2.getShipboard().getRocket().setTotFlightDays(7);
        game.getFlightBoard().getPath()[9].setOccupied();
        game.getFlightBoard().getPath()[7].setOccupied();

        Cabins cabins2 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins2.setCabinWithAstronauts();
        shipboard2.placePiece(3, 4, cabins2);

        Cabins cabins1 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins1.setCabinWithAstronauts();
        cabins1.removeAstronauts(1);
        shipboard1.placePiece(3, 4, cabins1);
        List<CannonFire> combatZoneCannonFireList = new ArrayList<>();
        CannonFire czcf1 = new CannonFire(false, Coordinate.SOUTH);
        combatZoneCannonFireList.add(czcf1);
        CannonFire czcf2 = new CannonFire(true, Coordinate.SOUTH);
        combatZoneCannonFireList.add(czcf2);
        CombatZone1 cz1 = new CombatZone1("Combat Zone 1", 3, 2, combatZoneCannonFireList, "");
        controller.sendFirstMessage(player1, cz1);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship had the fewest crew members, so you lose 3 flight days!" + TUI.RESET);

        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + player1Name + "'s ship had the fewest crew members, so he loses 3 flight days!" + TUI.RESET);
        verify(virtualView2).resolvingCardPhaseNotification(player1Name, cz1);

        verify(virtualView1, times(2)).askNumDoubleEnginesActivation(shipboard1);

    }

    @Test
    void testStartResolvingCardPhase_onePlayerAndOneCard() {
        controller.removePlayer(player1Name, virtualView1);
        AdventureCard card = new CombatZone1("Combat Zone 1", 1, 1, null, "");
        controller.getGame().addToTwelveCardDeck_for_test(card);
        controller.startResolvingCardPhase();
        verify(virtualView2).showAdventureCard(card);
        verify(virtualView2).showGenericMessage("This adventure card was drawn, but there is only 1 active player, so it must be skipped!");
        assertEquals(GameState.END_GAME_PHASE, controller.getCurrentState());

    }

    @Test
    void testStartResolvingCardPhase_epidemicCard() {
        DoubleCannon dc =  new DoubleCannon("", 3, 3, 3, 3, 2, "");
        shipboard1.placePiece(3, 4, dc);

        player1.getShipboard().getRocket().setCurrentPosition(game.getFlightBoard().getPath()[9]);
        player2.getShipboard().getRocket().setCurrentPosition(game.getFlightBoard().getPath()[7]);
        player1.getShipboard().getRocket().setTotFlightDays(9);
        player2.getShipboard().getRocket().setTotFlightDays(7);
        game.getFlightBoard().getPath()[9].setOccupied();
        game.getFlightBoard().getPath()[7].setOccupied();

        Epidemic card = new Epidemic("", "");
        controller.getGame().addToTwelveCardDeck_for_test(card);
        controller.startResolvingCardPhase();

        verify(virtualView1).showGenericMessage("This is the drawn card:");
        verify(virtualView1).showAdventureCard(card);
        verify(virtualView1).showGenericMessage("It will be automatically executed");
        verify(virtualView2).showGenericMessage("This is the drawn card:");
        verify(virtualView2).showAdventureCard(card);
        verify(virtualView2).showGenericMessage("It will be automatically executed");

        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void testStartResolvingCardPhase_starDustCard() {
        player1.getShipboard().getRocket().setCurrentPosition(game.getFlightBoard().getPath()[9]);
        player2.getShipboard().getRocket().setCurrentPosition(game.getFlightBoard().getPath()[7]);
        player1.getShipboard().getRocket().setTotFlightDays(9);
        player2.getShipboard().getRocket().setTotFlightDays(7);
        game.getFlightBoard().getPath()[9].setOccupied();
        game.getFlightBoard().getPath()[7].setOccupied();

        StarDust card = new StarDust("", "");
        controller.getGame().addToTwelveCardDeck_for_test(card);
        controller.startResolvingCardPhase();

        verify(virtualView1).showGenericMessage("This is the drawn card:");
        verify(virtualView1).showAdventureCard(card);
        verify(virtualView1).showGenericMessage("It will be automatically executed");
        verify(virtualView2).showGenericMessage("This is the drawn card:");
        verify(virtualView2).showAdventureCard(card);
        verify(virtualView2).showGenericMessage("It will be automatically executed");

        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }


    @Test
    void testStartResolvingCardPhase_defaultCard() {
        player1.getShipboard().getRocket().setCurrentPosition(game.getFlightBoard().getPath()[9]);
        player2.getShipboard().getRocket().setCurrentPosition(game.getFlightBoard().getPath()[7]);
        player1.getShipboard().getRocket().setTotFlightDays(9);
        player2.getShipboard().getRocket().setTotFlightDays(7);
        game.getFlightBoard().getPath()[9].setOccupied();
        game.getFlightBoard().getPath()[7].setOccupied();

        AbandonedShip card = new AbandonedShip("", 1, 1, 1, "");
        controller.getGame().addToTwelveCardDeck_for_test(card);
        controller.startResolvingCardPhase();

        verify(virtualView1).startResolvingCardPhaseNotification(player1Name, card);
        verify(virtualView2).startResolvingCardPhaseNotification(player1Name, card);

    }

    @Test
    void testStartPeriodicMessage() throws InterruptedException {
        controller.startPeriodicMessage(new GuiReferenceMessageRequest(player1Name, ""));
        Thread.sleep(200);
        verify(virtualView1).showShipboard(player1.getShipboard(), player1.getTotCredits(), player1.getLastCredits());
        verify(virtualView1).showShipboard(player2.getShipboard(), player2.getTotCredits(), player2.getLastCredits());

    }

    @Test
    void testChooseColorController_twoPlayers() {
        controller.chooseColorController(new ChooseColorRequest(null, null, null));
        controller.chooseColorController(new ChooseColorRequest(player1Name, "red", ""));
        assertEquals("red", player1.getColor());

        ArgumentCaptor<ChooseColorResponse> captor = ArgumentCaptor.forClass(ChooseColorResponse.class);

        verify(virtualView1).showMessage(captor.capture());

        ChooseColorResponse response = captor.getValue();
        assertTrue((response).success());

        controller.chooseColorController(new ChooseColorRequest(player2Name, "red", ""));

        ArgumentCaptor<ChooseColorResponse> captor2 = ArgumentCaptor.forClass(ChooseColorResponse.class);

        verify(virtualView2).showMessage(captor2.capture());

        ChooseColorResponse response2 = captor2.getValue();
        assertFalse((response2).success());

        controller.chooseColorController(new ChooseColorRequest(player2Name, "blue", ""));
        assertEquals("blue", player2.getColor());

        verify(virtualView1).waitToStartTimerNotificationGui();
        verify(virtualView2).waitToStartTimerNotificationGui();
    }

    @Test
    void testChooseColorController_otherColors() {
        controller.chooseColorController(new ChooseColorRequest(player1Name, "yellow", ""));
        assertEquals("yellow", player1.getColor());

        ArgumentCaptor<ChooseColorResponse> captor = ArgumentCaptor.forClass(ChooseColorResponse.class);

        verify(virtualView1).showMessage(captor.capture());

        ChooseColorResponse response = captor.getValue();
        assertTrue((response).success());

        controller.chooseColorController(new ChooseColorRequest(player2Name, "green", ""));
        assertEquals("green", player2.getColor());

        verify(virtualView1).waitToStartTimerNotificationGui();
        verify(virtualView2).waitToStartTimerNotificationGui();
    }


}