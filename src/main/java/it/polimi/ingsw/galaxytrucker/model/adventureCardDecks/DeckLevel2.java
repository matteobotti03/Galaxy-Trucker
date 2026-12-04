package it.polimi.ingsw.galaxytrucker.model.adventureCardDecks;

import it.polimi.ingsw.galaxytrucker.enumerations.Coordinate;
import it.polimi.ingsw.galaxytrucker.exceptions.NoCardsException;
import it.polimi.ingsw.galaxytrucker.model.GoodsBlock;
import it.polimi.ingsw.galaxytrucker.model.adventureCards.*;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;



/**
 * Represents the deck of adventure cards for Level 2 in Galaxy Trucker.
 * <p>
 * Each deck corresponds to one round of the game and contains a mixture of events including
 * pirate and slaver attacks, meteor swarms, open space, abandoned ships or stations, planets to explore,
 * and special effects like epidemics or combat zones.
 * </p>
 * <p>
 * The Level 2 deck is more dangerous than Level 1, with increased risks and greater rewards.
 * Cards are initialized at creation and can be drawn randomly until the deck is empty.
 * </p>
 *
 * @author bona
 */
public class DeckLevel2 implements Serializable {
    private List<AdventureCard> cards;
    private Random generator;

    /**
     * Constructs a Level 2 deck, initializing all cards and preparing for random draws.
     */
    public DeckLevel2(){
        this.generator = new Random();
        initializeDeck2();
    }


    /**
     * Returns the list of all the cards in the deck.
     *
     * @return the list of cards
     */
    public List<AdventureCard> getCards() {
        return cards;
    }

    /**
     * Initializes the adventure deck with a predefined set of Level 2 cards.
     * <p>
     * Includes:
     * <ul>
     *   <li>Enemies: {@link Slavers}, {@link Pirates}, {@link Smugglers}</li>
     *   <li>Exploration: {@link AbandonedShip}, {@link AbandonedStation}, {@link PlanetCard}</li>
     *   <li>Hazards: {@link MeteorSwarm}, {@link CombatZone2}, {@link Epidemic}, {@link StarDust}</li>
     *   <li>Safe zones: {@link OpenSpace}</li>
     * </ul>
     * Cards include various configurations of {@link CannonFire}, {@link Meteor}, and {@link GoodsBlock}.
     * </p>
     */
    private void initializeDeck2(){
        cards = new ArrayList<>();

        Slavers slavers = new Slavers("Slavers", 7, 4, 8, 2, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/slavers/slavers.jpg");
        cards.add(slavers);

        List<CannonFire> cannonFireList1 = new ArrayList<>();
        CannonFire cf1 = new CannonFire(false, Coordinate.NORTH);
        cannonFireList1.add(cf1);
        CannonFire cf2 = new CannonFire(false, Coordinate.WEST);
        cannonFireList1.add(cf2);
        CannonFire cf3 = new CannonFire(false, Coordinate.EAST);
        cannonFireList1.add(cf3);
        CannonFire cf4 = new CannonFire(true, Coordinate.SOUTH);
        cannonFireList1.add(cf4);
        CombatZone2 cz2 = new CombatZone2("Combat Zone 2", 4, 3, cannonFireList1, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/combatZone2/combatZone2.jpg");
        cards.add(cz2);


        List<Meteor> meteorList1 = new ArrayList<>();
        Meteor m1_1 = new Meteor(false, Coordinate.NORTH);
        meteorList1.add(m1_1);
        Meteor m2_1 = new Meteor(false, Coordinate.NORTH);
        meteorList1.add(m2_1);
        Meteor m3_1 = new Meteor(true, Coordinate.WEST);
        meteorList1.add(m3_1);
        Meteor m4_1 = new Meteor(false, Coordinate.WEST);
        meteorList1.add(m4_1);
        Meteor m5_1 = new Meteor(false, Coordinate.WEST);
        meteorList1.add(m5_1);
        MeteorSwarm ms1 = new MeteorSwarm("Meteor Swarm 1", meteorList1, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/meteorSwarm/meteorSwarm1.jpg");
        cards.add(ms1);

        List<Meteor> meteorList2 = new ArrayList<>();
        Meteor m1_2 = new Meteor(true, Coordinate.NORTH);
        meteorList2.add(m1_2);
        Meteor m2_2 = new Meteor(true, Coordinate.NORTH);
        meteorList2.add(m2_2);
        Meteor m3_2 = new Meteor(false, Coordinate.SOUTH);
        meteorList2.add(m3_2);
        Meteor m4_2 = new Meteor(false, Coordinate.SOUTH);
        meteorList2.add(m4_2);
        MeteorSwarm ms2 = new MeteorSwarm("Meteor Swarm 2", meteorList2, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/meteorSwarm/meteorSwarm2.jpg");
        cards.add(ms2);

        List<Meteor> meteorList3 = new ArrayList<>();
        Meteor m1_3 = new Meteor(false, Coordinate.NORTH);
        meteorList3.add(m1_3);
        Meteor m2_3 = new Meteor(false, Coordinate.NORTH);
        meteorList3.add(m2_3);
        Meteor m3_3 = new Meteor(true, Coordinate.EAST);
        meteorList3.add(m3_3);
        Meteor m4_3 = new Meteor(false, Coordinate.EAST);
        meteorList3.add(m4_3);
        Meteor m5_3 = new Meteor(false, Coordinate.EAST);
        meteorList3.add(m5_3);
        MeteorSwarm ms3 = new MeteorSwarm("Meteor Swarm 3", meteorList3, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/meteorSwarm/meteorSwarm3.jpg");
        cards.add(ms3);

        OpenSpace os1 = new OpenSpace("Open Space 1", "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/openSpace/openSpace1.jpg");
        cards.add(os1);
        OpenSpace os2 = new OpenSpace("Open Space 2", "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/openSpace/openSpace2.jpg");
        cards.add(os2);
        OpenSpace os3 = new OpenSpace("Open Space 3", "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/openSpace/openSpace3.jpg");
        cards.add(os3);

        AbandonedShip as1 = new AbandonedShip("Abandoned Ship 1", 1, 4, 6, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/abandonedShip/abandonedShip1.jpg");
        cards.add(as1);
        AbandonedShip as2 = new AbandonedShip("Abandoned Ship 2", 2, 5, 8, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/abandonedShip/abandonedShip2.jpg");
        cards.add(as2);

        List<GoodsBlock> goodsBlocksList = new ArrayList<>();
        GoodsBlock gb1 = new GoodsBlock(4);
        goodsBlocksList.add(gb1);
        GoodsBlock gb2 = new GoodsBlock(3);
        goodsBlocksList.add(gb2);
        GoodsBlock gb3 = new GoodsBlock(3);
        goodsBlocksList.add(gb3);
        Smugglers smugglers = new Smugglers("Smugglers", 1, 3, 8, goodsBlocksList, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/smugglers/smugglers.jpg");
        cards.add(smugglers);


        List<CannonFire> cannonFireList = new ArrayList<>();
        CannonFire c1 = new CannonFire(true, Coordinate.NORTH);
        cannonFireList.add(c1);
        CannonFire c2 = new CannonFire(false, Coordinate.NORTH);
        cannonFireList.add(c2);
        CannonFire c3 = new CannonFire(true, Coordinate.NORTH);
        cannonFireList.add(c3);
        Pirates pirates = new Pirates("Pirates", 6, 7, 2, cannonFireList, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/pirates/pirates.jpg");
        cards.add(pirates);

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

        PlanetCard pl1 = new PlanetCard("Planet Card 1", 4, planetList1, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/planetCard/planetCard1.jpg");
        cards.add(pl1);


        List<GoodsBlock> goodsBlockList1_2 = new ArrayList<>();
        GoodsBlock gb112 = new GoodsBlock(4);
        goodsBlockList1_2.add(gb112);
        GoodsBlock gb212 = new GoodsBlock(4);
        goodsBlockList1_2.add(gb212);
        Planet planet1_2 = new Planet(true, goodsBlockList1_2);

        List<GoodsBlock> goodsBlockList2_2 = new ArrayList<>();
        GoodsBlock gb122 = new GoodsBlock(2);
        goodsBlockList2_2.add(gb122);
        GoodsBlock gb222 = new GoodsBlock(2);
        goodsBlockList2_2.add(gb222);
        GoodsBlock gb322 = new GoodsBlock(2);
        goodsBlockList2_2.add(gb322);
        GoodsBlock gb422 = new GoodsBlock(2);
        goodsBlockList2_2.add(gb422);
        Planet planet2_2 = new Planet(true, goodsBlockList2_2);

        List<Planet> planetList2= new ArrayList<>();
        planetList2.add(planet1_2);
        planetList2.add(planet2_2);

        PlanetCard pl2 = new PlanetCard("Planet Card 2", 3, planetList2, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/planetCard/planetCard2.jpg");
        cards.add(pl2);

        List<GoodsBlock> goodsBlockList1_3 = new ArrayList<>();
        GoodsBlock gb113 = new GoodsBlock(4);
        goodsBlockList1_3.add(gb113);
        GoodsBlock gb213 = new GoodsBlock(3);
        goodsBlockList1_3.add(gb213);
        Planet planet1_3 = new Planet(true, goodsBlockList1_3);

        List<GoodsBlock> goodsBlockList2_3 = new ArrayList<>();
        GoodsBlock gb123 = new GoodsBlock(3);
        goodsBlockList2_3.add(gb123);
        GoodsBlock gb223 = new GoodsBlock(2);
        goodsBlockList2_3.add(gb223);
        GoodsBlock gb323 = new GoodsBlock(1);
        goodsBlockList2_3.add(gb323);
        Planet planet2_3 = new Planet(true, goodsBlockList2_3);

        List<GoodsBlock> goodsBlockList3_3 = new ArrayList<>();
        GoodsBlock gb133 = new GoodsBlock(2);
        goodsBlockList3_3.add(gb133);
        GoodsBlock gb233 = new GoodsBlock(2);
        goodsBlockList3_3.add(gb233);
        Planet planet3_3 = new Planet(true, goodsBlockList3_3);

        List<GoodsBlock> goodsBlockList4_3 = new ArrayList<>();
        GoodsBlock gb143 = new GoodsBlock(3);
        goodsBlockList4_3.add(gb143);
        Planet planet4_3 = new Planet(true, goodsBlockList4_3);

        List<Planet> planetList3 = new ArrayList<>();
        planetList3.add(planet1_3);
        planetList3.add(planet2_3);
        planetList3.add(planet3_3);
        planetList3.add(planet4_3);

        PlanetCard pl3 = new PlanetCard("Planet Card 3", 2, planetList3, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/planetCard/planetCard3.jpg");
        cards.add(pl3);

        List<GoodsBlock> goodsBlockList1_4 = new ArrayList<>();
        GoodsBlock gb114 = new GoodsBlock(2);
        goodsBlockList1_4.add(gb114);
        GoodsBlock gb214 = new GoodsBlock(2);
        goodsBlockList1_4.add(gb214);
        GoodsBlock gb314 = new GoodsBlock(2);
        goodsBlockList1_4.add(gb314);
        GoodsBlock gb414 = new GoodsBlock(2);
        goodsBlockList1_4.add(gb414);
        Planet planet1_4 = new Planet(true, goodsBlockList1_4);

        List<GoodsBlock> goodsBlockList2_4 = new ArrayList<>();
        GoodsBlock gb124 = new GoodsBlock(3);
        goodsBlockList2_4.add(gb124);
        GoodsBlock gb224 = new GoodsBlock(3);
        goodsBlockList2_4.add(gb224);
        Planet planet2_4 = new Planet(true, goodsBlockList2_4);

        List<GoodsBlock> goodsBlockList3_4 = new ArrayList<>();
        GoodsBlock gb134 = new GoodsBlock(1);
        goodsBlockList3_4.add(gb134);
        GoodsBlock gb234 = new GoodsBlock(1);
        goodsBlockList3_4.add(gb234);
        GoodsBlock gb334 = new GoodsBlock(1);
        goodsBlockList3_4.add(gb334);
        GoodsBlock gb434 = new GoodsBlock(1);
        goodsBlockList3_4.add(gb434);
        Planet planet3_4 = new Planet(true, goodsBlockList3_4);

        List<Planet> planetList4 = new ArrayList<>();
        planetList4.add(planet1_4);
        planetList4.add(planet2_4);
        planetList4.add(planet3_4);

        PlanetCard pl4 = new PlanetCard("Planet Card 4", 3, planetList4, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/planetCard/planetCard4.jpg");
        cards.add(pl4);

        List<GoodsBlock> gbList1 = new ArrayList<>();
        GoodsBlock gb1_a = new GoodsBlock(4);
        gbList1.add(gb1_a);
        GoodsBlock gb1_b = new GoodsBlock(3);
        gbList1.add(gb1_b);

        AbandonedStation abandonedStation1 = new AbandonedStation("Abandoned Station 1", 1, 7, gbList1, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/abandonedStation/abandonedStation1.jpg");
        cards.add(abandonedStation1);

        List<GoodsBlock> gbList2 = new ArrayList<>();
        GoodsBlock gb2_a = new GoodsBlock(3);
        gbList2.add(gb2_a);
        GoodsBlock gb2_b = new GoodsBlock(3);
        gbList2.add(gb2_b);
        GoodsBlock gb2_c = new GoodsBlock(2);
        gbList2.add(gb2_c);

        AbandonedStation abandonedStation2 = new AbandonedStation("Abandoned Station 2", 2, 8, gbList2, "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/abandonedStation/abandonedStation2.jpg");
        cards.add(abandonedStation2);

        StarDust sd = new StarDust("Star Dust", "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/starDust/starDust.jpg");
        cards.add(sd);

        Epidemic epidemic = new Epidemic("Epidemic", "/it/polimi/ingsw/galaxytrucker/AdventureCards/deckLevel2/epidemic/epidemic.jpg");
        cards.add(epidemic);
    }


    /**
     * Draws a random adventure card from the deck.
     * <p>
     * Removes the selected card from the deck to prevent repetition.
     * </p>
     *
     * @return the drawn {@link AdventureCard}
     * @throws NoCardsException if the deck is empty
     */
    public AdventureCard drawCard() throws NoCardsException {
        if (! (cards.isEmpty()) ) {
            int index = generator.nextInt(cards.size());
            AdventureCard c = cards.get(index);
            cards.remove(index);
            return c;
        } else throw new NoCardsException("No cards remaining in the deck");
    }

}
