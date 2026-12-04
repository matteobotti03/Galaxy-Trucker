package it.polimi.ingsw.galaxytrucker.controller;

import it.polimi.ingsw.galaxytrucker.model.Game;
import it.polimi.ingsw.galaxytrucker.model.Player;
import it.polimi.ingsw.galaxytrucker.model.Shipboard;
import it.polimi.ingsw.galaxytrucker.model.pieces.Cabins;
import it.polimi.ingsw.galaxytrucker.network.message.cards.NumDoubleCannonsActivationResponse;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowAnotherShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowMyShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowPlayersShipboard;
import it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase.CabinChosenMessage;
import it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase.ChooseCrewBasedOnOthersMessage;
import it.polimi.ingsw.galaxytrucker.network.message.shipFillingPhase.ChooseToFillCabinRequest;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedList;
import java.util.List;

import static org.mockito.Mockito.*;

class ShipFillingPhaseTest {
    GameController controller;
    ShipFillingPhase shipFillingPhase;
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
        shipFillingPhase = new ShipFillingPhase(controller);
        player1 = controller.getGame().getFlightBoard().getPlayerByNickname(player1Name);
        player2 = controller.getGame().getFlightBoard().getPlayerByNickname(player2Name);
        shipboard1 = player1.getShipboard();
        shipboard2 = player2.getShipboard();
        controller.setVirtualViews(game.getVirtualViews());

    }

    @Test
    void testShowMyShipboardRequest() {
        shipFillingPhase.handleMessage(new ShowMyShipboardRequest(player1Name, ""));

        verify(virtualView1).showGenericMessage("This is your ship:");
        verify(virtualView1).showShipboardResponse(shipboard1, player1.getTotCredits(), null);
    }

    @Test
    void testDefaultCase() {
        shipFillingPhase.handleMessage(new NumDoubleCannonsActivationResponse(player1Name, 0, ""));

        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void testShowPlayersShipboard() {
        shipFillingPhase.handleMessage(new ShowPlayersShipboard(player1Name, player2Name, ""));

        verify(virtualView1).showGenericMessage("This is the ship of " + player2Name);
        verify(virtualView1).showShipboardResponse(shipboard2, null, player2.getLastCredits());
    }

    @Test
    void testShowAnotherShipboardRequest() {
        shipFillingPhase.handleMessage(new ShowAnotherShipboardRequest(player1Name, ""));

        List<String> players = new LinkedList<>();
        players.add(player2Name);

        verify(virtualView1).chooseShipboardToShowNotification(players);
    }

    @Test
    void testChooseToFillCabinRequest() {
        shipFillingPhase.handleMessage(new ChooseToFillCabinRequest(player1Name, ""));

        verify(virtualView1).chooseCabinToFillNotification(shipboard1);
    }

    @Test
    void testCabinChosenMessage_emptySlot_withOtherEmptyCabinsInShipboard1() {
        Cabins cabins = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard1.placePiece(3, 3, cabins);

        shipFillingPhase.handleMessage(new CabinChosenMessage(player1Name, 8, 7, 0, ""));

        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! You need to enter valid coordinates or choose a different crew!" + TUI.RESET);
        verify(virtualView1).unlockMenuNotification();


    }

    @Test
    void testCabinChosenMessage_emptySlot_withOtherEmptyCabinsInShipboard2() {
        Cabins cabins = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard1.placePiece(3, 3, cabins);


        shipFillingPhase.handleMessage(new CabinChosenMessage(player1Name, 9, 3, 1, ""));

        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! You need to enter valid coordinates or choose a different crew!" + TUI.RESET);
        verify(virtualView1).unlockMenuNotification();

    }

    @Test
    void testCabinChosenMessage_emptySlot_withOtherEmptyCabinsInShipboard3() {
        Cabins cabins = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard1.placePiece(3, 3, cabins);


        shipFillingPhase.handleMessage(new CabinChosenMessage(player1Name, 6, 5, 2, ""));

        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! You need to enter valid coordinates or choose a different crew!" + TUI.RESET);
        verify(virtualView1).unlockMenuNotification();
    }

    @Test
    void testCabinChosenMessage_emptyCabins() {
        Cabins cabins = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard1.placePiece(3, 3, cabins);
        Cabins cabins2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard1.placePiece(3, 4, cabins2);


        shipFillingPhase.handleMessage(new CabinChosenMessage(player1Name, 7, 6, 0, ""));

        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Cabin filled." + TUI.RESET);
        verify(virtualView1).unlockMenuNotification();
    }


    @Test
    void testCabinChosenMessage_noOtherEmptyCabinsInShipboard() {

        Cabins cabins2 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins2.setCabinWithAstronauts();
        shipboard2.placePiece(3, 4, cabins2);

        Cabins cabins1 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins1.setCabinWithAstronauts();
        shipboard1.placePiece(3, 4, cabins1);


        shipFillingPhase.handleMessage(new CabinChosenMessage(player1Name, 7, 6, 0, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! You need to enter valid coordinates or choose a different crew!" + TUI.RESET);
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Your ship has been filled." + TUI.RESET);

        verify(virtualView1).waitOtherPlayersToFinish();

        shipFillingPhase.handleMessage(new CabinChosenMessage(player2Name, 7, 6, 0, ""));

        verify(virtualView2).showGenericMessage(TUI.RED_BG + "ERROR! You need to enter valid coordinates or choose a different crew!" + TUI.RESET);
        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "Your ship has been filled." + TUI.RESET);


    }


    @Test
    void testChooseCrewBasedOnOthersMessage_TwoPlayersEnterFalse_bothWithoutEmptyCabins() {
        Cabins cabins2 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins2.setCabinWithAstronauts();
        shipboard2.placePiece(3, 4, cabins2);

        Cabins cabins1 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins1.setCabinWithAstronauts();
        shipboard1.placePiece(3, 4, cabins1);



        shipFillingPhase.handleMessage(new ChooseCrewBasedOnOthersMessage(player1Name, false, ""));

        verify(virtualView1).waitOtherPlayersToFinish();


        shipFillingPhase.handleMessage(new ChooseCrewBasedOnOthersMessage(player2Name, false, ""));

        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Everyone chooses independently." + TUI.RESET);
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Your ship is already filled up!" + TUI.RESET);
        verify(virtualView1, times(2)).waitOtherPlayersToFinish();

        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "Everyone chooses independently." + TUI.RESET);
        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "Your ship is already filled up!" + TUI.RESET);
        verify(virtualView2).waitOtherPlayersToFinish();

        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "The ships are all filled with astronauts and aliens!" + TUI.RESET);
        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "The ships are all filled with astronauts and aliens!" + TUI.RESET);


    }

    @Test
    void testChooseCrewBasedOnOthersMessage_twoPlayersEnterFalse_oneWithAnEmptyCabin() {
        Cabins cabins2 = new Cabins("", 3, 3, 3, 3, 2, "");
        shipboard2.placePiece(3, 4, cabins2);

        Cabins cabins1 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins1.setCabinWithAstronauts();
        shipboard1.placePiece(3, 4, cabins1);



        shipFillingPhase.handleMessage(new ChooseCrewBasedOnOthersMessage(player1Name, false, ""));

        verify(virtualView1).waitOtherPlayersToFinish();


        shipFillingPhase.handleMessage(new ChooseCrewBasedOnOthersMessage(player2Name, false, ""));

        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Everyone chooses independently." + TUI.RESET);
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Your ship is already filled up!" + TUI.RESET);
        verify(virtualView1, times(2)).waitOtherPlayersToFinish();

        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "Everyone chooses independently." + TUI.RESET);
        verify(virtualView2).indipendentCrewChoiceNotification();
    }

    @Test
    void testChooseCrewBasedOnOthersMessage_playerEntersTrue_bothWithEmptyCabins() {
        Cabins cabins1 = new Cabins("", 3, 3, 3, 3, 2, "");
        //cabins1.setCabinWithAstronauts();
        shipboard1.placePiece(3, 4, cabins1);

        Cabins cabins2 = new Cabins("", 3, 3, 3, 3, 2, "");
        //cabins2.setCabinWithAstronauts();
        shipboard2.placePiece(3, 4, cabins2);

        shipFillingPhase.handleMessage(new ChooseCrewBasedOnOthersMessage(player1Name, true, ""));

        verify(virtualView1).showGenericMessage("");
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "It's your turn to fill the cabin!" + TUI.RESET);
        verify(virtualView1).indipendentCrewChoiceNotification();

        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "The ship filling phase will be done in order, now it's " + player1Name + "'s turn." + TUI.RESET);
        verify(virtualView2).waitOtherPlayersToFinish();

    }


    @Test
    void testChooseCrewBasedOnOthersMessage_playerEntersTrue_allWithoutEmptyCabins() {
        Cabins cabins1 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins1.setCabinWithAstronauts();
        shipboard1.placePiece(3, 4, cabins1);

        Cabins cabins2 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins2.setCabinWithAstronauts();
        shipboard2.placePiece(3, 4, cabins2);

        shipFillingPhase.handleMessage(new ChooseCrewBasedOnOthersMessage(player1Name, true, ""));

        //verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "The ship filling phase will be done in order, now it's " + null + "'s turn." + TUI.RESET);
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Your ship is already filled up!" + TUI.RESET);
        verify(virtualView1).waitOtherPlayersToFinish();

        //verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "The ship filling phase will be done in order, now it's " + null + "'s turn." + TUI.RESET);
        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "Your ship is already filled up!" + TUI.RESET);
        verify(virtualView2).waitOtherPlayersToFinish();

        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "The ships are all filled with astronauts and aliens!" + TUI.RESET);
        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "The ships are all filled with astronauts and aliens!" + TUI.RESET);


    }

    @Test
    void testChooseCrewBasedOnOthersMessage_playerEntersTrue_onlyOneWithEmptyCabins() {
        Cabins cabins1 = new Cabins("", 3, 3, 3, 3, 2, "");
        //cabins1.setCabinWithAstronauts();
        shipboard1.placePiece(3, 4, cabins1);

        Cabins cabins2 = new Cabins("", 3, 3, 3, 3, 2, "");
        cabins2.setCabinWithAstronauts();
        shipboard2.placePiece(3, 4, cabins2);

        shipFillingPhase.handleMessage(new ChooseCrewBasedOnOthersMessage(player1Name, true, ""));

        verify(virtualView1).showGenericMessage("");
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "It's your turn to fill the cabin!" + TUI.RESET);
        verify(virtualView1).indipendentCrewChoiceNotification();

        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "The ship filling phase will be done in order, now it's " + player1Name + "'s turn." + TUI.RESET);
        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "Your ship is already filled up!" + TUI.RESET);
        verify(virtualView2).waitOtherPlayersToFinish();


    }


    @Test
    void testCabinChosenMessage_afterChooseCrewBasedOnOthersMessage_playerEntersTrue() {
        Cabins cabins1 = new Cabins("", 3, 3, 3, 3, 2, "");
        //cabins1.setCabinWithAstronauts();
        shipboard1.placePiece(3, 4, cabins1);

        Cabins cabins2 = new Cabins("", 3, 3, 3, 3, 2, "");
        //cabins2.setCabinWithAstronauts();
        shipboard2.placePiece(3, 4, cabins2);

        shipFillingPhase.handleMessage(new ChooseCrewBasedOnOthersMessage(player1Name, true, ""));

        verify(virtualView1).showGenericMessage("");
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "It's your turn to fill the cabin!" + TUI.RESET);
        verify(virtualView1).indipendentCrewChoiceNotification();

        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "The ship filling phase will be done in order, now it's " + player1Name + "'s turn." + TUI.RESET);
        verify(virtualView2).waitOtherPlayersToFinish();

        shipFillingPhase.handleMessage(new CabinChosenMessage(player1Name, 7, 7, 0, ""));

        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Cabin filled." + TUI.RESET);
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Your ship has been filled." + TUI.RESET);

        verify(virtualView2).showGenericMessage("");
        verify(virtualView2).showGenericMessage(TUI.GREEN_BG + "It's your turn to fill the cabin!" + TUI.RESET);
        verify(virtualView2).indipendentCrewChoiceNotification();

        verify(virtualView1).waitOtherPlayersToFinish();
    }

}