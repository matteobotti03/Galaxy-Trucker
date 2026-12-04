package it.polimi.ingsw.galaxytrucker.model;

import it.polimi.ingsw.galaxytrucker.enumerations.DiceSide;
import it.polimi.ingsw.galaxytrucker.model.adventureCardDecks.ThreeCardsDeck;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.AdventureCard;
import it.polimi.ingsw.galaxytrucker.model.adventureCardDecks.DeckLevel2;
import it.polimi.ingsw.galaxytrucker.model.adventureCardDecks.TrainingDeck;
import it.polimi.ingsw.galaxytrucker.model.pieces.CargoHolds;
import it.polimi.ingsw.galaxytrucker.model.pieces.Piece;
import it.polimi.ingsw.galaxytrucker.model.pieces.PiecesDeck;
import it.polimi.ingsw.galaxytrucker.view.VirtualView;

import java.io.Serializable;
import java.util.*;

/**
 * Represents the main controller of the Galaxy Trucker game session.
 * This singleton class coordinates the overall game flow including setup, player handling,
 * deck and board initialization, game state transitions, and scoring mechanisms.
 * <p>
 * The game supports different levels of difficulty and integrates with both graphical and textual views.
 * </p>
 * <p>
 * It is designed to work in a distributed client-server environment.
 * </p>
 *
 * @author Gioffreda
 * @author teobotti
 * @author bona
 */
public class Game implements Serializable {
    private final int gameLevel;
    private final List<AdventureCard> twelveCardsDeck = new ArrayList<>();
    private final List<ThreeCardsDeck> threeCardsDeckList = Collections.synchronizedList(new ArrayList<>());
    private final TrainingDeck trainingDeck;
    private final DeckLevel2 deckLevel2;
    private FlightBoard flightBoard;
    private PiecesDeck piecesDeck;
    private final List<Piece> faceUpPieces = Collections.synchronizedList(new ArrayList<>());
    private final Map<String, VirtualView> virtualViews = Collections.synchronizedMap(new HashMap<>());
    private final Dice dice1 = new Dice();
    private final Dice dice2 = new Dice();
    private AdventureCard currentAdventureCard = null;
    private final List<Player> players; // This list is used to keep track of the starting players

    /**
     * Constructs a new {@code Game} instance with a specified difficulty level.
     * Initializes decks, players, and sets the initial game state to {@code SETUP_PHASE}.
     *
     * @param gameLevel the game difficulty level (1 for training, 2 for advanced)
     */
    public Game(int gameLevel) {
        this.gameLevel = gameLevel;
        trainingDeck = new TrainingDeck();
        deckLevel2 = new DeckLevel2();
        initializeFlightBoard();
        players = new ArrayList<>();
    }



    /**
     * Returns the complete list of players registered in the game.
     * This list includes all players, even those who have been removed or gave up.
     *
     * @return the list of all players
     */
    public List<Player> getFullPlayerList(){ return players; }



    /**
     * Returns the list of face-up pieces currently available to players.
     * These are the visible ship components that can be selected during the build phase.
     *
     * @return the list of face-up pieces
     */
    public List<Piece> getFaceUpPieces() { return faceUpPieces; }



    /**
     * Retrieves a specific {@link ThreeCardsDeck} from the deck list by index.
     *
     * @param index the index of the deck to retrieve
     * @return the selected ThreeCardsDeck
     */
    public ThreeCardsDeck getThreeCardsDeckByIndex(int index) { return threeCardsDeckList.get(index); }



    /**
     * Initializes the game by setting up the pieces deck, shipboards, and adventure cards.
     * Also transitions the game to the draw phase.
     */
    public void initializeGame() {
        piecesDeck = new PiecesDeck();
        initializeShips();
        prepareAdventureCardDeck();
        //startDrawPhase();
    }



    /**
     * Initializes each player's shipboard structure based on the selected game level.
     * Level 1 uses a basic ship layout, while level 2 uses an advanced one.
     */
    public void initializeShips() {
        for (Player player : getPlayers()) {
                player.getShipboard().initializeShipboard2();
        }
    }



    /**
     * Initializes the {@link FlightBoard} with a size appropriate to the current game level.
     * Level 1 uses 18 track slots, and level 2 uses 24.
     */
    public void initializeFlightBoard() {
        flightBoard = new FlightBoard(24);
    }



    /**
     * Prepares the adventure deck by drawing cards based on game level.
     * Level 2 mixes cards from {@link DeckLevel2} and {@link TrainingDeck}, while level 1 only uses training cards.
     * The deck is also used to generate {@link ThreeCardsDeck} instances.
     */
    public void prepareAdventureCardDeck() {
        if(gameLevel == 2) {
            for(int i = 0; i<8; i++)
                twelveCardsDeck.add(deckLevel2.drawCard());
            for(int i=0; i<4; i++)
                twelveCardsDeck.add(trainingDeck.drawCard());
        } else {
            for (int i = 0; i < 8; i++)
                twelveCardsDeck.add(trainingDeck.drawCard());
        }

        for(int i=0, j=11; i<8; i=i+2, j=j-1) {
            if(i<6)
                threeCardsDeckList.add(new ThreeCardsDeck(true, twelveCardsDeck.get(i), twelveCardsDeck.get(i+1), twelveCardsDeck.get(j)));
            else
                threeCardsDeckList.add(new ThreeCardsDeck(false, twelveCardsDeck.get(i), twelveCardsDeck.get(i+1), twelveCardsDeck.get(j)));
        }

        do {
            Collections.shuffle(twelveCardsDeck);
        } while (trainingDeck.getCards().contains(twelveCardsDeck.getFirst()));
    }


    // Used for testing
    public DeckLevel2 getDeckLevel2() {
        return deckLevel2;
    }

    // Used for testing
    public TrainingDeck getTrainingDeck() {
        return trainingDeck;
    }




    /**
     * Returns the map of virtual views associated with each player's nickname.
     * Each virtual view represents the interface layer for a connected client.
     *
     * @return a synchronized map of nicknames to virtual views
     */
    public Map<String, VirtualView> getVirtualViews() { return virtualViews; }



    /**
     * Retrieves the virtual view associated with a specific player nickname.
     *
     * @param nickname the player's nickname
     * @return the associated VirtualView, or null if not found
     */
    public VirtualView getVirtualView(String nickname) { return virtualViews.get(nickname); }



    /**
     * Adds a new player to the game and associates them with a virtual view.
     *
     * @param nickname     the player's nickname
     * @param virtualView  the player's virtual view
     */
    public void addPlayer(String nickname, VirtualView virtualView) {
        Shipboard shipboard = new Shipboard();
        Player player = new Player(nickname, shipboard);
        shipboard.setNickname(nickname);

        players.add(player);
        flightBoard.addNewPlayer(player);
        virtualViews.put(nickname, virtualView);
    }



    /**
     * Removes a player and their virtual view.
     *
     * @param nickname     the player's nickname
     * @param virtualView  the associated virtual view
     */
    public void removePlayer(String nickname, VirtualView virtualView) {
        flightBoard.removePlayer(nickname);
        virtualViews.remove(nickname);

    }


    /**
     * Returns the current flight board, used to track player rockets during the adventure phase.
     *
     * @return the game's FlightBoard instance
     */
    public FlightBoard getFlightBoard() { return flightBoard; }



    /**
     * Returns the deck of ship pieces used for drawing during the building phase.
     *
     * @return the ship PiecesDeck
     */
    public PiecesDeck getPiecesDeck() { return piecesDeck; }



    /**
     * Returns the current list of players in the order defined by the flight board standings.
     *
     * @return the ordered list of active players
     */
    public List<Player> getPlayers() { return flightBoard.getStandingsPlayerList(); }



    /**
     * Rolls the given dice and returns the numeric result.
     *
     * @param dice the dice to roll
     * @return the result (1 to 6)
     */
    public int rollDice(Dice dice) {
        dice.throwDice();
        DiceSide showingSide1 = dice.getShowingSide();
        int resultDice;
        if(showingSide1 == DiceSide.ONE) {resultDice = 1;}
        else if(showingSide1 == DiceSide.TWO) {resultDice = 2;}
        else if(showingSide1 == DiceSide.THREE) {resultDice = 3;}
        else if(showingSide1 == DiceSide.FOUR) {resultDice = 4;}
        else if(showingSide1 == DiceSide.FIVE) {resultDice = 5;}
        else {resultDice = 6;}
        return resultDice;
    }



    /**
     * Returns the first dice object used in the game.
     *
     * @return the first {@link Dice} instance
     */
    public Dice getDice1() { return dice1; }



    /**
     * Returns the second dice object used in the game.
     *
     * @return the second {@link Dice} instance
     */
    public Dice getDice2() { return dice2; }



    /**
     * Adds a new piece to the list of face-up ship components visible to all players.
     * This method is used when a piece is drawn from the deck and placed on the table.
     *
     * @param piece the {@link Piece} to add face-up
     */
    public void addFaceUpPiece(Piece piece) {
        faceUpPieces.add(piece);
    }



    /**
     * Draws the next adventure card from the twelve-card deck.
     * If the deck is empty, the current adventure card is set to null.
     */
    public void drawAdventureCard() {
        if (!(twelveCardsDeck.isEmpty()))
            currentAdventureCard = twelveCardsDeck.removeFirst();
        else
            currentAdventureCard = null;
    }



    /**
     * Returns the current adventure card being resolved by the game.
     *
     * @return the active {@link AdventureCard}, or null if none is drawn
     */
    public AdventureCard getCurrentAdventureCard() { return currentAdventureCard; }



    /**
     * Returns the next {@link Player} in the provided ordered {@code standings} list after the specified
     * {@code currentActivePlayer}. If the current player is the last in the list, {@code null} is returned.
     * <p>
     * The {@code currentActivePlayer} must be non-null and must be present in the {@code standings} list.
     *
     * @param currentActivePlayer the current active player (must not be {@code null})
     * @param standings the list of players ordered by current standings
     * @return the next {@link Player} in the list, or {@code null} if the current player is the last
     */
    public Player setNextActivePlayerInOrder(Player currentActivePlayer, List<Player> standings) {
        Player newActivePlayer = null;
        for(int i=0; i<standings.size(); i++)
            if(currentActivePlayer.getName().equals(standings.get(i).getName()))
                if(i+1 < standings.size())
                    newActivePlayer = standings.get(i+1);
        return newActivePlayer;
    }



    /**
     * Awards bonus points to all players who have the fewest exposed connectors on their ship.
     * Players tied for the minimum are all rewarded with 2 points.
     */
    public void findPlayersWithMostBeautifulShip(){
        int minExposedConnectors = Integer.MAX_VALUE;

        for (Player player : getFlightBoard().getStandingsPlayerList()) {
            int exposedConnectors = player.getShipboard().countExposedConnectors();
            if (exposedConnectors < minExposedConnectors)
                minExposedConnectors = exposedConnectors;
        }

        for(Player player : getFlightBoard().getStandingsPlayerList())
            if(player.getShipboard().countExposedConnectors() == minExposedConnectors)
                player.addPoints(2);
    }



    /**
     * Calculates and assigns points to each player based on the total value of goods blocks
     * stored in their cargo holds. Players who gave up receive only half of the value.
     */
    public void sellGoodsBlock() {
        for(Player player : players){
            int value = 0;
            Shipboard shipboard = player.getShipboard();
            for(int i=0; i<7; i++)
                for(int j=0; j<9; j++)
                    if(shipboard.getShip()[i][j].getPlacedPiece().isPresent()) {
                        Piece piece = shipboard.getShip()[i][j].getPlacedPiece().get();
                        switch (piece) {
                            case CargoHolds ch -> {
                                for(int idx=0; idx<ch.getNumSlot(); idx++){
                                    if(ch.isSlotOccupied(idx))
                                        value += ch.getSlot(idx).getValue();
                                }
                            }
                            default -> {}
                        }
                    }
            if(isPlayerInPlayersWhoGaveUpList(player)) {
                if(value % 2 == 0)
                    player.addPoints(value/2);
                else {
                    value += 1;
                    player.addPoints(value/2);
                }
            }
            else
                player.addPoints(value);
        }
    }



    /**
     * Checks if a player is included in the list of players who gave up during the game.
     *
     * @param player the player to check
     * @return true if the player gave up, false otherwise
     */
    public boolean isPlayerInPlayersWhoGaveUpList(Player player) {
        for (Player p : flightBoard.getPlayersWhoGaveUpList()) {
            if(p.getName().equals(player.getName()))
                return true;
        }
        return false;
    }



    /**
     * Deducts one point for each scrap and standby piece remaining on a player's shipboard.
     * This simulates penalties for incomplete or excess construction.
     */
    public void removeScrapsValue() {
        for(Player player : players) {
            int numScraps = player.getShipboard().getScrapsList().size() + player.getShipboard().getStandbyPieces().size();
            player.addPoints(-numScraps);
        }
    }



    /**
     * Adds to each player's score the total value of their collected cosmic credits.
     * Each credit is worth one point.
     */
    public void addCreditsValue() {
        for(Player player : players) {
            int credits = player.getTotCredits();
            player.addPoints(credits);
        }
    }



    /**
     * Finalizes and applies all point adjustments to determine each player's final score.
     * Includes rewards for race placement, ship quality, goods value, scraps, and credits.
     */
    public void updatePoints() {
        for(int i=0, j=4; i < getFlightBoard().getStandingsPlayerList().size(); i++, j--) {
            getFlightBoard().getStandingsPlayerList().get(i).addPoints(j);
        }

        findPlayersWithMostBeautifulShip();
        sellGoodsBlock();
        removeScrapsValue();
        addCreditsValue();
    }



    /**
     * Returns a list of all players, sorted in descending order of their final scores.
     * This list reflects the final ranking after point calculation.
     *
     * @return a sorted list of players from highest to lowest score
     */
    public List<Player> getWinnersInOrder() {
        List<Player> winners = players;
        updatePoints();
        winners.sort(Comparator.comparing(Player::getPoints).reversed());
        return winners;
    }


    /**
     * Checks whether a color is still available for player selection.
     * Used to ensure color uniqueness during game setup.
     *
     * @param color the color to check
     * @return true if the color is not yet taken by any player, false otherwise
     */
    public boolean checkColorAvailable(String color) {
        for (Player player : players) {
            if(player.getColor() != null && player.getColor().equals(color))
                return false;
        }
        return true;
    }


    public void findPlayersWithMostBeautifulShip_for_test(List<Player> standings) {
        int minExposedConnectors = Integer.MAX_VALUE;

        for (Player player : standings) {
            int exposedConnectors = player.getShipboard().countExposedConnectors();
            if (exposedConnectors < minExposedConnectors)
                minExposedConnectors = exposedConnectors;
        }

        for(Player player : standings)
            if(player.getShipboard().countExposedConnectors() == minExposedConnectors)
                player.addPoints(2);
    }


    public void sellGoodsBlock_for_test(List<Player> noGiveUpList, List<Player> giveUpList, List<Player> standings) {
        for(Player player : standings) {
            int value = 0;
            Shipboard shipboard = player.getShipboard();
            for(int i=0; i<7; i++)
                for(int j=0; j<9; j++)
                    if(shipboard.getShip()[i][j].getPlacedPiece().isPresent()) {
                        Piece piece = shipboard.getShip()[i][j].getPlacedPiece().get();
                        switch (piece) {
                            case CargoHolds ch -> {
                                for(int idx=0; idx<ch.getNumSlot(); idx++){
                                    if(ch.isSlotOccupied(idx))
                                        value += ch.getSlot(idx).getValue();
                                }
                            }
                            default -> {}
                        }
                    }
            if(giveUpList.contains(player)) {
                if(value % 2 == 0)
                    player.addPoints(value/2);
                else {
                    value += 1;
                    player.addPoints(value/2);
                }
            }
            else
                player.addPoints(value);
        }
    }


    public void removeScrapsValue_for_test(List<Player> standings) {
        for(Player player : standings) {
            int numScraps = player.getShipboard().getScrapsList().size() + player.getShipboard().getStandbyPieces().size();
            player.addPoints(-numScraps);
        }
    }

    public void addToTwelveCardDeck_for_test(AdventureCard card) {
        twelveCardsDeck.add(card);
    }

}
