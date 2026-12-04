package it.polimi.ingsw.galaxytrucker.controller.visitor;

import it.polimi.ingsw.galaxytrucker.controller.GameController;
import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.exceptions.InsufficientAstronautsException;
import it.polimi.ingsw.galaxytrucker.model.*;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.*;
import it.polimi.ingsw.galaxytrucker.model.pieces.*;
import it.polimi.ingsw.galaxytrucker.network.message.Message;
import it.polimi.ingsw.galaxytrucker.network.message.cards.*;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowAnotherShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowMyShipboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.drawingPhase.ShowPlayersShipboard;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.GiveUpRequest;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.ShowCurrentAdventureCardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.flightPhase.ShowFlightboardRequest;
import it.polimi.ingsw.galaxytrucker.network.message.startingPhase.LoginRequestMessage;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;
import it.polimi.ingsw.galaxytrucker.view.tui.TUI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ResolveVisitorTest {
    GameController controller;
    ResolveVisitor resolveVisitor;
    OpenSpace openSpace;
    Player player1;
    Player player2;
    String player1Name;
    String player2Name;
    Shipboard shipboard1;
    Shipboard shipboard2;
    Game game;
    VirtualView virtualView1;
    VirtualView virtualView2;
    AbandonedStation abandonedStation;
    GoodsBlock gb1_a;
    GoodsBlock gb1_b;
    PlanetCard planetCard;
    Pirates pirates;
    Slavers slavers;
    Smugglers smugglers;
    MeteorSwarm meteorSwarm;
    CombatZone1 combatZone1;
    CombatZone2 combatZone2;

    @BeforeEach
    void setUp() {
        List<CannonFire> cannonFireList1 = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.NORTH);
        cannonFireList1.add(cf1);
        CannonFire cf2 = new CannonFire(false, Coordinate.WEST);
        cannonFireList1.add(cf2);
        CannonFire cf3 = new CannonFire(false, Coordinate.EAST);
        cannonFireList1.add(cf3);
        CannonFire cf4 = new CannonFire(true, Coordinate.SOUTH);
        cannonFireList1.add(cf4);
        combatZone2 = new CombatZone2("Combat Zone 2", 4, 3, cannonFireList1, "");

        List<CannonFire> combatZoneCannonFireList = new ArrayList<>();
        CannonFire czcf1 = new CannonFire(false, Coordinate.SOUTH);
        combatZoneCannonFireList.add(czcf1);
        CannonFire czcf2 = new CannonFire(true, Coordinate.SOUTH);
        combatZoneCannonFireList.add(czcf2);
        combatZone1 = new CombatZone1("Combat Zone 1", 3, 2, combatZoneCannonFireList, "");

        List<Meteor> meteorList1 = new ArrayList<>();
        Meteor m1_1 = new Meteor(true, Coordinate.NORTH);
        meteorList1.add(m1_1);
        Meteor m2_1 = new Meteor(false, Coordinate.NORTH);
        meteorList1.add(m2_1);
        Meteor m3_1 = new Meteor(true, Coordinate.WEST);
        meteorList1.add(m3_1);
        Meteor m4_1 = new Meteor(false, Coordinate.WEST);
        meteorList1.add(m4_1);
        Meteor m5_1 = new Meteor(false, Coordinate.WEST);
        meteorList1.add(m5_1);
        meteorSwarm = new MeteorSwarm("Meteor Swarm 1", meteorList1, "");

        List<GoodsBlock> goodsBlocksList = new ArrayList<>();
        GoodsBlock gb1 = new GoodsBlock(4);
        goodsBlocksList.add(gb1);
        GoodsBlock gb2 = new GoodsBlock(3);
        goodsBlocksList.add(gb2);
        GoodsBlock gb3 = new GoodsBlock(4);
        goodsBlocksList.add(gb3);
        smugglers = new Smugglers("Smugglers", 1, 2, 1, goodsBlocksList, "");

        slavers = new Slavers("Slavers", 1, 4, 8, 2, "");

        List<GoodsBlock> gbList1 = new ArrayList<>();
        gb1_a = new GoodsBlock(4);
        gbList1.add(gb1_a);
        gb1_b = new GoodsBlock(3);
        gbList1.add(gb1_b);
        abandonedStation = new AbandonedStation("Abandoned Station 1", 2, 2, gbList1, "");

        openSpace = new OpenSpace("Open Space 1", "");

        List<GoodsBlock> goodsBlockList1_1 = new ArrayList<>();
        GoodsBlock gb111 = new GoodsBlock(4);
        goodsBlockList1_1.add(gb111);
        GoodsBlock gb211 = new GoodsBlock(4);
        goodsBlockList1_1.add(gb211);
        GoodsBlock gb311 = new GoodsBlock(4);
        goodsBlockList1_1.add(gb311);
        GoodsBlock gb411 = new GoodsBlock(3);
        goodsBlockList1_1.add(gb411);
        Planet planet1_1 = new Planet(true, goodsBlockList1_1);

        List<GoodsBlock> goodsBlockList2_1 = new ArrayList<>();
        GoodsBlock gb121 = new GoodsBlock(4);
        goodsBlockList2_1.add(gb121);
        GoodsBlock gb221 = new GoodsBlock(4);
        goodsBlockList2_1.add(gb221);
        GoodsBlock gb321 = new GoodsBlock(2);
        goodsBlockList2_1.add(gb321);
        GoodsBlock gb421 = new GoodsBlock(2);
        goodsBlockList2_1.add(gb421);
        Planet planet2_1 = new Planet(true, goodsBlockList2_1);

        List<GoodsBlock> goodsBlockList3_1 = new ArrayList<>();
        GoodsBlock gb131 = new GoodsBlock(4);
        goodsBlockList3_1.add(gb131);
        GoodsBlock gb231 = new GoodsBlock(1);
        goodsBlockList3_1.add(gb231);
        GoodsBlock gb331 = new GoodsBlock(1);
        goodsBlockList3_1.add(gb331);
        GoodsBlock gb431 = new GoodsBlock(1);
        goodsBlockList3_1.add(gb431);
        GoodsBlock gb531 = new GoodsBlock(1);
        goodsBlockList3_1.add(gb531);
        Planet planet3_1 = new Planet(true, goodsBlockList3_1);
        List<Planet> planetList1= new ArrayList<>();
        planetList1.add(planet1_1);
        planetList1.add(planet2_1);
        planetList1.add(planet3_1);

        planetCard = new PlanetCard("Planet Card 1", 4, planetList1, "");

        List<CannonFire> cannonFireList = new ArrayList<>();
        CannonFire c1 = new CannonFire(true, Coordinate.NORTH);
        cannonFireList.add(c1);
        CannonFire c2 = new CannonFire(false, Coordinate.NORTH);
        cannonFireList.add(c2);
        CannonFire c3 = new CannonFire(true, Coordinate.NORTH);
        cannonFireList.add(c3);
        pirates = new Pirates("Pirates", 1, 7, 2, cannonFireList, "");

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
        shipboard1.getRocket().setTotFlightDays(5);
        shipboard2.getRocket().setTotFlightDays(4);
        controller.setVirtualViews(game.getVirtualViews());
        resolveVisitor = new ResolveVisitor(game, game.getFlightBoard().getStandingsPlayerList().getFirst(), controller);
    }

    @Test
    void visit_abandonedShip_playCardResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 2, 2, "");
        PlayCardResponse message = new PlayCardResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(abandonedShip, message);
    }

    @Test
    void visit_abandonedShip_playCardResponseNo_nextPlayerNull() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 2, 2, "");
        PlayCardResponse message = new PlayCardResponse(player2Name, false, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(abandonedShip, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_abandonedShip_playCardResponseNo_nextPlayerIsNotNull() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 2, 2, "");
        PlayCardResponse message = new PlayCardResponse(player1Name, false, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedShip, message);
        verify(virtualView1).resolvingCardPhaseNotification(player2Name, abandonedShip);
        verify(virtualView2).askToPlayCard();
    }

    @Test
    void visit_abandonedShip_playCardResponseYes_barelyEnoughCrew() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 2, 2, "");
        PlayCardResponse message = new PlayCardResponse(player2Name, true, "");
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        shipboard2.placePiece(3, 4, c1);
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(abandonedShip, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_abandonedShip_playCardResponseYes_enoughCrew() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 2, 2, "");
        PlayCardResponse message = new PlayCardResponse(player2Name, true, "");
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins c2 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        c2.setCabinWithAstronauts();
        shipboard2.placePiece(3, 4, c1);
        shipboard2.placePiece(3, 5, c2);
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(abandonedShip, message);
        verify(virtualView2).askCoordinatesCrewRemoval(shipboard2);
    }

    @Test
    void visit_abandonedShip_playCardResponseYes_notEnoughCrew_nextPlayerNull() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 2, 2, "");
        PlayCardResponse message = new PlayCardResponse(player2Name, true, "");
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        c1.removeAstronauts(1);
        shipboard2.placePiece(3, 4, c1);
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(abandonedShip, message);
        verify(virtualView2).showGenericMessage("\n\n\n" + TUI.RED_BG + "ERROR! You don't have enough crew members!" + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_abandonedShip_playCardResponseYes_notEnoughCrew_nextPlayerIsNotNull() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 2, 2, "");
        PlayCardResponse message = new PlayCardResponse(player1Name, true, "");
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        c1.removeAstronauts(1);
        shipboard1.placePiece(3, 4, c1);
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedShip, message);
        verify(virtualView1).showGenericMessage("\n\n\n" + TUI.RED_BG + "ERROR! You don't have enough crew members!" + TUI.RESET);
        verify(virtualView1).resolvingCardPhaseNotification(player2Name, abandonedShip);
        verify(virtualView2).askToPlayCard();
    }

    @Test
    void visit_abandonedShip_coordinatesCrewRemovalResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 2, 2, "");
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(abandonedShip, message);
    }

    @Test
    void visit_abandonedShip_coordinatesCrewRemovalResponse_whenCannotRemoveCrew() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 2, 2, "");
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 7, 7, "");
        shipboard1.placePiece(3, 4, new Piece("", 3, 3, 3, 3, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedShip, message);
        verify(virtualView1).showGenericMessage("\n\n\n" + TUI.RED_BG + "ERROR! Cannot remove crew members! You must remove other " + abandonedShip.getCrewStillToLose() + " crew members." + TUI.RESET);
        verify(virtualView1).askCoordinatesCrewRemoval(player1.getShipboard());
    }

    @Test
    void visit_abandonedShip_coordinatesCrewRemovalResponse_CrewStillToLoseIsMoreThan0() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 2, 2, "");
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 7, 7, "");
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedShip, message);
        verify(virtualView1).showGenericMessage("\n\n\n" + TUI.GREEN_BG + "Crew removed, you must remove other " + abandonedShip.getCrewStillToLose() + " crew members." + TUI.RESET);
        verify(virtualView1).askCoordinatesCrewRemoval(player1.getShipboard());
    }

    @Test
    void visit_abandonedShip_coordinatesCrewRemovalResponse_CrewStillToLoseIs0() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 1, 2, "");
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 7, 7, "");
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedShip, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_abandonedShip_coordinatesCrewRemovalResponse_whenCoordinatesOutOfBonds() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 2, 2, "");
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 2, 2, "");
        shipboard1.placePiece(3, 4, new Piece("", 3, 3, 3, 3, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedShip, message);
        verify(virtualView1).showGenericMessage("\n\n\n" + TUI.RED_BG + "ERROR! Invalid coordinates!" + TUI.RESET);
        verify(virtualView1).askCoordinatesCrewRemoval(player1.getShipboard());
    }

    @Test
    void testShowMyShipboardRequest() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 1, 2, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedShip, new ShowMyShipboardRequest(player1Name, ""));
        verify(virtualView1).showGenericMessage("This is your ship:");
        verify(virtualView1).showShipboardResponse(shipboard1, player1.getTotCredits(), null);
    }

    @Test
    void testDefaultCase() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 1, 2, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedShip, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void testShowPlayersShipboard() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 1, 2, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedShip, new ShowPlayersShipboard(player1Name, player2Name, ""));
        verify(virtualView1).showGenericMessage("This is the ship of " + player2Name);
        verify(virtualView1).showShipboardResponse(shipboard2, null, player2.getLastCredits());
    }

    @Test
    void testShowAnotherShipboardRequest() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 1, 2, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedShip, new ShowAnotherShipboardRequest(player1Name, ""));
        List<String> players = new LinkedList<>();
        players.add(player2Name);
        verify(virtualView1).chooseShipboardToShowNotification(players);
    }

    @Test
    void testShowCurrentAdventureCardRequest_whenVirtualViewIsNotNull() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 1, 2, "");
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(abandonedShip);
        resolveVisitor.visit(abandonedShip, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(abandonedShip);
    }

    @Test
    void testShowCurrentAdventureCardRequest_whenVirtualViewIsNull() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 1, 2, "");
        game.getFlightBoard().getPlayersWhoGaveUpList().add(player1);
        game.getFlightBoard().removePlayer(player1Name);
        controller.setCurrentAdventureCard(abandonedShip);
        resolveVisitor.visit(abandonedShip, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(abandonedShip);
    }

    @Test
    void testShowFlightboardRequest() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 1, 2, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedShip, new ShowFlightboardRequest(player1Name, ""));
        verify(virtualView1).showFlightboard(game.getFlightBoard());
    }

    @Test
    void testGiveUpRequest() throws InsufficientAstronautsException {
        AbandonedShip abandonedShip = new AbandonedShip("", 2, 1, 2, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedShip, new GiveUpRequest(player1Name, true, ""));
        verify(virtualView1).showGenericMessage("\n\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");
        verify(virtualView2).showGenericMessage("\n\n\n" + TUI.YELLOW_BG + player1Name + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
        resolveVisitor.visit(abandonedShip, new GiveUpRequest(player2Name, false, ""));
    }


    @Test
    void visit_abandonedStation_playCardResponse_whenSenderIsNotTheActivePlayer(){
        PlayCardResponse message = new PlayCardResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(abandonedStation, message);
    }

    @Test
    void visit_abandonedStation_playCardResponseNo_nextPlayerNull(){
        PlayCardResponse message = new PlayCardResponse(player2Name, false, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(abandonedStation, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_abandonedStation_playCardResponseNo_nextPlayerIsNotNull(){
        PlayCardResponse message = new PlayCardResponse(player1Name, false, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedStation, message);
        verify(virtualView1).resolvingCardPhaseNotification(player2Name, abandonedStation);
        verify(virtualView2).askToPlayCard();
    }

    @Test
    void visit_abandonedStation_playCardResponseYes_barelyEnoughCrew(){
        PlayCardResponse message = new PlayCardResponse(player2Name, true, "");
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        shipboard2.placePiece(3, 4, c1);
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(abandonedStation, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_abandonedStation_playCardResponseYes_enoughCrew(){
        PlayCardResponse message = new PlayCardResponse(player2Name, true, "");
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins c2 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        c2.setCabinWithAstronauts();
        CargoHolds cargoHolds = new CargoHolds("", 3, 3, 3, 3, 3, false, "");
        shipboard2.placePiece(3, 4, c1);
        shipboard2.placePiece(3, 5, c2);
        shipboard2.placePiece(3, 6, cargoHolds);
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(abandonedStation, message);
        verify(virtualView2).askToLoadGoodBlock(gb1_a, shipboard2);
    }

    @Test
    void visit_abandonedStation_playCardResponseYes_notEnoughCrew_nextPlayerNull(){
        PlayCardResponse message = new PlayCardResponse(player2Name, true, "");
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        c1.removeAstronauts(1);
        shipboard2.placePiece(3, 4, c1);
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(abandonedStation, message);
        verify(virtualView2).showGenericMessage("\n\n\n" + TUI.RED_BG + "ERROR! You don't have enough crew members!" + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_abandonedStation_playCardResponseYes_notEnoughCrew_nextPlayerIsNotNull(){
        PlayCardResponse message = new PlayCardResponse(player1Name, true, "");
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        c1.removeAstronauts(1);
        shipboard1.placePiece(3, 4, c1);
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedStation, message);
        verify(virtualView1).showGenericMessage("\n\n\n" + TUI.RED_BG + "ERROR! You don't have enough crew members!" + TUI.RESET);
        verify(virtualView1).resolvingCardPhaseNotification(player2Name, abandonedStation);
        verify(virtualView2).askToPlayCard();
    }

    @Test
    void test_abandonedStation_ShowMyShipboardRequest() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedStation, new ShowMyShipboardRequest(player1Name, ""));
        verify(virtualView1).showGenericMessage("This is your ship:");
        verify(virtualView1).showShipboardResponse(shipboard1, player1.getTotCredits(), null);
    }

    @Test
    void test_abandonedStation_DefaultCase() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedStation, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void test_abandonedStation_ShowPlayersShipboard() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedStation, new ShowPlayersShipboard(player1Name, player2Name, ""));
        verify(virtualView1).showGenericMessage("This is the ship of " + player2Name);
        verify(virtualView1).showShipboardResponse(shipboard2, null, player2.getLastCredits());
    }

    @Test
    void test_abandonedStation_ShowAnotherShipboardRequest() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedStation, new ShowAnotherShipboardRequest(player1Name, ""));
        List<String> players = new LinkedList<>();
        players.add(player2Name);
        verify(virtualView1).chooseShipboardToShowNotification(players);
    }

    @Test
    void test_abandonedStation_ShowCurrentAdventureCardRequest_whenVirtualViewIsNotNull() {
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(abandonedStation);
        resolveVisitor.visit(abandonedStation, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(abandonedStation);
    }

    @Test
    void test_abandonedStation_ShowCurrentAdventureCardRequest_whenVirtualViewIsNull() {
        game.getFlightBoard().getPlayersWhoGaveUpList().add(player1);
        game.getFlightBoard().removePlayer(player1Name);
        controller.setCurrentAdventureCard(abandonedStation);
        resolveVisitor.visit(abandonedStation, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(abandonedStation);
    }

    @Test
    void test_abandonedStation_ShowFlightboardRequest() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedStation, new ShowFlightboardRequest(player1Name, ""));
        verify(virtualView1).showFlightboard(game.getFlightBoard());
    }

    @Test
    void test_abandonedStation_GiveUpRequest() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedStation, new GiveUpRequest(player1Name, true, ""));
        verify(virtualView1).showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");
        verify(virtualView2).showGenericMessage("\n\n" + TUI.YELLOW_BG + player1Name + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
        resolveVisitor.visit(abandonedStation, new GiveUpRequest(player2Name, false, ""));
    }

    @Test
    void test_abandonedStation_loadGoodsBlockResponse_falseResponse() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedStation, new LoadGoodsBlockResponse(player1Name, 3, 3, 1, false, ""));
        verify(virtualView1).askToLoadGoodBlock(abandonedStation.getCurrentGoodsBlock(), shipboard1);
        resolveVisitor.visit(abandonedStation, new LoadGoodsBlockResponse(player1Name, 3, 3, 1, false, ""));
        resolveVisitor.visit(abandonedStation, new LoadGoodsBlockResponse(player1Name, 3, 3, 1, false, ""));
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void test_abandonedStation_loadGoodsBlockResponse_trueResponse_invalidIndex() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(abandonedStation, new LoadGoodsBlockResponse(player1Name, -1, 3, 1, true, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askToLoadGoodBlock(abandonedStation.getCurrentGoodsBlock(), shipboard1);
    }

    @Test
    void test_abandonedStation_loadGoodsBlockResponse_trueResponse_fillCargoHolds() {
        resolveVisitor.setActivePlayer(player1);
        CargoHolds cargoHolds = new CargoHolds("", 3, 3, 3, 3, 2, true, "");
        shipboard1.placePiece(4, 4, cargoHolds);

        // Try to load a goods block in an empty slot
        abandonedStation.setCurrentGoodsBlock(abandonedStation.getFirstGoodsBlockInRemainingList());
        resolveVisitor.visit(abandonedStation, new LoadGoodsBlockResponse(player1Name, 9, 9, 1, true, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot load goods block!" + TUI.RESET);
        verify(virtualView1).askToLoadGoodBlock(gb1_a, shipboard1);

        // Load in an empty cargo holds
        resolveVisitor.visit(abandonedStation, new LoadGoodsBlockResponse(player1Name, 8, 7, 1, true, ""));
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Goods block loaded." + TUI.RESET);
        verify(virtualView1).askToLoadGoodBlock(gb1_b, shipboard1);

        // Now replace the goods block placed before
        resolveVisitor.visit(abandonedStation, new LoadGoodsBlockResponse(player1Name, 8, 7, 1, true, ""));
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Goods block loaded to replace another." + TUI.RESET);
        verify(virtualView1, times(2)).askToLoadGoodBlock(gb1_a, shipboard1);
    }


    @Test
    void test_openSpace_ShowMyShipboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(openSpace, new ShowMyShipboardRequest(player1Name, ""));
        verify(virtualView1).showGenericMessage("This is your ship:");
        verify(virtualView1).showShipboardResponse(shipboard1, player1.getTotCredits(), null);
    }

    @Test
    void test_openSpace_DefaultCase(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(openSpace, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void test_openSpace_ShowPlayersShipboard(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(openSpace, new ShowPlayersShipboard(player1Name, player2Name, ""));
        verify(virtualView1).showGenericMessage("This is the ship of " + player2Name);
        verify(virtualView1).showShipboardResponse(shipboard2, null, player2.getLastCredits());
    }

    @Test
    void test_openSpace_ShowAnotherShipboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(openSpace, new ShowAnotherShipboardRequest(player1Name, ""));
        List<String> players = new LinkedList<>();
        players.add(player2Name);
        verify(virtualView1).chooseShipboardToShowNotification(players);
    }

    @Test
    void test_openSpace_ShowCurrentAdventureCardRequest_whenVirtualViewIsNotNull(){
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(openSpace);
        resolveVisitor.visit(openSpace, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(openSpace);
    }

    @Test
    void test_openSpace_ShowCurrentAdventureCardRequest_whenVirtualViewIsNull(){
        game.getFlightBoard().getPlayersWhoGaveUpList().add(player1);
        game.getFlightBoard().removePlayer(player1Name);
        controller.setCurrentAdventureCard(openSpace);
        resolveVisitor.visit(openSpace, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(openSpace);
    }

    @Test
    void test_openSpace_ShowFlightboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(openSpace, new ShowFlightboardRequest(player1Name, ""));
        verify(virtualView1).showFlightboard(game.getFlightBoard());
    }

    @Test
    void test_openSpace_GiveUpRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(openSpace, new GiveUpRequest(player1Name, true, ""));
        verify(virtualView1).showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");
        verify(virtualView2).showGenericMessage("\n\n" + TUI.YELLOW_BG + player1Name + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
        resolveVisitor.visit(openSpace, new GiveUpRequest(player2Name, false, ""));
    }


    @Test
    void visit_openSpace_numDoubleEnginesActivationResponse_whenSenderIsNotTheActivePlayer() {
        NumDoubleEnginesActivationResponse message = new NumDoubleEnginesActivationResponse(player1Name, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(openSpace, message);
    }

    @Test
    void visit_openSpace_numDoubleEnginesActivationResponse_whenCannotActivateSuchNumOfDoubleEngines() {
        shipboard1.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(openSpace, new NumDoubleEnginesActivationResponse(player1Name, 1, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double engines!" + TUI.RESET);
        verify(virtualView1).askNumDoubleEnginesActivation(player1.getShipboard());
    }

    @Test
    void visit_openSpace_numDoubleEnginesActivationResponse_whenIsPossibleToActivateSuchNumOfDoubleEngines() {
        shipboard1.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(openSpace, new NumDoubleEnginesActivationResponse(player1Name, 1, ""));
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void visit_openSpace_numDoubleEnginesActivationResponse_whenNumOfDoubleEnginesIs0_and_thereAreNoSingleEngines() {
        shipboard1.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(openSpace, new NumDoubleEnginesActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage("\n\n" + TUI.YELLOW_BG + "You must leave the game after this. You attempted to resolve OpenSpace without any engine power." + TUI.RESET + "\n\n");
        verify(virtualView2).showGenericMessage("\n\n" + TUI.YELLOW_BG + player1.getName() + " must leave the game after. He attempt to resolve OpenSpace without any engine power." + TUI.RESET + "\n\n");
    }

    @Test
    void visit_openSpace_numDoubleEnginesActivationResponse_whenNumOfDoubleEnginesIs0_and_thereAreSingleEngines_and_nextPlayerIsNull() {
        shipboard2.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 5, new Engine("", 3, 3, 3, 3, 1, ""));
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(openSpace, new NumDoubleEnginesActivationResponse(player2Name, 0, ""));
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_openSpace_numDoubleEnginesActivationResponse_whenNumOfDoubleEnginesIs0_and_thereAreSingleEngines_and_nextPlayerIsNotNull() {
        game.initializeGame();
        shipboard1.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 5, new Engine("", 3, 3, 3, 3, 1, ""));
        shipboard1.placePiece(3, 6, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 6, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        openSpace.setInitialStandings(game.getFlightBoard());
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(openSpace, new NumDoubleEnginesActivationResponse(player1Name, 0, ""));
        verify(virtualView2).askNumDoubleEnginesActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), openSpace);
    }


    @Test
    void visit_openSpace_coordinatesBatteryComponentRemovalResponse_whenSenderIsNotTheActivePlayer() {
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 1, 2, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(openSpace, message);
    }

    @Test
    void visit_openSpace_coordinatesBatteryComponentRemovalResponse_whenCannotRemoveBattery_but_CoordinatesInBonds() {
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        openSpace.saveNumDoubleEnginesActivation(player1, 2);
        resolveVisitor.visit(openSpace, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries in this space!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void visit_openSpace_coordinatesBatteryComponentRemovalResponse_whenThereAreNoRemainingBatteryToRemove_and_nextPlayerIsNull() {
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player2Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player2);
        openSpace.saveNumDoubleEnginesActivation(player2, 1);
        openSpace.setInitialStandings(game.getFlightBoard());
        resolveVisitor.visit(openSpace, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_openSpace_coordinatesBatteryComponentRemovalResponse_whenThereAreNoRemainingBatteryToRemove_and_nextPlayerIsNotNull() {
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        openSpace.saveNumDoubleEnginesActivation(player1, 1);
        openSpace.setInitialStandings(game.getFlightBoard());
        resolveVisitor.visit(openSpace, message);
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), openSpace);
        verify(virtualView2).askNumDoubleEnginesActivation(player2.getShipboard());
    }

    @Test
    void visit_openSpace_coordinatesBatteryComponentRemovalResponse_whenCoordinatesAreOutOfBonds() {
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player1);
        openSpace.saveNumDoubleEnginesActivation(player1, 2);
        resolveVisitor.visit(openSpace, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void test_planetCard_ShowMyShipboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(planetCard, new ShowMyShipboardRequest(player1Name, ""));
        verify(virtualView1).showGenericMessage("This is your ship:");
        verify(virtualView1).showShipboardResponse(shipboard1, player1.getTotCredits(), null);
    }

    @Test
    void test_planetCard_DefaultCase(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(planetCard, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void test_planetCard_ShowPlayersShipboard(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(planetCard, new ShowPlayersShipboard(player1Name, player2Name, ""));
        verify(virtualView1).showGenericMessage("This is the ship of " + player2Name);
        verify(virtualView1).showShipboardResponse(shipboard2, null, player2.getLastCredits());
    }

    @Test
    void test_planetCard_ShowAnotherShipboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(planetCard, new ShowAnotherShipboardRequest(player1Name, ""));
        List<String> players = new LinkedList<>();
        players.add(player2Name);
        verify(virtualView1).chooseShipboardToShowNotification(players);
    }

    @Test
    void test_planetCard_ShowCurrentAdventureCardRequest_whenVirtualViewIsNotNull(){
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(planetCard);
        resolveVisitor.visit(planetCard, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(planetCard);
    }

    @Test
    void test_planetCard_ShowCurrentAdventureCardRequest_whenVirtualViewIsNull(){
        game.getFlightBoard().getPlayersWhoGaveUpList().add(player1);
        game.getFlightBoard().removePlayer(player1Name);
        controller.setCurrentAdventureCard(planetCard);
        resolveVisitor.visit(planetCard, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(planetCard);
    }

    @Test
    void test_planetCard_ShowFlightboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(planetCard, new ShowFlightboardRequest(player1Name, ""));
        verify(virtualView1).showFlightboard(game.getFlightBoard());
    }

    @Test
    void test_planetCard_GiveUpRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(planetCard, new GiveUpRequest(player1Name, true, ""));
        verify(virtualView1).showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");
        verify(virtualView2).showGenericMessage("\n\n" + TUI.YELLOW_BG + player1Name + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
        resolveVisitor.visit(planetCard, new GiveUpRequest(player2Name, false, ""));
    }


    @Test
    void visit_planetCard_playCardResponse_whenSenderIsNotTheActivePlayer() {
        PlayCardResponse message = new PlayCardResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(planetCard, message);
    }

    @Test
    void visit_planetCard_playCardResponse_trueCase() {
        controller.setCurrentAdventureCard(planetCard);
        resolveVisitor.setActivePlayer(player1);
        PlayCardResponse message = new PlayCardResponse(player1Name, true, "");
        resolveVisitor.visit(planetCard, message);
        verify(virtualView1).askLandingPlanet(planetCard.getPlanetList().size(), shipboard1, planetCard);
    }

    @Test
    void visit_planetCard_playCardResponse_falseCase() {
        resolveVisitor.setActivePlayer(player1);
        PlayCardResponse message = new PlayCardResponse(player1Name, false, "");
        resolveVisitor.visit(planetCard, message);
        verify(virtualView2).askToPlayCard();
        verify(virtualView1).resolvingCardPhaseNotification(player2Name, planetCard);

        PlayCardResponse message2 = new PlayCardResponse(player2Name, false, "");
        resolveVisitor.visit(planetCard, message2);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();

    }

    @Test
    void visit_planetCard_chooseLandingPlanetResponse_whenSenderIsNotTheActivePlayer() {
        ChooseLandingPlanetResponse message = new ChooseLandingPlanetResponse(player1Name, 2, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(planetCard, message);
    }

    @Test
    void visit_planetCard_chooseLandingPlanetResponse_wrongIndex() {
        resolveVisitor.setActivePlayer(player1);
        ChooseLandingPlanetResponse message = new ChooseLandingPlanetResponse(player1Name, 0, "");
        resolveVisitor.visit(planetCard, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "Wrong number, retry!" + TUI.RESET);
        verify(virtualView1).askToPlayCard();
    }

    @Test
    void visit_planetCard_chooseLandingPlanetResponse_twoPlayersWantTheSamePlanet() {
        resolveVisitor.setActivePlayer(player1);
        ChooseLandingPlanetResponse message = new ChooseLandingPlanetResponse(player1Name, 1, "");
        resolveVisitor.visit(planetCard, message);
        verify(virtualView1).showShipboard(shipboard1, player1.getTotCredits(), player1.getLastCredits());
        verify(virtualView1).askToLoadGoodBlock(planetCard.getPlanetList().getFirst().getCurrentGoodsBlock(), shipboard1);

        resolveVisitor.setActivePlayer(player2);
        ChooseLandingPlanetResponse message2 = new ChooseLandingPlanetResponse(player2Name, 1, "");
        resolveVisitor.visit(planetCard, message2);
        verify(virtualView2).showGenericMessage(TUI.RED_BG + "ERROR! The planet is already occupied!" + TUI.RESET);
        verify(virtualView2).askToPlayCard();
    }

    @Test
    void test_planetCard_loadGoodsBlockResponse_whenSenderIsNotTheActivePlayer() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(planetCard, new LoadGoodsBlockResponse(player2Name, 3, 3, 1, false, ""));
    }

    @Test
    void test_planetCard_loadGoodsBlockResponse_falseResponse() {
        planetCard.getPlanetList().getFirst().setPlanetOccupied();
        planetCard.getPlanetList().getFirst().setPlanetOccupiedBy(player1Name);
        planetCard.addPlayersThatPlayedCard(player1);

        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(planetCard, new LoadGoodsBlockResponse(player1Name, 3, 3, 1, false, ""));
        verify(virtualView1).askToLoadGoodBlock(planetCard.getPlanetList().getFirst().getCurrentGoodsBlock(), shipboard1);
        resolveVisitor.visit(planetCard, new LoadGoodsBlockResponse(player1Name, 3, 3, 1, false, ""));
        verify(virtualView1).askToLoadGoodBlock(planetCard.getPlanetList().getFirst().getCurrentGoodsBlock(), shipboard1);
        resolveVisitor.visit(planetCard, new LoadGoodsBlockResponse(player1Name, 3, 3, 1, false, ""));
        verify(virtualView1).askToLoadGoodBlock(planetCard.getPlanetList().getFirst().getCurrentGoodsBlock(), shipboard1);
        resolveVisitor.visit(planetCard, new LoadGoodsBlockResponse(player1Name, 3, 3, 1, false, ""));
        verify(virtualView1).askToLoadGoodBlock(planetCard.getPlanetList().getFirst().getCurrentGoodsBlock(), shipboard1);
        resolveVisitor.visit(planetCard, new LoadGoodsBlockResponse(player1Name, 3, 3, 1, false, ""));
        verify(virtualView2).askToPlayCard();
        verify(virtualView1).resolvingCardPhaseNotification(player2Name, planetCard);
    }

    @Test
    void test_planetCard_loadGoodsBlockResponse_falseResponse_and_nextPlayerIsNull() {
        List<Planet> list = new ArrayList<>();
        List<GoodsBlock> gbList = new ArrayList<>();
        Planet p = new Planet(true, gbList);
        list.add(p);
        PlanetCard planetCard = new PlanetCard("", 1, list, "");
        planetCard.getPlanetList().getFirst().setPlanetOccupied();
        planetCard.getPlanetList().getFirst().setPlanetOccupiedBy(player2Name);
        planetCard.addPlayersThatPlayedCard(player2);
        resolveVisitor.setActivePlayer(player2);
        LoadGoodsBlockResponse message = new LoadGoodsBlockResponse(player2Name, 3, 3, 1, false, "");
        resolveVisitor.visit(planetCard, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void test_planetCard_loadGoodsBlockResponse_trueResponse_but_coordinatesAreOutOfBounds() {
        List<Planet> list = new ArrayList<>();
        List<GoodsBlock> gbList = new ArrayList<>();
        Planet p = new Planet(true, gbList);
        list.add(p);
        PlanetCard planetCard = new PlanetCard("", 1, list, "");
        planetCard.getPlanetList().getFirst().setPlanetOccupied();
        planetCard.getPlanetList().getFirst().setPlanetOccupiedBy(player1Name);
        planetCard.addPlayersThatPlayedCard(player1);
        resolveVisitor.setActivePlayer(player1);
        LoadGoodsBlockResponse message = new LoadGoodsBlockResponse(player1Name, 3, 3, 1, true, "");
        resolveVisitor.visit(planetCard, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
    }

    @Test
    void test_planetCard_loadGoodsBlockResponse_trueResponse_but_resultGoodsBlockIsGoodsBlock() {
        List<Planet> list = new ArrayList<>();
        List<GoodsBlock> gbList = new ArrayList<>();
        gbList.add(new GoodsBlock(2));
        Planet p = new Planet(true, gbList);
        p.setCurrentGoodsBlock(gbList.getFirst());
        list.add(p);
        PlanetCard planetCard = new PlanetCard("", 1, list, "");
        planetCard.getPlanetList().getFirst().setPlanetOccupied();
        planetCard.getPlanetList().getFirst().setPlanetOccupiedBy(player1Name);
        planetCard.addPlayersThatPlayedCard(player1);
        resolveVisitor.setActivePlayer(player1);
        LoadGoodsBlockResponse message = new LoadGoodsBlockResponse(player1Name, 7, 7, 1, true, "");
        resolveVisitor.visit(planetCard, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot load goods block!" + TUI.RESET);
    }

    @Test
    void test_planetCard_loadGoodsBlockResponse_trueResponse_but_resultGoodsBlockIsNull_and_isNotLastGB() {
        List<Planet> list = new ArrayList<>();
        List<GoodsBlock> gbList = new ArrayList<>();
        gbList.add(new GoodsBlock(2));
        Planet p = new Planet(true, gbList);
        list.add(p);
        PlanetCard planetCard = new PlanetCard("", 1, list, "");
        planetCard.getPlanetList().getFirst().setPlanetOccupied();
        planetCard.getPlanetList().getFirst().setPlanetOccupiedBy(player1Name);
        planetCard.addPlayersThatPlayedCard(player1);
        resolveVisitor.setActivePlayer(player1);
        LoadGoodsBlockResponse message = new LoadGoodsBlockResponse(player1Name, 7, 7, 1, true, "");
        resolveVisitor.visit(planetCard, message);
        verify(virtualView1).askToLoadGoodBlock(gbList.getFirst(), player1.getShipboard());
    }

    @Test
    void test_planetCard_loadGoodsBlockResponse_trueResponse_but_resultGoodsBlockIsNull_and_isLastGB_and_nextPlayerNotNull() {
        List<Planet> list = new ArrayList<>();
        List<GoodsBlock> gbList = new ArrayList<>();
        Planet p = new Planet(true, gbList);
        list.add(p);
        PlanetCard planetCard = new PlanetCard("", 1, list, "");
        planetCard.getPlanetList().getFirst().setPlanetOccupied();
        planetCard.getPlanetList().getFirst().setPlanetOccupiedBy(player1Name);
        planetCard.addPlayersThatPlayedCard(player1);
        resolveVisitor.setActivePlayer(player1);
        LoadGoodsBlockResponse message = new LoadGoodsBlockResponse(player1Name, 7, 7, 1, true, "");
        resolveVisitor.visit(planetCard, message);
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), planetCard);
        verify(virtualView2).askToPlayCard();
    }

    @Test
    void test_planetCard_loadGoodsBlockResponse_trueResponse_but_resultGoodsBlockIsNull_and_isLastGB_and_nextPlayerNull() {
        List<Planet> list = new ArrayList<>();
        List<GoodsBlock> gbList = new ArrayList<>();
        Planet p = new Planet(true, gbList);
        list.add(p);
        PlanetCard planetCard = new PlanetCard("", 1, list, "");
        planetCard.getPlanetList().getFirst().setPlanetOccupied();
        planetCard.getPlanetList().getFirst().setPlanetOccupiedBy(player2Name);
        planetCard.addPlayersThatPlayedCard(player2);
        resolveVisitor.setActivePlayer(player2);
        LoadGoodsBlockResponse message = new LoadGoodsBlockResponse(player2Name, 7, 7, 1, true, "");
        resolveVisitor.visit(planetCard, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void test_pirates_ShowMyShipboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, new ShowMyShipboardRequest(player1Name, ""));
        verify(virtualView1).showGenericMessage("This is your ship:");
        verify(virtualView1).showShipboardResponse(shipboard1, player1.getTotCredits(), null);
    }

    @Test
    void test_pirates_DefaultCase(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, new LoginRequestMessage(player1Name, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void test_pirates_ShowPlayersShipboard(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, new ShowPlayersShipboard(player1Name, player2Name, ""));
        verify(virtualView1).showGenericMessage("This is the ship of " + player2Name);
        verify(virtualView1).showShipboardResponse(shipboard2, null, player2.getLastCredits());
    }

    @Test
    void test_pirates_ShowAnotherShipboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, new ShowAnotherShipboardRequest(player1Name, ""));
        List<String> players = new LinkedList<>();
        players.add(player2Name);
        verify(virtualView1).chooseShipboardToShowNotification(players);
    }

    @Test
    void test_pirates_ShowCurrentAdventureCardRequest_whenVirtualViewIsNotNull(){
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(pirates);
        resolveVisitor.visit(pirates, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(pirates);
    }

    @Test
    void test_pirates_ShowCurrentAdventureCardRequest_whenVirtualViewIsNull(){
        game.getFlightBoard().getPlayersWhoGaveUpList().add(player1);
        game.getFlightBoard().removePlayer(player1Name);
        controller.setCurrentAdventureCard(pirates);
        resolveVisitor.visit(pirates, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(pirates);
    }

    @Test
    void test_pirates_ShowFlightboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, new ShowFlightboardRequest(player1Name, ""));
        verify(virtualView1).showFlightboard(game.getFlightBoard());
    }

    @Test
    void test_pirates_GiveUpRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, new GiveUpRequest(player1Name, true, ""));
        verify(virtualView1).showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");
        verify(virtualView2).showGenericMessage("\n\n" + TUI.YELLOW_BG + player1Name + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
        resolveVisitor.visit(pirates, new GiveUpRequest(player2Name, false, ""));
    }

    @Test
    void visit_pirates_numDoubleCannonsActivationResponse_whenSenderIsNotTheActivePlayer() {
        NumDoubleCannonsActivationResponse message = new NumDoubleCannonsActivationResponse(player1Name, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(pirates, message);
    }

    @Test
    void visit_pirates_numDoubleCannonsActivationResponse_whenCannotActivateSuchNumOfDoubleEngines() {
        shipboard1.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, new NumDoubleCannonsActivationResponse(player1Name, 1, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double cannons!" + TUI.RESET);
        verify(virtualView1).askNumDoubleCannonsActivation(player1.getShipboard());
    }

    @Test
    void visit_pirates_numDoubleCannonActivationResponse_whenIsPossibleToActivateSuchNumOfDoubleEngines() {
        shipboard1.placePiece(3, 3, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, new NumDoubleCannonsActivationResponse(player1Name, 1, ""));
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_pirates_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerWins() {
        Cannon c1 = new Cannon("", 3, 3, 3, 3, 1, "");
        Cannon c2 = new Cannon("", 3, 3, 3, 3, 1, "");
        shipboard1.placePiece(3, 3, c1);
        shipboard1.placePiece(3, 4, c2);
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(pirates);
        resolveVisitor.visit(pirates, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the pirates!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + player1.getName() + " defeated the pirates!" + TUI.RESET);
        verify(virtualView1).askToClaimReward(controller.getCurrentAdventureCard());
    }

    @Test
    void visit_pirates_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerLoses_and_NextPlayerIsNotNull() {
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(pirates);
        resolveVisitor.visit(pirates, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates defeated you!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates defeated " + player1.getName() + "!" + TUI.RESET);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), pirates);
    }

    @Test
    void visit_pirates_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerLoses_and_NextPlayerIsNull_and_defeatedListIsNotEmpty() {
        pirates.addDefeatedPlayer(player1);
        resolveVisitor.setActivePlayer(player2);
        controller.setCurrentAdventureCard(pirates);
        resolveVisitor.visit(pirates, new NumDoubleCannonsActivationResponse(player2Name, 0, ""));
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates defeated you!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates defeated " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView1).askToRollDice();
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), pirates);
    }

    @Test
    void visit_pirates_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerTies_and_nextPlayerIsNotNull() {
        shipboard1.placePiece(3, 3, new Cannon("", 3, 3, 3, 3, 1, ""));
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(pirates);
        resolveVisitor.visit(pirates, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against you!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against " + player1.getName() + "!" + TUI.RESET);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), pirates);
    }

    @Test
    void visit_pirates_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerTies_and_NextPlayerIsNull_and_defeatedListIsNotEmpty() {
        pirates.addDefeatedPlayer(player1);
        shipboard2.placePiece(3, 3, new Cannon("", 3, 3, 3, 3, 1, ""));
        resolveVisitor.setActivePlayer(player2);
        controller.setCurrentAdventureCard(pirates);
        resolveVisitor.visit(pirates, new NumDoubleCannonsActivationResponse(player2Name, 0, ""));
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against you!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView1).askToRollDice();
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), pirates);
    }

    @Test
    void visit_pirates_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerTies_and_NextPlayerIsNull_and_defeatedListIsEmpty() {
        shipboard2.placePiece(3, 3, new Cannon("", 3, 3, 3, 3, 1, ""));
        resolveVisitor.setActivePlayer(player2);
        controller.setCurrentAdventureCard(pirates);
        resolveVisitor.visit(pirates, new NumDoubleCannonsActivationResponse(player2Name, 0, ""));
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against you!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_pirates_coordinatesDoubleCannonActivationResponse_whenSenderIsNotTheActivePlayer() {
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 3, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(pirates, message);
    }

    @Test
    void visit_pirates_coordinatesDoubleCannonActivationResponse_whenIsPossibleToActivateDC_but_remainingNumIsMoreThan0() {
        pirates.saveNumDoubleCannonsActivation(player1, 2);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_pirates_coordinatesDoubleCannonActivationResponse_whenIsPossibleToActivateDC_and_remainingNumIs0() {
        pirates.saveNumDoubleCannonsActivation(player1, 1);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void visit_pirates_coordinatesDoubleCannonActivationResponse_whenIsNotPossibleToActivateDC_but_coordinatesAreInBonds() {
        pirates.saveNumDoubleCannonsActivation(player1, 1);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot activate double cannon!" + TUI.RESET);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_pirates_coordinatesDoubleCannonActivationResponse_whenIsNotPossibleToActivateDC_and_coordinatesAreOutOfBonds() {
        pirates.saveNumDoubleCannonsActivation(player1, 1);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 1, 6, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_pirates_coordinatesBatteryComponentRemovalResponse_whenSenderIsNotTheActivePlayer() {
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 3, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(pirates, message);
    }

    @Test
    void visit_pirates_coordinatesBatteryComponentRemovalResponse_whenIsNotPossibleToRemoveBC_and_remainingNumIsMoreThan0() {
        pirates.saveNumDoubleCannonsActivation(player1, 2);
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 8, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void visit_pirates_coordinatesBatteryComponentRemovalResponse_whenIsNotPossibleToRemoveBC_and_coordinatesAreOutOfBonds() {
        pirates.saveNumDoubleCannonsActivation(player1, 1);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 1, 6, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void visit_pirates_coordinatesBatteryComponentRemovalResponse_whenPlayerWins() {
        controller.setCurrentAdventureCard(pirates);
        pirates.saveNumDoubleCannonsActivation(player1, 0);
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 4, new Cannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 5, new Cannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        pirates.setInitialCurrentPlayerFirePower(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the pirates!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + player1.getName() + " defeated the pirates!" + TUI.RESET);
        verify(virtualView1).askToClaimReward(controller.getCurrentAdventureCard());
    }

    @Test
    void visit_pirates_coordinatesBatteryComponentRemovalResponse_whenPlayerLoses_andNextPlayerIsNotNull() {
        controller.setCurrentAdventureCard(pirates);
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        pirates.saveNumDoubleCannonsActivation(player1, 0);
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        pirates.setInitialCurrentPlayerFirePower(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates defeated you!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates defeated " + player1.getName() + "!" + TUI.RESET);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), pirates);
    }

    @Test
    void visit_pirates_coordinatesBatteryComponentRemovalResponse_whenPlayerLoses_andNextPlayerIsNull_and_defeatedListIsNotNull() {
        controller.setCurrentAdventureCard(pirates);
        pirates.saveNumDoubleCannonsActivation(player2, 0);
        pirates.addDefeatedPlayer(player1);
        shipboard2.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player2Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(pirates, message);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates defeated you!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates defeated " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView1).askToRollDice();
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), pirates);
    }

    @Test
    void visit_pirates_coordinatesBatteryComponentRemovalResponse_whenPlayerTies_andNextPlayerIsNotNull() {
        controller.setCurrentAdventureCard(pirates);
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 4, new Cannon("", 3, 3, 3, 3, 1, ""));
        pirates.saveNumDoubleCannonsActivation(player1, 0);
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        pirates.setInitialCurrentPlayerFirePower(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against you!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against " + player1.getName() + "!" + TUI.RESET);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), pirates);
    }

    @Test
    void visit_pirates_coordinatesBatteryComponentRemovalResponse_whenPlayerTies_andNextPlayerIsNull_and_defeatedListIsNotNull() {
        controller.setCurrentAdventureCard(pirates);
        shipboard2.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 4, new Cannon("", 3, 3, 3, 3, 1, ""));
        pirates.saveNumDoubleCannonsActivation(player2, 0);
        pirates.addDefeatedPlayer(player1);
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player2Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player2);
        pirates.setInitialCurrentPlayerFirePower(player2);
        resolveVisitor.visit(pirates, message);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against you!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView1).askToRollDice();
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), pirates);
    }

    @Test
    void visit_pirates_coordinatesBatteryComponentRemovalResponse_whenPlayerTies_andNextPlayerIsNull_and_defeatedListIsNull() {
        controller.setCurrentAdventureCard(pirates);
        shipboard2.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 4, new Cannon("", 3, 3, 3, 3, 1, ""));
        pirates.saveNumDoubleCannonsActivation(player2, 0);
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player2Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player2);
        pirates.setInitialCurrentPlayerFirePower(player2);
        resolveVisitor.visit(pirates, message);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against you!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Pirates tied against " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_pirates_claimRewardResponse_whenSenderIsNotTheActivePlayer() {
        ClaimRewardResponse message = new ClaimRewardResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(pirates, message);
    }

    @Test
    void visit_pirates_claimRewardResponse_whenResponseIsYes_and_defeatedListIsEmpty() {
        ClaimRewardResponse message = new ClaimRewardResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_pirates_claimRewardResponse_whenResponseIsNo_and_defeatedListIsNotEmpty() {
        pirates.addDefeatedPlayer(player1);
        ClaimRewardResponse message = new ClaimRewardResponse(player2Name, false, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).askToRollDice();
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), pirates);
    }

    @Test
    void visit_pirates_throwDiceResponse_whenSenderIsNotTheActivePlayer() {
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player2);
        pirates.addDefeatedPlayer(player2);
        resolveVisitor.visit(pirates, message);
    }

    @Test
    void visit_pirates_throwDiceResponse_whenCannonFireIsBig_and_isNotTheLastHit() {
        pirates.addDefeatedPlayer(player1);
        pirates.addDefeatedPlayer(player2);
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).askToRollDice();
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), pirates);
    }

    @Test
    void visit_pirates_throwDiceResponse_whenCannonFireIsBig_and_isTheLastHit() {
        pirates.addDefeatedPlayer(player1);
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        pirates.incrementFireIndex();
        pirates.incrementFireIndex();
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_pirates_throwDiceResponse_whenCannonFireIsNotBig_and_noPlayerHasBatteries_and_isNotLastHit() {
        pirates.addDefeatedPlayer(player1);
        pirates.addDefeatedPlayer(player2);
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        pirates.incrementFireIndex();
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).askToRollDice();
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), pirates);
    }

    @Test
    void visit_pirates_throwDiceResponse_whenCannonFireIsNotBig_and_noPlayerHasBatteries_and_isLastHit() {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf = new CannonFire(false, Coordinate.EAST);
        list.add(cf);
        Pirates pirates = new Pirates("", 1, 1, 1, list, "");
        pirates.addDefeatedPlayer(player1);
        pirates.addDefeatedPlayer(player2);
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_pirates_throwDiceResponse_whenCannonFireIsNotBig_and_onePlayerHasBatteriesAndShield() {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf = new CannonFire(false, Coordinate.SOUTH);
        list.add(cf);
        Pirates pirates = new Pirates("", 1, 1, 1, list, "");
        ShieldGenerator shield = new ShieldGenerator("", 3, 3, 3, 3, "");
        shield.turnLeft();
        shield.turnLeft();
        shipboard2.placePiece(3, 3, shield);
        shipboard2.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        pirates.addDefeatedPlayer(player1);
        pirates.addDefeatedPlayer(player2);
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView2).askToActivateShield(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), pirates);
    }

    @Test
    void visit_pirates_shieldActivationResponse_whenSenderIsNotTheActivePlayer() {
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(pirates, message);
    }

    @Test
    void visit_pirates_shieldActivationResponse_whenResponseIsYes() {
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForShieldActivation(player1.getShipboard());
    }

    @Test
    void visit_pirates_shieldActivationResponse_whenResponseIsNo_and_nextPlayerIsNull_and_isLastHit() {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf = new CannonFire(false, Coordinate.NORTH);
        list.add(cf);
        Pirates pirates = new Pirates("", 1, 1, 1, list, "");
        shipboard1.placePiece(3, 3, new ShieldGenerator("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        pirates.addDefeatedPlayer(player1);
        pirates.addDefeatedPlayer(player2);
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, false, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_pirates_shieldActivationResponse_whenResponseIsNo_and_nextPlayerIsNull_and_isNotLastHit() {
        shipboard1.placePiece(3, 3, new ShieldGenerator("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        pirates.addDefeatedPlayer(player1);
        pirates.addDefeatedPlayer(player2);
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, false, "");
        resolveVisitor.setActivePlayer(player1);
        pirates.incrementFireIndex();
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).askToRollDice();
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), pirates);
    }

    @Test
    void visit_pirates_shieldActivationResponse_whenResponseIsNo_and_nextPlayerIsNotNull() {
        shipboard1.placePiece(3, 3, new ShieldGenerator("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 3, new ShieldGenerator("", 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        pirates.addDefeatedPlayer(player1);
        pirates.addDefeatedPlayer(player2);
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, false, "");
        resolveVisitor.setActivePlayer(player1);
        pirates.incrementFireIndex();
        resolveVisitor.visit(pirates, message);
        verify(virtualView2).askToActivateShield(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), pirates);
    }

    @Test
    void visit_pirates_shieldCoordinatesBatteryComponentRemovalResponse_whenSenderIsNotTheActivePlayer() {
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 3, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(pirates, message);
    }

    @Test
    void visit_pirates_shieldCoordinatesBatteryComponentRemovalResponse_whenCoordinatesAreOutOfBounds() {
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 3, 3, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForShieldActivation(player1.getShipboard());
    }

    @Test
    void visit_pirates_shieldCoordinatesBatteryComponentRemovalResponse_whenCoordinatesAreInOfBounds_but_cannotRemoveBC() {
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries from here!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForShieldActivation(player1.getShipboard());
    }

    @Test
    void visit_pirates_shieldCoordinatesBatteryComponentRemovalResponse_whenIsPossibleToRemoveBC_and_nextPlayerIsNull_and_isLastHit() {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf = new CannonFire(false, Coordinate.NORTH);
        list.add(cf);
        Pirates pirates = new Pirates("", 1, 1, 1, list, "");
        pirates.setDiceResult(3);
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_pirates_shieldCoordinatesBatteryComponentRemovalResponse_whenIsPossibleToRemoveBC_and_nextPlayerIsNull_and_isNotLastHit() {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf = new CannonFire(false, Coordinate.NORTH);
        CannonFire cf1 = new CannonFire(false, Coordinate.NORTH);
        list.add(cf);
        list.add(cf1);
        Pirates pirates = new Pirates("", 1, 1, 1, list, "");
        pirates.setDiceResult(3);
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        pirates.addDefeatedPlayer(player1);
        pirates.addDefeatedPlayer(player2);
        resolveVisitor.visit(pirates, message);
        verify(virtualView1).askToRollDice();
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), pirates);
    }

    @Test
    void visit_pirates_shieldCoordinatesBatteryComponentRemovalResponse_whenIsPossibleToRemoveBC_and_nextPlayerIsNotNull() {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf = new CannonFire(false, Coordinate.NORTH);
        list.add(cf);
        Pirates pirates = new Pirates("", 1, 1, 1, list, "");
        pirates.setDiceResult(3);
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 3, new ShieldGenerator("", 3, 3, 3, 3, ""));
        pirates.addDefeatedPlayer(player1);
        pirates.addDefeatedPlayer(player2);
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(pirates, message);
        verify(virtualView2).askToActivateShield(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), pirates);
    }

    @Test
    void test_slavers_ShowMyShipboardRequest() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, new ShowMyShipboardRequest(player1Name, ""));
        verify(virtualView1).showGenericMessage("This is your ship:");
        verify(virtualView1).showShipboardResponse(shipboard1, player1.getTotCredits(), null);
    }

    @Test
    void test_slavers_DefaultCase() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, new LoginRequestMessage(player1Name, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void test_slavers_ShowPlayersShipboard() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, new ShowPlayersShipboard(player1Name, player2Name, ""));
        verify(virtualView1).showGenericMessage("This is the ship of " + player2Name);
        verify(virtualView1).showShipboardResponse(shipboard2, null, player2.getLastCredits());
    }

    @Test
    void test_slavers_ShowAnotherShipboardRequest() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, new ShowAnotherShipboardRequest(player1Name, ""));
        List<String> players = new LinkedList<>();
        players.add(player2Name);
        verify(virtualView1).chooseShipboardToShowNotification(players);
    }

    @Test
    void test_slavers_ShowCurrentAdventureCardRequest_whenVirtualViewIsNotNull() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(slavers);
        resolveVisitor.visit(slavers, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(slavers);
    }

    @Test
    void test_slavers_ShowCurrentAdventureCardRequest_whenVirtualViewIsNull() throws InsufficientAstronautsException {
        game.getFlightBoard().getPlayersWhoGaveUpList().add(player1);
        game.getFlightBoard().removePlayer(player1Name);
        controller.setCurrentAdventureCard(slavers);
        resolveVisitor.visit(slavers, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(slavers);
    }

    @Test
    void test_slavers_ShowFlightboardRequest() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, new ShowFlightboardRequest(player1Name, ""));
        verify(virtualView1).showFlightboard(game.getFlightBoard());
    }

    @Test
    void test_slavers_GiveUpRequest() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, new GiveUpRequest(player1Name, true, ""));
        verify(virtualView1).showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");
        verify(virtualView2).showGenericMessage("\n\n" + TUI.YELLOW_BG + player1Name + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
        resolveVisitor.visit(slavers, new GiveUpRequest(player2Name, false, ""));
    }


    @Test
    void visit_slavers_numDoubleCannonsActivationResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        NumDoubleCannonsActivationResponse message = new NumDoubleCannonsActivationResponse(player1Name, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(slavers, message);
    }

    @Test
    void visit_slavers_numDoubleCannonsActivationResponse_whenCannotActivateSuchNumOfDoubleEngines() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, new NumDoubleCannonsActivationResponse(player1Name, 1, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double cannons!" + TUI.RESET);
        verify(virtualView1).askNumDoubleCannonsActivation(player1.getShipboard());
    }

    @Test
    void visit_slavers_numDoubleCannonActivationResponse_whenIsPossibleToActivateSuchNumOfDoubleEngines() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 3, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, new NumDoubleCannonsActivationResponse(player1Name, 1, ""));
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_slavers_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerWins() throws InsufficientAstronautsException {
        Cannon c1 = new Cannon("", 3, 3, 3, 3, 1, "");
        Cannon c2 = new Cannon("", 3, 3, 3, 3, 1, "");
        shipboard1.placePiece(3, 3, c1);
        shipboard1.placePiece(3, 4, c2);
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(slavers);
        resolveVisitor.visit(slavers, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the slavers!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + player1.getName() + " defeated the slavers!" + TUI.RESET);
        verify(virtualView1).askToClaimReward(controller.getCurrentAdventureCard());
    }

    @Test
    void visit_slavers_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerLoses_andCrewNumIsMoreThanRequired() throws InsufficientAstronautsException {
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        Cabins c2 = new Cabins("", 3, 3, 3, 3, 2, "");
        c2.setCabinWithAstronauts();
        Cabins c3 = new Cabins("", 3, 3, 3, 3, 2, "");
        c3.setCabinWithAstronauts();
        shipboard1.placePiece(3, 3, c1);
        shipboard1.placePiece(3, 4, c2);
        shipboard1.placePiece(3, 5, c3);
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(slavers);
        resolveVisitor.visit(slavers, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated you!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated " + player1.getName() + "!" + TUI.RESET);
        verify(virtualView1).askCoordinatesCrewRemoval(player1.getShipboard());
    }

    @Test
    void visit_slavers_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerLoses_and_NextPlayerIsNotNull_andCrewNumIsMinusThanRequired() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(slavers);
        resolveVisitor.visit(slavers, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated you!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated " + player1.getName() + "!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "All your crew have been removed!" + TUI.RESET);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), slavers);
    }

    @Test
    void visit_slavers_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerLoses_and_NextPlayerIsNull() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player2);
        controller.setCurrentAdventureCard(slavers);
        resolveVisitor.visit(slavers, new NumDoubleCannonsActivationResponse(player2Name, 0, ""));
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated you!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_slavers_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerTies_and_nextPlayerIsNotNull() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 3, new Cannon("", 3, 3, 3, 3, 1, ""));
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(slavers);
        resolveVisitor.visit(slavers, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "you tied against slavers!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers tied against " + player1.getName() + "!" + TUI.RESET);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), slavers);
    }

    @Test
    void visit_slavers_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerTies_and_NextPlayerIsNull() throws InsufficientAstronautsException {
        shipboard2.placePiece(3, 3, new Cannon("", 3, 3, 3, 3, 1, ""));
        resolveVisitor.setActivePlayer(player2);
        controller.setCurrentAdventureCard(slavers);
        resolveVisitor.visit(slavers, new NumDoubleCannonsActivationResponse(player2Name, 0, ""));
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "you tied against slavers!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers tied against " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_slavers_coordinatesDoubleCannonActivationResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 3, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(slavers, message);
    }

    @Test
    void visit_slavers_coordinatesDoubleCannonActivationResponse_whenIsPossibleToActivateDC_but_remainingNumIsMoreThan0() throws InsufficientAstronautsException {
        slavers.saveNumDoubleCannonsActivation(player1, 2);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_slavers_coordinatesDoubleCannonActivationResponse_whenIsPossibleToActivateDC_and_remainingNumIs0() throws InsufficientAstronautsException {
        slavers.saveNumDoubleCannonsActivation(player1, 1);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void visit_slavers_coordinatesDoubleCannonActivationResponse_whenIsNotPossibleToActivateDC_but_coordinatesAreInBonds() throws InsufficientAstronautsException {
        slavers.saveNumDoubleCannonsActivation(player1, 1);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_slavers_coordinatesDoubleCannonActivationResponse_whenIsNotPossibleToActivateDC_and_coordinatesAreOutOfBonds() throws InsufficientAstronautsException {
        slavers.saveNumDoubleCannonsActivation(player1, 1);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 1, 6, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_slavers_coordinatesBatteryComponentRemovalResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 3, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(slavers, message);
    }

    @Test
    void visit_slavers_coordinatesBatteryComponentRemovalResponse_whenIsNotPossibleToRemoveBC_and_remainingNumIsMoreThan0() throws InsufficientAstronautsException {
        slavers.saveNumDoubleCannonsActivation(player1, 2);
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 8, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void visit_slavers_coordinatesBatteryComponentRemovalResponse_whenIsNotPossibleToRemoveBC_and_coordinatesAreOutOfBonds() throws InsufficientAstronautsException {
        slavers.saveNumDoubleCannonsActivation(player1, 1);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 1, 6, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void visit_slavers_coordinatesBatteryComponentRemovalResponse_whenPlayerWins_and_canHostGB() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 6, new CargoHolds("", 3, 3, 3, 3, 2, true, ""));
        controller.setCurrentAdventureCard(slavers);
        slavers.saveNumDoubleCannonsActivation(player1, 0);
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 4, new Cannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 5, new Cannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        slavers.setInitialCurrentPlayerFirePower(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the slavers!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + player1.getName() + " defeated the slavers!" + TUI.RESET);
        verify(virtualView1).askToClaimReward(controller.getCurrentAdventureCard());
    }

    @Test
    void visit_slavers_coordinatesBatteryComponentRemovalResponse_whenPlayerWins() throws InsufficientAstronautsException {
        controller.setCurrentAdventureCard(slavers);
        slavers.saveNumDoubleCannonsActivation(player1, 0);
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 4, new Cannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 5, new Cannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        slavers.setInitialCurrentPlayerFirePower(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the slavers!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + player1.getName() + " defeated the slavers!" + TUI.RESET);
        verify(virtualView1).askToClaimReward(controller.getCurrentAdventureCard());
    }

    @Test
    void visit_slavers_coordinatesBatteryComponentRemovalResponse_whenPlayerLoses_andNextPlayerIsNotNull() throws InsufficientAstronautsException {
        controller.setCurrentAdventureCard(slavers);
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        slavers.saveNumDoubleCannonsActivation(player1, 0);
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        slavers.setInitialCurrentPlayerFirePower(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated you!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated " + player1.getName() + "!" + TUI.RESET);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), slavers);
    }

    @Test
    void visit_slavers_coordinatesBatteryComponentRemovalResponse_whenPlayerLoses_andNextPlayerIsNull_and_allCrewRemoved() throws InsufficientAstronautsException {
        controller.setCurrentAdventureCard(slavers);
        slavers.saveNumDoubleCannonsActivation(player2, 0);
        shipboard2.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player2Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(slavers, message);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated you!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "All your crew have been removed!" + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_slavers_coordinatesBatteryComponentRemovalResponse_whenPlayerLoses_andNextPlayerIsNull_and_allNotCrewRemoved() throws InsufficientAstronautsException {
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        Cabins c2 = new Cabins("", 3, 3, 3, 3, 2, "");
        c2.setCabinWithAstronauts();
        Cabins c3 = new Cabins("", 3, 3, 3, 3, 2, "");
        c3.setCabinWithAstronauts();
        shipboard2.placePiece(3, 3, c1);
        shipboard2.placePiece(3, 4, c2);
        shipboard2.placePiece(3, 5, c3);
        shipboard2.placePiece(3, 6, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        controller.setCurrentAdventureCard(slavers);
        slavers.saveNumDoubleCannonsActivation(player2, 0);
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player2Name, 7, 9, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(slavers, message);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated you!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers defeated " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView2).askCoordinatesCrewRemoval(player2.getShipboard());
    }

    @Test
    void visit_slavers_coordinatesBatteryComponentRemovalResponse_whenPlayerTies_andNextPlayerIsNotNull() throws InsufficientAstronautsException {
        controller.setCurrentAdventureCard(slavers);
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 4, new Cannon("", 3, 3, 3, 3, 1, ""));
        slavers.saveNumDoubleCannonsActivation(player1, 0);
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        slavers.setInitialCurrentPlayerFirePower(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "you tied against slavers!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers tied against " + player1.getName() + "!" + TUI.RESET);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), slavers);
    }

    @Test
    void visit_slavers_coordinatesBatteryComponentRemovalResponse_whenPlayerTies_andNextPlayerIsNull() throws InsufficientAstronautsException {
        controller.setCurrentAdventureCard(slavers);
        shipboard2.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 4, new Cannon("", 3, 3, 3, 3, 1, ""));
        slavers.saveNumDoubleCannonsActivation(player2, 0);
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player2Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player2);
        slavers.setInitialCurrentPlayerFirePower(player2);
        resolveVisitor.visit(slavers, message);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "you tied against slavers!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Slavers tied against " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_slavers_coordinatesCrewRemovalResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(slavers, message);
    }

    @Test
    void visit_slavers_coordinatesCrewRemovalResponse_whenCannotRemoveCrew() throws InsufficientAstronautsException {
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 7, 7, "");
        shipboard1.placePiece(3, 4, new Piece("", 3, 3, 3, 3, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove astronauts or alien!" + TUI.RESET);
        verify(virtualView1).askCoordinatesCrewRemoval(player1.getShipboard());
    }

    @Test
    void visit_slavers_coordinatesCrewRemovalResponse_CrewStillToLoseIsMoreThan0() throws InsufficientAstronautsException {
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 7, 7, "");
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).askCoordinatesCrewRemoval(player1.getShipboard());
    }

    @Test
    void visit_slavers_coordinatesCrewRemovalResponse_CrewStillToLoseIs0_andNextPlayerIsNull() throws InsufficientAstronautsException {
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player2Name, 7, 7, "");
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.setActivePlayer(player2);
        slavers.decrementAstronautsStillToLose();
        slavers.decrementAstronautsStillToLose();
        slavers.decrementAstronautsStillToLose();
        slavers.decrementAstronautsStillToLose();
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_slavers_coordinatesCrewRemovalResponse_CrewStillToLoseIs0_andNextPlayerIsNotNull() throws InsufficientAstronautsException {
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 7, 7, "");
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.setActivePlayer(player1);
        slavers.decrementAstronautsStillToLose();
        slavers.decrementAstronautsStillToLose();
        slavers.decrementAstronautsStillToLose();
        slavers.decrementAstronautsStillToLose();
        resolveVisitor.visit(slavers, message);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), slavers);
    }

    @Test
    void visit_slavers_coordinatesCrewRemovalResponse_whenCoordinatesOutOfBonds() throws InsufficientAstronautsException {
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 2, 2, "");
        shipboard1.placePiece(3, 4, new Piece("", 3, 3, 3, 3, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesCrewRemoval(player1.getShipboard());
    }

    @Test
    void visit_slavers_claimRewardResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        ClaimRewardResponse message = new ClaimRewardResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(slavers, message);
    }

    @Test
    void visit_slavers_claimRewardResponse_whenResponseIsNo() throws InsufficientAstronautsException {
        ClaimRewardResponse message = new ClaimRewardResponse(player1Name, false, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_slavers_claimRewardResponse_whenResponseIsYes() throws InsufficientAstronautsException {
        ClaimRewardResponse message = new ClaimRewardResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(slavers, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }


    @Test
    void test_smugglers_ShowMyShipboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, new ShowMyShipboardRequest(player1Name, ""));
        verify(virtualView1).showGenericMessage("This is your ship:");
        verify(virtualView1).showShipboardResponse(shipboard1, player1.getTotCredits(), null);
    }

    @Test
    void test_smugglers_DefaultCase(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, new LoginRequestMessage(player1Name, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void test_smugglers_ShowPlayersShipboard(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, new ShowPlayersShipboard(player1Name, player2Name, ""));
        verify(virtualView1).showGenericMessage("This is the ship of " + player2Name);
        verify(virtualView1).showShipboardResponse(shipboard2, null, player2.getLastCredits());
    }

    @Test
    void test_smugglers_ShowAnotherShipboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, new ShowAnotherShipboardRequest(player1Name, ""));
        List<String> players = new LinkedList<>();
        players.add(player2Name);
        verify(virtualView1).chooseShipboardToShowNotification(players);
    }

    @Test
    void test_smugglers_ShowCurrentAdventureCardRequest_whenVirtualViewIsNotNull(){
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(smugglers);
        resolveVisitor.visit(smugglers, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(smugglers);
    }

    @Test
    void test_smugglers_ShowCurrentAdventureCardRequest_whenVirtualViewIsNull(){
        game.getFlightBoard().getPlayersWhoGaveUpList().add(player1);
        game.getFlightBoard().removePlayer(player1Name);
        controller.setCurrentAdventureCard(smugglers);
        resolveVisitor.visit(smugglers, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(smugglers);
    }

    @Test
    void test_smugglers_ShowFlightboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, new ShowFlightboardRequest(player1Name, ""));
        verify(virtualView1).showFlightboard(game.getFlightBoard());
    }

    @Test
    void test_smugglers_GiveUpRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, new GiveUpRequest(player1Name, true, ""));
        verify(virtualView1).showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");
        verify(virtualView2).showGenericMessage("\n\n" + TUI.YELLOW_BG + player1Name + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
        resolveVisitor.visit(smugglers, new GiveUpRequest(player2Name, false, ""));
    }

    @Test
    void visit_smugglers_numDoubleCannonsActivationResponse_whenSenderIsNotTheActivePlayer() {
        NumDoubleCannonsActivationResponse message = new NumDoubleCannonsActivationResponse(player1Name, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(smugglers, message);
    }

    @Test
    void visit_smugglers_numDoubleCannonsActivationResponse_whenCannotActivateSuchNumOfDoubleEngines() {
        shipboard1.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, new NumDoubleCannonsActivationResponse(player1Name, 1, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double cannons!" + TUI.RESET);
        verify(virtualView1).askNumDoubleCannonsActivation(player1.getShipboard());
    }

    @Test
    void visit_smugglers_numDoubleCannonActivationResponse_whenIsPossibleToActivateSuchNumOfDoubleEngines() {
        shipboard1.placePiece(3, 3, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, new NumDoubleCannonsActivationResponse(player1Name, 1, ""));
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_smugglers_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerWins_but_cannotHostGB() {
        Cannon c1 = new Cannon("", 3, 3, 3, 3, 1, "");
        Cannon c2 = new Cannon("", 3, 3, 3, 3, 1, "");
        shipboard1.placePiece(3, 3, c1);
        shipboard1.placePiece(3, 4, c2);
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(smugglers);
        resolveVisitor.visit(smugglers, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the smugglers!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + player1.getName() + " defeated the smugglers!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "your ship cannot host goods block!" + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_smugglers_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerWins_and_canHostGB() {
        controller.setCurrentAdventureCard(smugglers);
        shipboard1.placePiece(3, 5, new CargoHolds("", 3, 3, 3, 3, 3, true, ""));
        Cannon c1 = new Cannon("", 3, 3, 3, 3, 1, "");
        Cannon c2 = new Cannon("", 3, 3, 3, 3, 1, "");
        shipboard1.placePiece(3, 3, c1);
        shipboard1.placePiece(3, 4, c2);
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(smugglers);
        resolveVisitor.visit(smugglers, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the smugglers!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + player1.getName() + " defeated the smugglers!" + TUI.RESET);
        verify(virtualView1).askToClaimReward(controller.getCurrentAdventureCard());
    }

    @Test
    void visit_smugglers_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerLoses_andGBIsMoreThanRequired() {
        CargoHolds c1 = new CargoHolds("", 3, 3, 3, 3, 2, false, "");
        c1.loadGoodsBlockAnyway(new GoodsBlock(2), 0);
        CargoHolds c2 = new CargoHolds("", 3, 3, 3, 3, 2, false, "");
        c2.loadGoodsBlockAnyway(new GoodsBlock(2), 0);
        CargoHolds c3 = new CargoHolds("", 3, 3, 3, 3, 2, false, "");
        c3.loadGoodsBlockAnyway(new GoodsBlock(2), 0);
        shipboard1.placePiece(3, 3, c1);
        shipboard1.placePiece(3, 4, c2);
        shipboard1.placePiece(3, 5, c3);
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(smugglers);
        resolveVisitor.visit(smugglers, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated you!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated " + player1.getName() + "!" + TUI.RESET);
        verify(virtualView1).askCoordinatesToRemoveGoodBlock(player1.getShipboard());
    }

    @Test
    void visit_smugglers_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerLoses_and_NextPlayerIsNotNull_andGBNumIsMinusThanRequired() {
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(smugglers);
        resolveVisitor.visit(smugglers, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated you!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated " + player1.getName() + "!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "All your goods block have been removed!" + TUI.RESET);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), smugglers);
    }

    @Test
    void visit_smugglers_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerLoses_and_NextPlayerIsNull() {
        resolveVisitor.setActivePlayer(player2);
        controller.setCurrentAdventureCard(smugglers);
        resolveVisitor.visit(smugglers, new NumDoubleCannonsActivationResponse(player2Name, 0, ""));
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated you!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_smugglers_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerTies_and_nextPlayerIsNotNull() {
        shipboard1.placePiece(3, 3, new Cannon("", 3, 3, 3, 3, 1, ""));
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(smugglers);
        resolveVisitor.visit(smugglers, new NumDoubleCannonsActivationResponse(player1Name, 0, ""));
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "you tied against smugglers!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers tied against " + player1.getName() + "!" + TUI.RESET);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), smugglers);
    }

    @Test
    void visit_smugglers_numDoubleCannonActivationResponse_whenNumDoubleCannonsActivationResponseIs0_and_playerTies_and_NextPlayerIsNull() {
        shipboard2.placePiece(3, 3, new Cannon("", 3, 3, 3, 3, 1, ""));
        resolveVisitor.setActivePlayer(player2);
        controller.setCurrentAdventureCard(smugglers);
        resolveVisitor.visit(smugglers, new NumDoubleCannonsActivationResponse(player2Name, 0, ""));
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "you tied against smugglers!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers tied against " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_smugglers_coordinatesDoubleCannonActivationResponse_whenSenderIsNotTheActivePlayer() {
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 3, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(smugglers, message);
    }

    @Test
    void visit_smugglers_coordinatesDoubleCannonActivationResponse_whenIsPossibleToActivateDC_but_remainingNumIsMoreThan0() {
        smugglers.saveNumDoubleCannonsActivation(player1, 2);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_smugglers_coordinatesDoubleCannonActivationResponse_whenIsPossibleToActivateDC_and_remainingNumIs0() {
        smugglers.saveNumDoubleCannonsActivation(player1, 1);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void visit_smugglers_coordinatesDoubleCannonActivationResponse_whenIsNotPossibleToActivateDC_but_coordinatesAreInBonds() {
        smugglers.saveNumDoubleCannonsActivation(player1, 1);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot activate double cannon!" + TUI.RESET);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_smugglers_coordinatesDoubleCannonActivationResponse_whenIsNotPossibleToActivateDC_and_coordinatesAreOutOfBonds() {
        smugglers.saveNumDoubleCannonsActivation(player1, 1);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 1, 6, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_smugglers_coordinatesBatteryComponentRemovalResponse_whenSenderIsNotTheActivePlayer() {
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 3, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(smugglers, message);
    }

    @Test
    void visit_smugglers_coordinatesBatteryComponentRemovalResponse_whenIsNotPossibleToRemoveBC_and_remainingNumIsMoreThan0() {
        smugglers.saveNumDoubleCannonsActivation(player1, 2);
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 8, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void visit_smugglers_coordinatesBatteryComponentRemovalResponse_whenIsNotPossibleToRemoveBC_and_coordinatesAreOutOfBonds() {
        smugglers.saveNumDoubleCannonsActivation(player1, 1);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 1, 6, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void visit_smugglers_coordinatesBatteryComponentRemovalResponse_whenPlayerWins_and_canHostGB() {
        shipboard1.placePiece(3, 6, new CargoHolds("", 3, 3, 3, 3, 2, true, ""));
        controller.setCurrentAdventureCard(smugglers);
        smugglers.saveNumDoubleCannonsActivation(player1, 0);
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 4, new Cannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 5, new Cannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        smugglers.setInitialCurrentPlayerFirePower(player1);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the smugglers!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + player1.getName() + " defeated the smugglers!" + TUI.RESET);
        verify(virtualView1).askToClaimReward(controller.getCurrentAdventureCard());
    }

    @Test
    void visit_smugglers_coordinatesBatteryComponentRemovalResponse_whenPlayerWins_and_cannotHostGB() {
        controller.setCurrentAdventureCard(smugglers);
        smugglers.saveNumDoubleCannonsActivation(player1, 0);
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 4, new Cannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 5, new Cannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        smugglers.setInitialCurrentPlayerFirePower(player1);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "you defeated the smugglers!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + player1.getName() + " defeated the smugglers!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "your ship cannot host goods block!" + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_smugglers_coordinatesBatteryComponentRemovalResponse_whenPlayerLoses_andNextPlayerIsNotNull() {
        controller.setCurrentAdventureCard(smugglers);
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        smugglers.saveNumDoubleCannonsActivation(player1, 0);
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        smugglers.setInitialCurrentPlayerFirePower(player1);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated you!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated " + player1.getName() + "!" + TUI.RESET);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), smugglers);
    }

    @Test
    void visit_smugglers_coordinatesBatteryComponentRemovalResponse_whenPlayerLoses_andNextPlayerIsNull_and_allGBRemoved() {
        controller.setCurrentAdventureCard(smugglers);
        smugglers.saveNumDoubleCannonsActivation(player2, 0);
        shipboard2.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player2Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated you!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "All your goods block have been removed!" + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_smugglers_coordinatesBatteryComponentRemovalResponse_whenPlayerLoses_andNextPlayerIsNull_and_allNotGBRemoved() {
        CargoHolds ch = new CargoHolds("", 3, 3, 3, 3, 3, true, "");
        ch.loadGoodsBlockAnyway(new GoodsBlock(3), 0);
        ch.loadGoodsBlockAnyway(new GoodsBlock(3), 1);
        ch.loadGoodsBlockAnyway(new GoodsBlock(3), 2);
        CargoHolds ch2 = new CargoHolds("", 3, 3, 3, 3, 3, true, "");
        ch2.loadGoodsBlockAnyway(new GoodsBlock(3), 0);
        ch2.loadGoodsBlockAnyway(new GoodsBlock(3), 1);
        ch2.loadGoodsBlockAnyway(new GoodsBlock(3), 2);
        shipboard2.placePiece(3, 3, ch);
        shipboard2.placePiece(3, 4, ch2);
        controller.setCurrentAdventureCard(smugglers);
        smugglers.saveNumDoubleCannonsActivation(player2, 0);
        shipboard2.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player2Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated you!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers defeated " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView2).askCoordinatesToRemoveGoodBlock(player2.getShipboard());
    }

    @Test
    void visit_smugglers_coordinatesBatteryComponentRemovalResponse_whenPlayerTies_andNextPlayerIsNotNull() {
        controller.setCurrentAdventureCard(smugglers);
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 4, new Cannon("", 3, 3, 3, 3, 1, ""));
        smugglers.saveNumDoubleCannonsActivation(player1, 0);
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        smugglers.setInitialCurrentPlayerFirePower(player1);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "you tied against smugglers!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers tied against " + player1.getName() + "!" + TUI.RESET);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), smugglers);
    }

    @Test
    void visit_smugglers_coordinatesBatteryComponentRemovalResponse_whenPlayerTies_andNextPlayerIsNull() {
        controller.setCurrentAdventureCard(smugglers);
        shipboard2.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 4, new Cannon("", 3, 3, 3, 3, 1, ""));
        smugglers.saveNumDoubleCannonsActivation(player2, 0);
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player2Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player2);
        smugglers.setInitialCurrentPlayerFirePower(player2);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "you tied against smugglers!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Smugglers tied against " + player2.getName() + "!" + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_smugglers_coordinatesGoodsBlockRemovalResponse_whenSenderIsNotTheActivePlayer() {
        CoordinatesGoodsBlockRemovalResponse message = new CoordinatesGoodsBlockRemovalResponse(player1Name, 3, 3, 1, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(smugglers, message);
    }

    @Test
    void visit_smugglers_coordinatesGoodsBlockRemovalResponse_whenCoordinatesAreOutOfBounds() {
        CoordinatesGoodsBlockRemovalResponse message = new CoordinatesGoodsBlockRemovalResponse(player1Name, 3, 3, 1, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesToRemoveGoodBlock(player1.getShipboard());
    }

    @Test
    void visit_smugglers_coordinatesGoodsBlockRemovalResponse_whenCoordinatesAreInBounds_but_cannotRemoveGB() {
        CoordinatesGoodsBlockRemovalResponse message = new CoordinatesGoodsBlockRemovalResponse(player1Name, 7, 7, 1, "");
        smugglers.saveNumDoubleCannonsActivation(player1, 0);
        smugglers.checkResult(player1);
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove goods block!" + TUI.RESET);
        verify(virtualView1).askCoordinatesToRemoveGoodBlock(player1.getShipboard());
    }

    @Test
    void visit_smugglers_coordinatesGoodsBlockRemovalResponse_whenCoordinatesAreInBounds_and_cannotRemoveGB_and_GBIsTheLast_and_nextPlayerIsNull() {
        List<GoodsBlock> goodsBlocksList = new ArrayList<>();
        GoodsBlock gb1 = new GoodsBlock(4);
        goodsBlocksList.add(gb1);
        GoodsBlock gb2 = new GoodsBlock(3);
        goodsBlocksList.add(gb2);
        GoodsBlock gb3 = new GoodsBlock(3);
        goodsBlocksList.add(gb3);
        Smugglers smugglers = new Smugglers("", 1, 1, 1, goodsBlocksList, "");
        CargoHolds ch = new CargoHolds("", 3, 3, 3, 3, 3, true, "");
        ch.loadGoodsBlockAnyway(new GoodsBlock(4), 0);
        shipboard2.placePiece(3, 4, ch);
        CoordinatesGoodsBlockRemovalResponse message = new CoordinatesGoodsBlockRemovalResponse(player2Name, 7, 7, 1, "");
        smugglers.saveNumDoubleCannonsActivation(player2, 0);
        smugglers.checkResult(player2);
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_smugglers_coordinatesGoodsBlockRemovalResponse_whenCoordinatesAreInBounds_and_cannotRemoveGB_and_GBIsTheLast_and_nextPlayerIsNotNull() {
        List<GoodsBlock> goodsBlocksList = new ArrayList<>();
        GoodsBlock gb1 = new GoodsBlock(4);
        goodsBlocksList.add(gb1);
        GoodsBlock gb2 = new GoodsBlock(3);
        goodsBlocksList.add(gb2);
        GoodsBlock gb3 = new GoodsBlock(3);
        goodsBlocksList.add(gb3);
        Smugglers smugglers = new Smugglers("", 1, 1, 1, goodsBlocksList, "");
        CargoHolds ch = new CargoHolds("", 3, 3, 3, 3, 3, true, "");
        ch.loadGoodsBlockAnyway(new GoodsBlock(4), 0);
        shipboard1.placePiece(3, 4, ch);
        CoordinatesGoodsBlockRemovalResponse message = new CoordinatesGoodsBlockRemovalResponse(player1Name, 7, 7, 1, "");
        smugglers.saveNumDoubleCannonsActivation(player1, 0);
        smugglers.checkResult(player1);
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), smugglers);
    }

    @Test
    void visit_smugglers_claimRewardResponse_whenSenderIsNotTheActivePlayer() {
        ClaimRewardResponse message = new ClaimRewardResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(smugglers, message);
    }

    @Test
    void visit_smugglers_claimRewardResponse_whenResponseIsNo() {
        ClaimRewardResponse message = new ClaimRewardResponse(player1Name, false, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_smugglers_claimRewardResponse_whenResponseIsYes() {
        ClaimRewardResponse message = new ClaimRewardResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player1);
        GoodsBlock gb = smugglers.getGoodsBlocksList().getFirst();
        resolveVisitor.visit(smugglers, message);
        verify(virtualView1).askToLoadGoodBlock(gb, player1.getShipboard());
    }

    @Test
    void test_smugglers_loadGoodsBlockResponse_falseResponse_and_isNotTheLastGoodBlock() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, new LoadGoodsBlockResponse(player1Name, 7, 7, 1, false, ""));
        verify(virtualView1).askToLoadGoodBlock(smugglers.getCurrentGoodsBlock(), shipboard1);
    }

    @Test
    void test_smugglers_loadGoodsBlockResponse_falseResponse_and_isTheLastGoodBlock() {
        resolveVisitor.setActivePlayer(player1);
        smugglers.getFirstGoodsBlockInRemainingList();
        smugglers.getFirstGoodsBlockInRemainingList();
        smugglers.getFirstGoodsBlockInRemainingList();
        resolveVisitor.visit(smugglers, new LoadGoodsBlockResponse(player1Name, 7, 7, 1, false, ""));
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void test_smugglers_loadGoodsBlockResponse_trueResponse_but_coordinatesAreOutOfBounds() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(smugglers, new LoadGoodsBlockResponse(player1Name, -1, 3, 1, true, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askToLoadGoodBlock(smugglers.getCurrentGoodsBlock(), shipboard1);
    }

    @Test
    void test_smugglers_loadGoodsBlockResponse_trueResponse_resultGBIsNull_and_isTheLast() {
        shipboard1.placePiece(3, 4, new CargoHolds("", 3, 3, 3, 3, 2, true, ""));
        resolveVisitor.setActivePlayer(player1);
        smugglers.getFirstGoodsBlockInRemainingList();
        smugglers.getFirstGoodsBlockInRemainingList();
        smugglers.getFirstGoodsBlockInRemainingList();
        resolveVisitor.visit(smugglers, new LoadGoodsBlockResponse(player1Name, 7, 7, 2, true, ""));
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Goods block loaded." + TUI.RESET);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void test_smugglers_loadGoodsBlockResponse_trueResponse_resultGBIsNull_and_isNotTheLast() {
        shipboard1.placePiece(3, 4, new CargoHolds("", 3, 3, 3, 3, 2, true, ""));
        resolveVisitor.setActivePlayer(player1);
        smugglers.getFirstGoodsBlockInRemainingList();
        smugglers.getFirstGoodsBlockInRemainingList();
        GoodsBlock goodsBlock = smugglers.getGoodsBlocksList().getFirst();
        resolveVisitor.visit(smugglers, new LoadGoodsBlockResponse(player1Name, 7, 7, 2, true, ""));
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Goods block loaded." + TUI.RESET);
        verify(virtualView1).askToLoadGoodBlock(goodsBlock, player1.getShipboard());
    }

    @Test
    void test_smugglers_loadGoodsBlockResponse_trueResponse_resultGBIsGB() {
        shipboard1.placePiece(3, 4, new CargoHolds("", 3, 3, 3, 3, 2, false, ""));
        resolveVisitor.setActivePlayer(player1);
        smugglers.getFirstGoodsBlockInRemainingList();
        smugglers.getFirstGoodsBlockInRemainingList();
        resolveVisitor.visit(smugglers, new LoadGoodsBlockResponse(player1Name, 7, 7, 3, true, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot load goods block!" + TUI.RESET);
    }

    @Test
    void test_smugglers_loadGoodsBlockResponse_trueResponse_replace() {
        CargoHolds ch = new CargoHolds("", 3, 3, 3, 3, 2, true, "");
        ch.loadGoodsBlockAnyway(new GoodsBlock(2), 0);
        shipboard1.placePiece(3, 4, ch);
        resolveVisitor.setActivePlayer(player1);
        smugglers.getFirstGoodsBlockInRemainingList();
        smugglers.getFirstGoodsBlockInRemainingList();
        resolveVisitor.visit(smugglers, new LoadGoodsBlockResponse(player1Name, 7, 7, 1, true, ""));
        verify(virtualView1).showGenericMessage(TUI.GREEN_BG + "Goods block loaded to replace another." + TUI.RESET);
    }

    @Test
    void test_stardust_visit() {
        resolveVisitor.visit(mock(StarDust.class), mock(Message.class));
    }

    @Test
    void test_epidemic_visit() throws InsufficientAstronautsException {
        resolveVisitor.visit(mock(Epidemic.class), mock(Message.class));
    }

    @Test
    void test_meteorSwarm_ShowMyShipboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, new ShowMyShipboardRequest(player1Name, ""));
        verify(virtualView1).showGenericMessage("This is your ship:");
        verify(virtualView1).showShipboardResponse(shipboard1, player1.getTotCredits(), null);
    }

    @Test
    void test_meteorSwarm_DefaultCase(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, new LoginRequestMessage(player1Name, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void test_meteorSwarm_ShowPlayersShipboard(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, new ShowPlayersShipboard(player1Name, player2Name, ""));
        verify(virtualView1).showGenericMessage("This is the ship of " + player2Name);
        verify(virtualView1).showShipboardResponse(shipboard2, null, player2.getLastCredits());
    }

    @Test
    void test_meteorSwarm_ShowAnotherShipboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, new ShowAnotherShipboardRequest(player1Name, ""));
        List<String> players = new LinkedList<>();
        players.add(player2Name);
        verify(virtualView1).chooseShipboardToShowNotification(players);
    }

    @Test
    void test_meteorSwarm_ShowCurrentAdventureCardRequest_whenVirtualViewIsNotNull(){
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(meteorSwarm);
        resolveVisitor.visit(meteorSwarm, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(meteorSwarm);
    }

    @Test
    void test_meteorSwarm_ShowCurrentAdventureCardRequest_whenVirtualViewIsNull(){
        game.getFlightBoard().getPlayersWhoGaveUpList().add(player1);
        game.getFlightBoard().removePlayer(player1Name);
        controller.setCurrentAdventureCard(meteorSwarm);
        resolveVisitor.visit(meteorSwarm, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(meteorSwarm);
    }

    @Test
    void test_meteorSwarm_ShowFlightboardRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, new ShowFlightboardRequest(player1Name, ""));
        verify(virtualView1).showFlightboard(game.getFlightBoard());
    }

    @Test
    void test_meteorSwarm_GiveUpRequest(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, new GiveUpRequest(player1Name, true, ""));
        verify(virtualView1).showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");
        verify(virtualView2).showGenericMessage("\n\n" + TUI.YELLOW_BG + player1Name + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
        resolveVisitor.visit(meteorSwarm, new GiveUpRequest(player2Name, false, ""));
    }

    @Test
    void visit_meteorSwarm_throwDiceResponse_whenSenderIsNotTheActivePlayer() {
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(meteorSwarm, message);
    }

    @Test
    void visit_meteorSwarm_throwDiceResponse_whenNextPlayerIsNull_and_isNotLastHit() {
        List<Meteor> list = new ArrayList<>();
        Meteor cf1 = new Meteor(true, Coordinate.NORTH);
        Meteor cf2 = new Meteor(false, Coordinate.EAST);
        list.add(cf1);
        list.add(cf2);
        MeteorSwarm meteorSwarm = new MeteorSwarm("", list, "");
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView1).askToRollDice();
    }

    @Test
    void visit_meteorSwarm_throwDiceResponse_whenNextPlayerIsNull_and_isLastHit() {
        List<Meteor> list = new ArrayList<>();
        Meteor cf2 = new Meteor(false, Coordinate.EAST);
        list.add(cf2);
        MeteorSwarm meteorSwarm = new MeteorSwarm("", list, "");
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_meteorSwarm_throwDiceResponse_whenResIs1() {
        List<Meteor> list = new ArrayList<>();
        Meteor cf1 = new Meteor(true, Coordinate.NORTH);
        Meteor cf2 = new Meteor(false, Coordinate.EAST);
        list.add(cf1);
        list.add(cf2);
        MeteorSwarm meteorSwarm = new MeteorSwarm("", list, "");
        shipboard1.placePiece(2, 2, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 1, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 2, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 3, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 5, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 6, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 7, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView1).askToActivateDoubleCannon(shipboard1);
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), meteorSwarm);
    }

    @Test
    void visit_meteorSwarm_throwDiceResponse_whenResIs2() {
        List<Meteor> list = new ArrayList<>();
        Meteor cf1 = new Meteor(false, Coordinate.NORTH);
        Meteor cf2 = new Meteor(false, Coordinate.EAST);
        list.add(cf1);
        list.add(cf2);
        MeteorSwarm meteorSwarm = new MeteorSwarm("", list, "");
        shipboard1.placePiece(2, 2, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 1, new ShieldGenerator("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 2, new Piece("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 3, new Piece("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 4, new Piece("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 5, new Piece("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 6, new Piece("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 7, new Piece("", 3, 3, 3, 3, ""));
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView1).askToActivateShield(shipboard1);
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), meteorSwarm);
    }

    @Test
    void test_meteorSwarm_DoubleCannonActivationResponse_whenSenderIsNotTheActivePlayer() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, new DoubleCannonActivationResponse(player2Name, true, ""));
    }

    @Test
    void test_meteorSwarm_DoubleCannonActivationResponse_whenResponseIsYes() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, new DoubleCannonActivationResponse(player1Name, true, ""));
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), meteorSwarm);
    }

    @Test
    void test_meteorSwarm_DoubleCannonActivationResponse_whenResponseIsNo_and_nextPlayerIsNull_andIsLastHit() {
        meteorSwarm.incrementIndexOfMeteorList();
        meteorSwarm.incrementIndexOfMeteorList();
        meteorSwarm.incrementIndexOfMeteorList();
        meteorSwarm.incrementIndexOfMeteorList();
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(meteorSwarm, new DoubleCannonActivationResponse(player2Name, false, ""));
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void test_meteorSwarm_DoubleCannonActivationResponse_whenResponseIsNo_and_nextPlayerIsNull_andIsNotLastHit() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, new DoubleCannonActivationResponse(player1Name, false, ""));
        verify(virtualView1).askToRollDice();
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), meteorSwarm);
    }

    @Test
    void test_meteorSwarm_DoubleCannonActivationResponse_whenResponseIsNo_and_resIs1() {
        meteorSwarm.setDiceResult(4);
        resolveVisitor.setActivePlayer(player1);
        shipboard2.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 5, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.visit(meteorSwarm, new DoubleCannonActivationResponse(player1Name, false, ""));
        verify(virtualView2).askToActivateDoubleCannon(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), meteorSwarm);
    }

    @Test
    void test_meteorSwarm_DoubleCannonActivationResponse_whenResponseIsNo_and_resIs2() {
        meteorSwarm.incrementIndexOfMeteorList();
        meteorSwarm.setDiceResult(4);
        resolveVisitor.setActivePlayer(player1);
        shipboard2.placePiece(3, 4, new ShieldGenerator("", 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 5, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.visit(meteorSwarm, new DoubleCannonActivationResponse(player1Name, false, ""));
        verify(virtualView2).askToActivateShield(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), meteorSwarm);
    }

    @Test
    void visit_meteorSwarm_coordinatesBatteryComponentRemovalResponse_whenSenderIsNotTheActivePlayer() {
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(meteorSwarm, message);
    }

    @Test
    void visit_meteorSwarm_coordinatesBatteryComponentRemovalResponse_whenCoordinatesAreOutOfBounds() {
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void visit_meteorSwarm_coordinatesBatteryComponentRemovalResponse_whenCannotRemoveBatteries() {
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void visit_meteorSwarm_coordinatesBatteryComponentRemovalResponse_whenNextPlayerIsNull_but_IsNotLastHit() {
        List<Meteor> list = new ArrayList<>();
        Meteor cf1 = new Meteor(false, Coordinate.NORTH);
        Meteor cf2 = new Meteor(false, Coordinate.EAST);
        list.add(cf1);
        list.add(cf2);
        MeteorSwarm meteorSwarm = new MeteorSwarm("", list, "");
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView1).askToRollDice();
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), meteorSwarm);
    }

    @Test
    void visit_meteorSwarm_coordinatesBatteryComponentRemovalResponse_whenNextPlayerIsNull_but_IsLastHit() {
        List<Meteor> list = new ArrayList<>();
        Meteor cf1 = new Meteor(false, Coordinate.NORTH);
        list.add(cf1);
        MeteorSwarm meteorSwarm = new MeteorSwarm("", list, "");
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_meteorSwarm_coordinatesBatteryComponentRemovalResponse_whenResIs1() {
        List<Meteor> list = new ArrayList<>();
        Meteor cf1 = new Meteor(true, Coordinate.NORTH);
        list.add(cf1);
        MeteorSwarm meteorSwarm = new MeteorSwarm("", list, "");
        meteorSwarm.setDiceResult(3);
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        shipboard2.placePiece(2, 2, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 1, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 2, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 3, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 5, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 6, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 7, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView2).askToActivateDoubleCannon(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), meteorSwarm);
    }

    @Test
    void visit_meteorSwarm_coordinatesBatteryComponentRemovalResponse_whenResIs2() {
        List<Meteor> list = new ArrayList<>();
        Meteor cf1 = new Meteor(false, Coordinate.NORTH);
        list.add(cf1);
        MeteorSwarm meteorSwarm = new MeteorSwarm("", list, "");
        meteorSwarm.setDiceResult(3);
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        CoordinatesBatteryComponentRemovalResponse message = new CoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        shipboard2.placePiece(2, 2, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 1, new ShieldGenerator("", 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 2, new Piece("", 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 3, new Piece("", 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 4, new Piece("", 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 5, new Piece("", 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 6, new Piece("", 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 7, new Piece("", 3, 3, 3, 3, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView2).askToActivateShield(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), meteorSwarm);
    }

    @Test
    void visit_meteorSwarm_shieldActivationResponse_whenSenderIsNotTheActivePlayer() {
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, false, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(meteorSwarm, message);
    }

    @Test
    void visit_meteorSwarm_shieldActivationResponse_whenResponseIsYes() {
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView1).askCoordinatesBatteryComponentRemoval(player1.getShipboard());
    }

    @Test
    void visit_meteorSwarm_shieldActivationResponse_whenResponseIsNo_and_nextPlayerIsNull_and_isLastHit() {
        List<Meteor> list = new ArrayList<>();
        Meteor cf1 = new Meteor(false, Coordinate.NORTH);
        list.add(cf1);
        MeteorSwarm meteorSwarm = new MeteorSwarm("", list, "");
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, false, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_meteorSwarm_shieldActivationResponse_whenResponseIsNo_and_nextPlayerIsNull_and_isNotLastHit() {
        List<Meteor> list = new ArrayList<>();
        Meteor cf1 = new Meteor(false, Coordinate.NORTH);
        Meteor cf2 = new Meteor(false, Coordinate.NORTH);
        list.add(cf1);
        list.add(cf2);
        MeteorSwarm meteorSwarm = new MeteorSwarm("", list, "");
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, false, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView1).askToRollDice();
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), meteorSwarm);
    }

    @Test
    void visit_meteorSwarm_shieldActivationResponse_whenResponseIsNo_and_ResIs1() {
        List<Meteor> list = new ArrayList<>();
        Meteor cf1 = new Meteor(true, Coordinate.NORTH);
        list.add(cf1);
        MeteorSwarm meteorSwarm = new MeteorSwarm("", list, "");
        meteorSwarm.setDiceResult(3);
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, false, "");
        shipboard2.placePiece(2, 2, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 1, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 2, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 3, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 5, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 6, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 7, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView2).askToActivateDoubleCannon(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), meteorSwarm);
    }

    @Test
    void visit_meteorSwarm_shieldActivationResponse_whenResponseIsNo_and_ResIs2() {
        List<Meteor> list = new ArrayList<>();
        Meteor cf1 = new Meteor(false, Coordinate.NORTH);
        list.add(cf1);
        MeteorSwarm meteorSwarm = new MeteorSwarm("", list, "");
        meteorSwarm.setDiceResult(3);
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, false, "");
        shipboard2.placePiece(2, 2, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 1, new ShieldGenerator("", 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 2, new Piece("", 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 3, new Piece("", 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 4, new Piece("", 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 5, new Piece("", 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 6, new Piece("", 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 7, new Piece("", 3, 3, 3, 3, ""));
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(meteorSwarm, message);
        verify(virtualView2).askToActivateShield(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), meteorSwarm);
    }

    @Test
    void test_combatZone1_ShowMyShipboardRequest() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, new ShowMyShipboardRequest(player1Name, ""));
        verify(virtualView1).showGenericMessage("This is your ship:");
        verify(virtualView1).showShipboardResponse(shipboard1, player1.getTotCredits(), null);
    }

    @Test
    void test_combatZone1_DefaultCase() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, new LoginRequestMessage(player1Name, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void test_combatZone1_ShowPlayersShipboard() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, new ShowPlayersShipboard(player1Name, player2Name, ""));
        verify(virtualView1).showGenericMessage("This is the ship of " + player2Name);
        verify(virtualView1).showShipboardResponse(shipboard2, null, player2.getLastCredits());
    }

    @Test
    void test_combatZone1_ShowAnotherShipboardRequest() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, new ShowAnotherShipboardRequest(player1Name, ""));
        List<String> players = new LinkedList<>();
        players.add(player2Name);
        verify(virtualView1).chooseShipboardToShowNotification(players);
    }

    @Test
    void test_combatZone1_ShowCurrentAdventureCardRequest_whenVirtualViewIsNotNull() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(combatZone1);
        resolveVisitor.visit(combatZone1, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(combatZone1);
    }

    @Test
    void test_combatZone1_ShowCurrentAdventureCardRequest_whenVirtualViewIsNull() throws InsufficientAstronautsException {
        game.getFlightBoard().getPlayersWhoGaveUpList().add(player1);
        game.getFlightBoard().removePlayer(player1Name);
        controller.setCurrentAdventureCard(combatZone1);
        resolveVisitor.visit(combatZone1, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(combatZone1);
    }

    @Test
    void test_combatZone1_ShowFlightboardRequest() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, new ShowFlightboardRequest(player1Name, ""));
        verify(virtualView1).showFlightboard(game.getFlightBoard());
    }

    @Test
    void test_combatZone1_GiveUpRequest() throws InsufficientAstronautsException {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, new GiveUpRequest(player1Name, true, ""));
        verify(virtualView1).showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");
        verify(virtualView2).showGenericMessage("\n\n" + TUI.YELLOW_BG + player1Name + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
        resolveVisitor.visit(combatZone1, new GiveUpRequest(player2Name, false, ""));
    }

    @Test
    void visit_combatZone1_numDoubleEnginesActivationResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        NumDoubleEnginesActivationResponse message = new NumDoubleEnginesActivationResponse(player1Name, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone1, message);
    }

    @Test
    void visit_combatZone1_numDoubleEnginesActivationResponse_whenCannotActivateSuchNumOfDoubleEngines() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.setActivePlayer(player1);
        combatZone1.initializeCombatZonePlayerList(game);
        resolveVisitor.visit(combatZone1, new NumDoubleEnginesActivationResponse(player1Name, 1, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double engines!" + TUI.RESET);
        verify(virtualView1).askNumDoubleEnginesActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_numDoubleEnginesActivationResponse_whenIsPossibleToActivateSuchNumOfDoubleEngines() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        resolveVisitor.setActivePlayer(player1);
        combatZone1.initializeCombatZonePlayerList(game);
        resolveVisitor.visit(combatZone1, new NumDoubleEnginesActivationResponse(player1Name, 1, ""));
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_numDoubleEnginesActivationResponse_whenIsPossibleToActivateSuchNumOfDoubleEngines_and_crewMemberIsMoreThanRequired() throws InsufficientAstronautsException {
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins c2 = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins c3 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        c2.setCabinWithAstronauts();
        c3.setCabinWithAstronauts();
        shipboard2.placePiece(3, 2, c1);
        shipboard2.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 5, c2);
        shipboard2.placePiece(2, 4, c3);
        Engine e1 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e2 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e3 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e4 = new Engine("", 3, 3, 3, 3, 1, "");
        shipboard1.placePiece(3, 2, e1);
        shipboard1.placePiece(3, 3, e2);
        shipboard1.placePiece(3, 4, e3);
        shipboard1.placePiece(3, 5, e4);
        resolveVisitor.setActivePlayer(player2);
        combatZone1.initializeCombatZonePlayerList(game);
        combatZone1.getCombatZonePlayer(player1).setNumDoubleEnginesToActivate(0);
        resolveVisitor.visit(combatZone1, new NumDoubleEnginesActivationResponse(player2Name, 0, ""));
        verify(virtualView2).askCoordinatesCrewRemoval(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), combatZone1);
    }

    @Test
    void visit_combatZone1_numDoubleEnginesActivationResponse_whenIsPossibleToActivateSuchNumOfDoubleEngines_and_crewMemberIsLessThanRequired() throws InsufficientAstronautsException {
        shipboard2.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        Engine e1 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e2 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e3 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e4 = new Engine("", 3, 3, 3, 3, 1, "");
        shipboard1.placePiece(3, 2, e1);
        shipboard1.placePiece(3, 3, e2);
        shipboard1.placePiece(3, 4, e3);
        shipboard1.placePiece(3, 5, e4);
        resolveVisitor.setActivePlayer(player2);
        combatZone1.initializeCombatZonePlayerList(game);
        combatZone1.getCombatZonePlayer(player1).setNumDoubleEnginesToActivate(0);
        resolveVisitor.visit(combatZone1, new NumDoubleEnginesActivationResponse(player2Name, 0, ""));
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "All you crew have been removed!" + TUI.RESET);
        verify(virtualView1).askNumDoubleCannonsActivation(player1.getShipboard());
        verify(virtualView2).resolvingCardPhaseNotification(player1.getName(), combatZone1);
    }

    @Test
    void visit_combatZone1_numDoubleEnginesActivationResponse_whenNumOfDoubleEnginesIs0_and_thereAreSingleEngines_and_nextPlayerIsNotNull() throws InsufficientAstronautsException {
        game.initializeGame();
        shipboard1.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 5, new Engine("", 3, 3, 3, 3, 1, ""));
        shipboard1.placePiece(3, 6, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 6, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        combatZone1.initializeCombatZonePlayerList(game);
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, new NumDoubleEnginesActivationResponse(player1Name, 0, ""));
        verify(virtualView2).askNumDoubleEnginesActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), combatZone1);
    }

    @Test
    void visit_combatZone1_numDoubleCannonsActivationResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        NumDoubleCannonsActivationResponse message = new NumDoubleCannonsActivationResponse(player1Name, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone1, message);
    }

    @Test
    void visit_combatZone1_numDoubleCannonsActivationResponse_whenCannotActivateSuchNumOfDC() throws InsufficientAstronautsException {
        NumDoubleCannonsActivationResponse message = new NumDoubleCannonsActivationResponse(player1Name, 3, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone1.initializeCombatZonePlayerList(game);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double cannons!" + TUI.RESET);
        verify(virtualView1).askNumDoubleCannonsActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_numDoubleCannonsActivationResponse_whenNumDCIsMoreThan0() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 3, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        NumDoubleCannonsActivationResponse message = new NumDoubleCannonsActivationResponse(player1Name, 1, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone1.initializeCombatZonePlayerList(game);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_numDoubleCannonsActivationResponse_whenNumDCIs0_and_nextPlayerIsNotNull() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 3, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        NumDoubleCannonsActivationResponse message = new NumDoubleCannonsActivationResponse(player1Name, 0, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone1.initializeCombatZonePlayerList(game);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), combatZone1);
    }

    @Test
    void visit_combatZone1_numDoubleCannonsActivationResponse_whenNumDCIs0_and_nextPlayerIsNull() throws InsufficientAstronautsException {
        shipboard2.placePiece(3, 3, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        NumDoubleCannonsActivationResponse message = new NumDoubleCannonsActivationResponse(player2Name, 0, "");
        resolveVisitor.setActivePlayer(player2);
        combatZone1.initializeCombatZonePlayerList(game);
        combatZone1.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(0);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship is the one with the least fire power, so you'll be hit by cannon fires!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + player1.getName() + "'s ship is the one with the least fire power, so he'll be hit by cannon fires!" + TUI.RESET);
    }



    @Test
    void visit_combatZone1_coordinatesDoubleCannonActivationResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 3, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone1, message);
    }

    @Test
    void visit_combatZone1_coordinatesDoubleCannonActivationResponse_whenIsPossibleToActivateDC_but_remainingNumIsMoreThan0() throws InsufficientAstronautsException {
        combatZone1.initializeCombatZonePlayerList(game);
        combatZone1.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(2);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_coordinatesDoubleCannonActivationResponse_whenIsPossibleToActivateDC_and_remainingNumIs0() throws InsufficientAstronautsException {
        combatZone1.initializeCombatZonePlayerList(game);
        combatZone1.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(1);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_coordinatesDoubleCannonActivationResponse_whenIsNotPossibleToActivateDC_but_coordinatesAreInBonds() throws InsufficientAstronautsException {
        combatZone1.initializeCombatZonePlayerList(game);
        combatZone1.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(2);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot activate double cannon!" + TUI.RESET + "\n" + TUI.RED_BG + "Remember that you must choose different double cannons to activate." + TUI.RESET);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_coordinatesDoubleCannonActivationResponse_whenIsNotPossibleToActivateDC_and_coordinatesAreOutOfBonds() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 1, 6, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_doubleCannonCoordinatesBatteryComponentRemovalResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        DoubleCannonCoordinatesBatteryComponentRemovalResponse message = new DoubleCannonCoordinatesBatteryComponentRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone1, message);
    }

    @Test
    void visit_combatZone1_doubleCannonCoordinatesBatteryComponentRemovalResponse_whenCannotRemoveBattery() throws InsufficientAstronautsException {
        DoubleCannonCoordinatesBatteryComponentRemovalResponse message = new DoubleCannonCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries from here!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_doubleCannonCoordinatesBatteryComponentRemovalResponse_whenCoordinatesAreOutOfBounds() throws InsufficientAstronautsException {
        DoubleCannonCoordinatesBatteryComponentRemovalResponse message = new DoubleCannonCoordinatesBatteryComponentRemovalResponse(player1Name, 1, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_doubleCannonCoordinatesBatteryComponentRemovalResponse_whenNumDCRemainingIsMoreThan0() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        DoubleCannonCoordinatesBatteryComponentRemovalResponse message = new DoubleCannonCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone1.initializeCombatZonePlayerList(game);
        combatZone1.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(2);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_doubleCannonCoordinatesBatteryComponentRemovalResponse_whenNumDCRemainingIs0_and_nextPlayerIsNotNull() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        DoubleCannonCoordinatesBatteryComponentRemovalResponse message = new DoubleCannonCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone1.initializeCombatZonePlayerList(game);
        combatZone1.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), combatZone1);
    }

    @Test
    void visit_combatZone1_doubleCannonCoordinatesBatteryComponentRemovalResponse_whenNumDCRemainingIs0_and_nextPlayerIsNull() throws InsufficientAstronautsException {
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        DoubleCannonCoordinatesBatteryComponentRemovalResponse message = new DoubleCannonCoordinatesBatteryComponentRemovalResponse(player2Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player2);
        combatZone1.initializeCombatZonePlayerList(game);
        combatZone1.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(1);
        combatZone1.getCombatZonePlayer(player2).setNumDoubleCannonsToActivate(1);
        resolveVisitor.visit(combatZone1, message);
    }

    @Test
    void visit_combatZone1_doubleEnginesCoordinatesBatteryComponentRemovalResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        DoubleEnginesCoordinatesBatteryComponentRemovalResponse message = new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone1, message);
    }

    @Test
    void visit_combatZone1_doubleEnginesCoordinatesBatteryComponentRemovalResponse_whenCannotRemoveBattery() throws InsufficientAstronautsException {
        DoubleEnginesCoordinatesBatteryComponentRemovalResponse message = new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries from here!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_doubleEnginesCoordinatesBatteryComponentRemovalResponse_whenCoordinatesAreOutOfBounds() throws InsufficientAstronautsException {
        DoubleEnginesCoordinatesBatteryComponentRemovalResponse message = new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(player1Name, 1, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_doubleEnginesCoordinatesBatteryComponentRemovalResponse_whenNumDERemainingIsMoreThan0() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        DoubleEnginesCoordinatesBatteryComponentRemovalResponse message = new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone1.initializeCombatZonePlayerList(game);
        combatZone1.getCombatZonePlayer(player1).setNumDoubleEnginesToActivate(2);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_doubleEnginesCoordinatesBatteryComponentRemovalResponse_whenNumDERemainingIs0_and_nextPlayerIsNotNull() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        DoubleEnginesCoordinatesBatteryComponentRemovalResponse message = new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone1.initializeCombatZonePlayerList(game);
        combatZone1.getCombatZonePlayer(player1).setNumDoubleEnginesToActivate(1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView2).askNumDoubleEnginesActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), combatZone1);
    }

    @Test
    void visit_combatZone1_doubleEnginesCoordinatesBatteryComponentRemovalResponse_whenNumDERemainingIs0_and_nextPlayerIsNull() throws InsufficientAstronautsException {
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        DoubleEnginesCoordinatesBatteryComponentRemovalResponse message = new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(player2Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player2);
        combatZone1.initializeCombatZonePlayerList(game);
        combatZone1.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(1);
        combatZone1.getCombatZonePlayer(player2).setNumDoubleCannonsToActivate(1);
        resolveVisitor.visit(combatZone1, message);
    }

    @Test
    void visit_combatZone1_doubleEnginesCoordinatesBatteryComponentRemovalResponse_whenNumDERemainingIs0_and_nextPlayerIsNull_and_crewNumIsMoreThanRequired() throws InsufficientAstronautsException {
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins c2 = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins c3 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        c2.setCabinWithAstronauts();
        c3.setCabinWithAstronauts();
        shipboard1.placePiece(3, 2, c1);
        shipboard1.placePiece(3, 3, c2);
        shipboard1.placePiece(3, 4, c3);
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        DoubleEnginesCoordinatesBatteryComponentRemovalResponse message = new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(player2Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player2);
        combatZone1.initializeCombatZonePlayerList(game);
        combatZone1.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(1);
        combatZone1.getCombatZonePlayer(player2).setNumDoubleCannonsToActivate(1);
        resolveVisitor.visit(combatZone1, message);
    }

    @Test
    void visit_combatZone1_coordinatesCrewRemovalResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone1, message);
    }

    @Test
    void visit_combatZone1_coordinatesCrewRemovalResponse_whenCoordinatesAreOutOfBounds() throws InsufficientAstronautsException {
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates!" + TUI.RESET);
        verify(virtualView1).askCoordinatesCrewRemoval(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_coordinatesCrewRemovalResponse_whenCannotRemoveCrew() throws InsufficientAstronautsException {
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove crew members!" + TUI.RESET);
        verify(virtualView1).askCoordinatesCrewRemoval(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_coordinatesCrewRemovalResponse_whenCrewStillToLoseIsMoreThan0() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).askCoordinatesCrewRemoval(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_coordinatesCrewRemovalResponse_whenCrewStillToLoseIs0() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        CoordinatesCrewRemovalResponse message = new CoordinatesCrewRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone1.decrementCrewStillToLose();
        combatZone1.decrementCrewStillToLose();
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).askNumDoubleCannonsActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_throwDiceResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone1, message);
    }

    @Test
    void visit_combatZone1_throwDiceResponse_whenCannonFireIsBig_and_isNotLastHit() throws InsufficientAstronautsException {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(true, Coordinate.NORTH);
        CannonFire cf2 = new CannonFire(false, Coordinate.EAST);
        list.add(cf1);
        list.add(cf2);
        CombatZone1 combatZone1 = new CombatZone1("", 1, 1, list, "");
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).askToRollDice();
    }

    @Test
    void visit_combatZone1_throwDiceResponse_whenCannonFireIsBig_and_isLastHit() throws InsufficientAstronautsException {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(true, Coordinate.EAST);
        list.add(cf1);
        CombatZone1 combatZone1 = new CombatZone1("", 1, 1, list, "");
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_combatZone1_throwDiceResponse_whenCannonFireIsNotBig_and_playerHasShield() throws InsufficientAstronautsException {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.SOUTH);
        list.add(cf1);
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        ShieldGenerator shield = new ShieldGenerator("", 3, 3, 3, 3, "");
        shield.turnLeft();
        shield.turnLeft();
        shipboard1.placePiece(3, 4, shield);
        CombatZone1 combatZone1 = new CombatZone1("", 1, 1, list, "");
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).askToActivateShield(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_throwDiceResponse_whenCannonFireIsNotBig_and_playerDoesNotHaveShield_and_isLastHit() throws InsufficientAstronautsException {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.WEST);
        list.add(cf1);
        CombatZone1 combatZone1 = new CombatZone1("", 1, 1, list, "");
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_combatZone1_throwDiceResponse_whenCannonFireIsNotBig_and_playerDoesNotHaveShield_and_isNotLastHit() throws InsufficientAstronautsException {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.WEST);
        CannonFire cf2 = new CannonFire(false, Coordinate.EAST);
        list.add(cf1);
        list.add(cf2);
        CombatZone1 combatZone1 = new CombatZone1("", 1, 1, list, "");
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).askToRollDice();
    }

    @Test
    void visit_combatZone1_shieldActivationResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone1, message);
    }

    @Test
    void visit_combatZone1_shieldActivationResponse_whenResponseIsYes() throws InsufficientAstronautsException {
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForShieldActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_shieldActivationResponse_whenResponseIsNo_and_isLastHit() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 3, new ShieldGenerator("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, false, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone1.incrementFireIndex();
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_combatZone1_shieldActivationResponse_whenResponseIsNo_and_isNotLastHit() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 3, new ShieldGenerator("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, false, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).askToRollDice();
    }

    @Test
    void visit_combatZone1_shieldCoordinatesBatteryComponentRemovalResponse_whenSenderIsNotTheActivePlayer() throws InsufficientAstronautsException {
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone1, message);
    }

    @Test
    void visit_combatZone1_shieldCoordinatesBatteryComponentRemovalResponse_whenCoordinatesAreOutOfBounds() throws InsufficientAstronautsException {
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForShieldActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_shieldCoordinatesBatteryComponentRemovalResponse_whenCannotRemoveBattery() throws InsufficientAstronautsException {
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries from here!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForShieldActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone1_shieldCoordinatesBatteryComponentRemovalResponse_whenIsNotLastHit() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).askToRollDice();
    }

    @Test
    void visit_combatZone1_shieldCoordinatesBatteryComponentRemovalResponse_whenIsLastHit() throws InsufficientAstronautsException {
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone1.incrementFireIndex();
        resolveVisitor.visit(combatZone1, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void test_combatZone2_ShowMyShipboardRequest() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, new ShowMyShipboardRequest(player1Name, ""));
        verify(virtualView1).showGenericMessage("This is your ship:");
        verify(virtualView1).showShipboardResponse(shipboard1, player1.getTotCredits(), null);
    }

    @Test
    void test_combatZone2_DefaultCase(){
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, new LoginRequestMessage(player1Name, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! The server does not recognize this type of message for this phase of the game!" + TUI.RESET);
    }

    @Test
    void test_combatZone2_ShowPlayersShipboard() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, new ShowPlayersShipboard(player1Name, player2Name, ""));
        verify(virtualView1).showGenericMessage("This is the ship of " + player2Name);
        verify(virtualView1).showShipboardResponse(shipboard2, null, player2.getLastCredits());
    }

    @Test
    void test_combatZone2_ShowAnotherShipboardRequest() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, new ShowAnotherShipboardRequest(player1Name, ""));
        List<String> players = new LinkedList<>();
        players.add(player2Name);
        verify(virtualView1).chooseShipboardToShowNotification(players);
    }

    @Test
    void test_combatZone2_ShowCurrentAdventureCardRequest_whenVirtualViewIsNotNull() {
        resolveVisitor.setActivePlayer(player1);
        controller.setCurrentAdventureCard(combatZone2);
        resolveVisitor.visit(combatZone2, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(combatZone2);
    }

    @Test
    void test_combatZone2_ShowCurrentAdventureCardRequest_whenVirtualViewIsNull() {
        game.getFlightBoard().getPlayersWhoGaveUpList().add(player1);
        game.getFlightBoard().removePlayer(player1Name);
        controller.setCurrentAdventureCard(combatZone2);
        resolveVisitor.visit(combatZone2, new ShowCurrentAdventureCardRequest(player1Name, ""));
        verify(virtualView1).showAdventureCard(combatZone2);
    }

    @Test
    void test_combatZone2_ShowFlightboardRequest() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, new ShowFlightboardRequest(player1Name, ""));
        verify(virtualView1).showFlightboard(game.getFlightBoard());
    }

    @Test
    void test_combatZone2_GiveUpRequest() {
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, new GiveUpRequest(player1Name, true, ""));
        verify(virtualView1).showGenericMessage("\n\n" + TUI.YELLOW_BG + "You have decided to give up the flight after resolving the adventure card" + TUI.RESET + "\n\n");
        verify(virtualView2).showGenericMessage("\n\n" + TUI.YELLOW_BG + player1Name + " has decided to give up after resolving the adventure card!" + TUI.RESET + "\n\n");
        resolveVisitor.visit(combatZone2, new GiveUpRequest(player2Name, false, ""));
    }

    @Test
    void visit_combatZone2_numDoubleCannonsActivationResponse_whenSenderIsNotTheActivePlayer() {
        NumDoubleCannonsActivationResponse message = new NumDoubleCannonsActivationResponse(player1Name, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone2, message);
    }

    @Test
    void visit_combatZone2_numDoubleCannonsActivationResponse_whenCannotActivateSuchNumOfDC() {
        NumDoubleCannonsActivationResponse message = new NumDoubleCannonsActivationResponse(player1Name, 3, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone2.initializeCombatZonePlayerList(game);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double cannons!" + TUI.RESET);
        verify(virtualView1).askNumDoubleCannonsActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_numDoubleCannonsActivationResponse_whenNumDCIsMoreThan0() {
        shipboard1.placePiece(3, 3, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        NumDoubleCannonsActivationResponse message = new NumDoubleCannonsActivationResponse(player1Name, 1, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone2.initializeCombatZonePlayerList(game);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_numDoubleCannonsActivationResponse_whenNumDCIs0_and_nextPlayerIsNotNull() {
        shipboard1.placePiece(3, 3, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        NumDoubleCannonsActivationResponse message = new NumDoubleCannonsActivationResponse(player1Name, 0, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone2.initializeCombatZonePlayerList(game);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), combatZone2);
    }

    @Test
    void visit_combatZone2_numDoubleCannonsActivationResponse_whenNumDCIs0_and_nextPlayerIsNull() {
        shipboard2.placePiece(3, 3, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        NumDoubleCannonsActivationResponse message = new NumDoubleCannonsActivationResponse(player2Name, 0, "");
        resolveVisitor.setActivePlayer(player2);
        combatZone2.initializeCombatZonePlayerList(game);
        combatZone2.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(0);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship is the one with the least fire power, so you lose 4 flight days!" + TUI.RESET);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + player1.getName() + "'s ship is the one with the least fire power, so he loses 4 flight days!" + TUI.RESET);
    }

    @Test
    void visit_combatZone2_coordinatesDoubleCannonActivationResponse_whenSenderIsNotTheActivePlayer() {
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 3, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone2, message);
    }

    @Test
    void visit_combatZone2_coordinatesDoubleCannonActivationResponse_whenIsPossibleToActivateDC_but_remainingNumIsMoreThan0() {
        combatZone2.initializeCombatZonePlayerList(game);
        combatZone2.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(2);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_coordinatesDoubleCannonActivationResponse_whenIsPossibleToActivateDC_and_remainingNumIs0() {
        combatZone2.initializeCombatZonePlayerList(game);
        combatZone2.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(1);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_coordinatesDoubleCannonActivationResponse_whenIsNotPossibleToActivateDC_but_coordinatesAreInBonds() {
        combatZone2.initializeCombatZonePlayerList(game);
        combatZone2.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(2);
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 7, 6, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot activate double cannon!" + TUI.RESET + "\n" + TUI.RED_BG + "Remember that you must choose different double cannons to activate." + TUI.RESET);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_coordinatesDoubleCannonActivationResponse_whenIsNotPossibleToActivateDC_and_coordinatesAreOutOfBonds() {
        shipboard1.placePiece(3, 4, new DoubleCannon("", 3, 3, 3, 3, 2, ""));
        CoordinatesDoubleCannonActivationResponse message = new CoordinatesDoubleCannonActivationResponse(player1Name, 1, 6, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesDoubleCannonActivation(player1.getShipboard());
    }


    @Test
    void visit_combatZone2_doubleCannonCoordinatesBatteryComponentRemovalResponse_whenSenderIsNotTheActivePlayer() {
        DoubleCannonCoordinatesBatteryComponentRemovalResponse message = new DoubleCannonCoordinatesBatteryComponentRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone2, message);
    }

    @Test
    void visit_combatZone2_doubleCannonCoordinatesBatteryComponentRemovalResponse_whenCannotRemoveBattery() {
        DoubleCannonCoordinatesBatteryComponentRemovalResponse message = new DoubleCannonCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries from here!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_doubleCannonCoordinatesBatteryComponentRemovalResponse_whenCoordinatesAreOutOfBounds() {
        DoubleCannonCoordinatesBatteryComponentRemovalResponse message = new DoubleCannonCoordinatesBatteryComponentRemovalResponse(player1Name, 1, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_doubleCannonCoordinatesBatteryComponentRemovalResponse_whenNumDCRemainingIsMoreThan0() {
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        DoubleCannonCoordinatesBatteryComponentRemovalResponse message = new DoubleCannonCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone2.initializeCombatZonePlayerList(game);
        combatZone2.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(2);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleCannonActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_doubleCannonCoordinatesBatteryComponentRemovalResponse_whenNumDCRemainingIs0_and_nextPlayerIsNotNull() {
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        DoubleCannonCoordinatesBatteryComponentRemovalResponse message = new DoubleCannonCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone2.initializeCombatZonePlayerList(game);
        combatZone2.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView2).askNumDoubleCannonsActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), combatZone2);
    }

    @Test
    void visit_combatZone2_doubleCannonCoordinatesBatteryComponentRemovalResponse_whenNumDCRemainingIs0_and_nextPlayerIsNull() {
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        DoubleCannonCoordinatesBatteryComponentRemovalResponse message = new DoubleCannonCoordinatesBatteryComponentRemovalResponse(player2Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player2);
        combatZone2.initializeCombatZonePlayerList(game);
        combatZone2.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(1);
        combatZone2.getCombatZonePlayer(player2).setNumDoubleCannonsToActivate(1);
        resolveVisitor.visit(combatZone2, message);
    }

    @Test
    void visit_combatZone2_numDoubleEnginesActivationResponse_whenSenderIsNotTheActivePlayer() {
        NumDoubleEnginesActivationResponse message = new NumDoubleEnginesActivationResponse(player1Name, 3, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone2, message);
    }

    @Test
    void visit_combatZone2_numDoubleEnginesActivationResponse_whenCannotActivateSuchNumOfDoubleEngines() {
        shipboard1.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        resolveVisitor.setActivePlayer(player1);
        combatZone2.initializeCombatZonePlayerList(game);
        resolveVisitor.visit(combatZone2, new NumDoubleEnginesActivationResponse(player1Name, 1, ""));
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! You don't have enough batteries or double engines!" + TUI.RESET);
        verify(virtualView1).askNumDoubleEnginesActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_numDoubleEnginesActivationResponse_whenIsPossibleToActivateSuchNumOfDoubleEngines() {
        shipboard1.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        resolveVisitor.setActivePlayer(player1);
        combatZone2.initializeCombatZonePlayerList(game);
        resolveVisitor.visit(combatZone2, new NumDoubleEnginesActivationResponse(player1Name, 1, ""));
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_numDoubleEnginesActivationResponse_whenIsPossibleToActivateSuchNumOfDoubleEngines_and_numGoodsBlocksIsMoreThanRequired() {
        CargoHolds c1 = new CargoHolds("", 3, 3, 3, 3, 2, true, "");
        CargoHolds c2 = new CargoHolds("", 3, 3, 3, 3, 2, true, "");
        CargoHolds c3 = new CargoHolds("", 3, 3, 3, 3, 2, true, "");
        c1.loadGoodsBlockAnyway(new GoodsBlock(3), 0);
        c1.loadGoodsBlockAnyway(new GoodsBlock(3), 1);
        c2.loadGoodsBlockAnyway(new GoodsBlock(3), 0);
        c2.loadGoodsBlockAnyway(new GoodsBlock(3), 1);
        c3.loadGoodsBlockAnyway(new GoodsBlock(3), 0);
        c3.loadGoodsBlockAnyway(new GoodsBlock(3), 1);
        shipboard2.placePiece(3, 2, c1);
        shipboard2.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard2.placePiece(3, 5, c2);
        shipboard2.placePiece(2, 4, c3);
        Engine e1 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e2 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e3 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e4 = new Engine("", 3, 3, 3, 3, 1, "");
        shipboard1.placePiece(3, 2, e1);
        shipboard1.placePiece(3, 3, e2);
        shipboard1.placePiece(3, 4, e3);
        shipboard1.placePiece(3, 5, e4);
        resolveVisitor.setActivePlayer(player2);
        combatZone2.initializeCombatZonePlayerList(game);
        combatZone2.getCombatZonePlayer(player1).setNumDoubleEnginesToActivate(0);
        resolveVisitor.visit(combatZone2, new NumDoubleEnginesActivationResponse(player2Name, 0, ""));
        verify(virtualView2).askCoordinatesToRemoveGoodBlock(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), combatZone2);
    }

    @Test
    void visit_combatZone2_numDoubleEnginesActivationResponse_whenIsPossibleToActivateSuchNumOfDoubleEngines_and_numGoodsBlocksIsLessThanRequired() {
        shipboard2.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        Engine e1 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e2 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e3 = new Engine("", 3, 3, 3, 3, 1, "");
        Engine e4 = new Engine("", 3, 3, 3, 3, 1, "");
        shipboard1.placePiece(3, 2, e1);
        shipboard1.placePiece(3, 3, e2);
        shipboard1.placePiece(3, 4, e3);
        shipboard1.placePiece(3, 5, e4);
        resolveVisitor.setActivePlayer(player2);
        combatZone2.initializeCombatZonePlayerList(game);
        combatZone2.getCombatZonePlayer(player1).setNumDoubleEnginesToActivate(0);
        resolveVisitor.visit(combatZone2, new NumDoubleEnginesActivationResponse(player2Name, 0, ""));
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "All you goods block have been removed!" + TUI.RESET);
    }

    @Test
    void visit_combatZone2_numDoubleEnginesActivationResponse_whenNumOfDoubleEnginesIs0_and_thereAreSingleEngines_and_nextPlayerIsNotNull() {
        game.initializeGame();
        shipboard1.placePiece(3, 3, new DoubleEngine("", 3, 3, 3, 3, 2, ""));
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 5, new Engine("", 3, 3, 3, 3, 1, ""));
        shipboard1.placePiece(3, 6, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        shipboard2.placePiece(3, 6, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        combatZone2.initializeCombatZonePlayerList(game);
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, new NumDoubleEnginesActivationResponse(player1Name, 0, ""));
        verify(virtualView2).askNumDoubleEnginesActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), combatZone2);
    }

    @Test
    void visit_combatZone2_doubleEnginesCoordinatesBatteryComponentRemovalResponse_whenSenderIsNotTheActivePlayer() {
        DoubleEnginesCoordinatesBatteryComponentRemovalResponse message = new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone2, message);
    }

    @Test
    void visit_combatZone2_doubleEnginesCoordinatesBatteryComponentRemovalResponse_whenCannotRemoveBattery() {
        DoubleEnginesCoordinatesBatteryComponentRemovalResponse message = new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries from here!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_doubleEnginesCoordinatesBatteryComponentRemovalResponse_whenCoordinatesAreOutOfBounds() {
        DoubleEnginesCoordinatesBatteryComponentRemovalResponse message = new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(player1Name, 1, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_doubleEnginesCoordinatesBatteryComponentRemovalResponse_whenNumDERemainingIsMoreThan0() {
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        DoubleEnginesCoordinatesBatteryComponentRemovalResponse message = new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone2.initializeCombatZonePlayerList(game);
        combatZone2.getCombatZonePlayer(player1).setNumDoubleEnginesToActivate(2);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForDoubleEngineActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_doubleEnginesCoordinatesBatteryComponentRemovalResponse_whenNumDERemainingIs0_and_nextPlayerIsNotNull() {
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        DoubleEnginesCoordinatesBatteryComponentRemovalResponse message = new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone2.initializeCombatZonePlayerList(game);
        combatZone2.getCombatZonePlayer(player1).setNumDoubleEnginesToActivate(1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView2).askNumDoubleEnginesActivation(player2.getShipboard());
        verify(virtualView1).resolvingCardPhaseNotification(player2.getName(), combatZone2);
    }

    @Test
    void visit_combatZone2_doubleEnginesCoordinatesBatteryComponentRemovalResponse_whenNumDERemainingIs0_and_nextPlayerIsNull() {
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        DoubleEnginesCoordinatesBatteryComponentRemovalResponse message = new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(player2Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player2);
        combatZone2.initializeCombatZonePlayerList(game);
        combatZone2.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(1);
        combatZone2.getCombatZonePlayer(player2).setNumDoubleCannonsToActivate(1);
        resolveVisitor.visit(combatZone2, message);
    }

    @Test
    void visit_combatZone2_doubleEnginesCoordinatesBatteryComponentRemovalResponse_whenNumDERemainingIs0_and_nextPlayerIsNull_and_crewNumIsMoreThanRequired() {
        Cabins c1 = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins c2 = new Cabins("", 3, 3, 3, 3, 2, "");
        Cabins c3 = new Cabins("", 3, 3, 3, 3, 2, "");
        c1.setCabinWithAstronauts();
        c2.setCabinWithAstronauts();
        c3.setCabinWithAstronauts();
        shipboard1.placePiece(3, 2, c1);
        shipboard1.placePiece(3, 3, c2);
        shipboard1.placePiece(3, 4, c3);
        shipboard2.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 2, ""));
        DoubleEnginesCoordinatesBatteryComponentRemovalResponse message = new DoubleEnginesCoordinatesBatteryComponentRemovalResponse(player2Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player2);
        combatZone2.initializeCombatZonePlayerList(game);
        combatZone2.getCombatZonePlayer(player1).setNumDoubleCannonsToActivate(1);
        combatZone2.getCombatZonePlayer(player2).setNumDoubleCannonsToActivate(1);
        resolveVisitor.visit(combatZone2, message);
    }

    @Test
    void visit_combatZone2_coordinatesGoodsBlockRemovalResponse_whenSenderIsNotTheActivePlayer() {
        CoordinatesGoodsBlockRemovalResponse message = new CoordinatesGoodsBlockRemovalResponse(player1Name, 1, 1, 1, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone2, message);
    }

    @Test
    void visit_combatZone2_coordinatesGoodsBlockRemovalResponse_whenCoordinatesAreOutOfBounds() {
        CoordinatesGoodsBlockRemovalResponse message = new CoordinatesGoodsBlockRemovalResponse(player1Name, 1, 1, 1, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesToRemoveGoodBlock(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_coordinatesGoodsBlockRemovalResponse_whenCannotRemoveCrew() {
        CoordinatesGoodsBlockRemovalResponse message = new CoordinatesGoodsBlockRemovalResponse(player1Name, 7, 7, 1, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove goods block!" + TUI.RESET);
        verify(virtualView1).askCoordinatesToRemoveGoodBlock(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_coordinatesGoodsBlockRemovalResponse_whenCrewStillToLoseIsMoreThan0() {
        CargoHolds ch = new CargoHolds("", 3, 3, 3, 3, 3, false, "");
        ch.loadGoodsBlockAnyway(new GoodsBlock(2), 0);
        ch.loadGoodsBlockAnyway(new GoodsBlock(2), 1);
        ch.loadGoodsBlockAnyway(new GoodsBlock(2), 2);
        shipboard1.placePiece(3, 5, ch);
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        CoordinatesGoodsBlockRemovalResponse message = new CoordinatesGoodsBlockRemovalResponse(player1Name, 7, 8, 1, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).askCoordinatesToRemoveGoodBlock(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_coordinatesGoodsBlockRemovalResponse_whenCrewStillToLoseIs0() {
        CargoHolds ch = new CargoHolds("", 3, 3, 3, 3, 3, false, "");
        ch.loadGoodsBlockAnyway(new GoodsBlock(2), 0);
        ch.loadGoodsBlockAnyway(new GoodsBlock(2), 1);
        ch.loadGoodsBlockAnyway(new GoodsBlock(2), 2);
        shipboard1.placePiece(3, 5, ch);
        shipboard1.placePiece(3, 4, new CentralHousingUnit("", 3, 3, 3, 3, 2, ""));
        CoordinatesGoodsBlockRemovalResponse message = new CoordinatesGoodsBlockRemovalResponse(player1Name, 7, 8, 1, "");
        combatZone2.initializeCombatZonePlayerList(game);
        resolveVisitor.setActivePlayer(player1);
        combatZone2.decrementGoodsBlockToRemove();
        combatZone2.decrementGoodsBlockToRemove();
        combatZone2.decrementGoodsBlockToRemove();
        combatZone2.decrementGoodsBlockToRemove();
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView2).showGenericMessage("\n" + TUI.YELLOW_BG + "Your ship is the one with the fewest crew members, so you'll be hit by cannon fires!" + TUI.RESET);
        verify(virtualView1).showGenericMessage("\n" + TUI.YELLOW_BG + player2.getName() + "'s ship is the one with the fewest crew members, so he'll be hit by cannon fires!" + TUI.RESET);
        verify(virtualView2).askToRollDice();
    }

    @Test
    void visit_combatZone2_throwDiceResponse_whenSenderIsNotTheActivePlayer() {
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone2, message);
    }

    @Test
    void visit_combatZone2_throwDiceResponse_whenCannonFireIsBig_and_isNotLastHit() {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(true, Coordinate.NORTH);
        CannonFire cf2 = new CannonFire(false, Coordinate.EAST);
        list.add(cf1);
        list.add(cf2);
        CombatZone2 combatZone2 = new CombatZone2("", 1, 1, list, "");
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).askToRollDice();
    }

    @Test
    void visit_combatZone2_throwDiceResponse_whenCannonFireIsBig_and_isLastHit() {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(true, Coordinate.EAST);
        list.add(cf1);
        CombatZone2 combatZone2 = new CombatZone2("", 1, 1, list, "");
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_combatZone2_throwDiceResponse_whenCannonFireIsNotBig_and_playerHasShield() {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.SOUTH);
        list.add(cf1);
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        ShieldGenerator shield = new ShieldGenerator("", 3, 3, 3, 3, "");
        shield.turnLeft();
        shield.turnLeft();
        shipboard1.placePiece(3, 4, shield);
        CombatZone2 combatZone2 = new CombatZone2("", 1, 1, list, "");
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).askToActivateShield(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_throwDiceResponse_whenCannonFireIsNotBig_and_playerDoesNotHaveShield_and_isLastHit() {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.WEST);
        list.add(cf1);
        CombatZone2 combatZone2 = new CombatZone2("", 1, 1, list, "");
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_combatZone2_throwDiceResponse_whenCannonFireIsNotBig_and_playerDoesNotHaveShield_and_isNotLastHit() {
        List<CannonFire> list = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.WEST);
        CannonFire cf2 = new CannonFire(false, Coordinate.EAST);
        list.add(cf1);
        list.add(cf2);
        CombatZone2 combatZone2 = new CombatZone2("", 1, 1, list, "");
        ThrowDiceResponse message = new ThrowDiceResponse(player1Name, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).askToRollDice();
    }

    @Test
    void visit_combatZone2_shieldActivationResponse_whenSenderIsNotTheActivePlayer() {
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone2, message);
    }

    @Test
    void visit_combatZone2_shieldActivationResponse_whenResponseIsYes() {
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, true, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForShieldActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_shieldActivationResponse_whenResponseIsNo_and_isLastHit() {
        shipboard1.placePiece(3, 3, new ShieldGenerator("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, false, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone2.incrementFireIndex();
        combatZone2.incrementFireIndex();
        combatZone2.incrementFireIndex();
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }

    @Test
    void visit_combatZone2_shieldActivationResponse_whenResponseIsNo_and_isNotLastHit() {
        shipboard1.placePiece(3, 3, new ShieldGenerator("", 3, 3, 3, 3, ""));
        shipboard1.placePiece(3, 3, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        ShieldActivationResponse message = new ShieldActivationResponse(player1Name, false, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).askToRollDice();
    }

    @Test
    void visit_combatZone2_shieldCoordinatesBatteryComponentRemovalResponse_whenSenderIsNotTheActivePlayer() {
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player2);
        resolveVisitor.visit(combatZone2, message);
    }

    @Test
    void visit_combatZone2_shieldCoordinatesBatteryComponentRemovalResponse_whenCoordinatesAreOutOfBounds() {
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 1, 1, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Invalid coordinates, try again!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForShieldActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_shieldCoordinatesBatteryComponentRemovalResponse_whenCannotRemoveBattery() {
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).showGenericMessage(TUI.RED_BG + "ERROR! Cannot remove batteries from here!" + TUI.RESET);
        verify(virtualView1).askCoordinatesBatteryComponentRemovalForShieldActivation(player1.getShipboard());
    }

    @Test
    void visit_combatZone2_shieldCoordinatesBatteryComponentRemovalResponse_whenIsNotLastHit() {
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).askToRollDice();
    }

    @Test
    void visit_combatZone2_shieldCoordinatesBatteryComponentRemovalResponse_whenIsLastHit() {
        shipboard1.placePiece(3, 4, new BatteryComponent("", 3, 3, 3, 3, 3, ""));
        ShieldCoordinatesBatteryComponentRemovalResponse message = new ShieldCoordinatesBatteryComponentRemovalResponse(player1Name, 7, 7, "");
        resolveVisitor.setActivePlayer(player1);
        combatZone2.incrementFireIndex();
        combatZone2.incrementFireIndex();
        combatZone2.incrementFireIndex();
        resolveVisitor.visit(combatZone2, message);
        verify(virtualView1).startErrorCheckingPhaseNotification();
        verify(virtualView2).startErrorCheckingPhaseNotification();
    }
}