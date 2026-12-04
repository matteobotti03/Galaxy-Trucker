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
 * Represents a predefined set of adventure cards used during the training (tutorial) phase of Galaxy Trucker.
 * <p>
 * This deck includes a balanced mix of threats (slavers, smugglers, pirates), opportunities (abandoned ships,
 * stations, planets), and neutral cards (open space), designed to gradually introduce players to the game mechanics.
 * </p>
 *
 * <p>
 * The training deck is static and deterministic in composition, but cards are drawn in random order at runtime.
 * </p>
 *
 * @author bona
 * @author teobotti
 */
public class TrainingDeck implements Serializable {
    private List<AdventureCard> cards;
    private Random generator;

    /**
     * Constructs a {@code TrainingDeck} and populates it with all predefined cards.
     */
    public TrainingDeck() {
        this.generator = new Random();
        initializeTrainingDeck();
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
     * Initializes the deck with a fixed set of training cards.
     * <p>
     * Cards include:
     * <ul>
     *   <li>Enemy encounters: {@link Slavers}, {@link Smugglers}, {@link Pirates}</li>
     *   <li>Environmental events: {@link MeteorSwarm}, {@link CombatZone1}, {@link StarDust}</li>
     *   <li>Opportunities: {@link AbandonedShip}, {@link AbandonedStation}, {@link PlanetCard}</li>
     *   <li>Safe zones: {@link OpenSpace}</li>
     * </ul>
     * </p>
     */
    private void initializeTrainingDeck() {
        cards = new ArrayList<>();

        List<CannonFire> combatZoneCannonFireList = new ArrayList<>();
        CannonFire czcf1 = new CannonFire(false, Coordinate.SOUTH);
        combatZoneCannonFireList.add(czcf1);
        CannonFire czcf2 = new CannonFire(true, Coordinate.SOUTH);
        combatZoneCannonFireList.add(czcf2);
        CombatZone1 cz1 = new CombatZone1("Combat Zone 1", 3, 2, combatZoneCannonFireList, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/combatZone1/combatZone1.jpg");
        cards.add(cz1);


        List<Meteor> meteorList1 = new ArrayList<>();
        Meteor m1_1 = new Meteor(true, Coordinate.NORTH);
        meteorList1.add(m1_1);
        Meteor m2_1 = new Meteor(false, Coordinate.WEST);
        meteorList1.add(m2_1);
        Meteor m3_1 = new Meteor(false, Coordinate.EAST);
        meteorList1.add(m3_1);
        MeteorSwarm ms1 = new MeteorSwarm("Meteor Swarm 1", meteorList1, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/meteorSwarm/meteorSwarm1.jpg");
        cards.add(ms1);

        List<Meteor> meteorList2 = new ArrayList<>();
        Meteor m1_2 = new Meteor(true, Coordinate.NORTH);
        meteorList2.add(m1_2);
        Meteor m2_2 = new Meteor(false, Coordinate.NORTH);
        meteorList2.add(m2_2);
        Meteor m3_2 = new Meteor(true, Coordinate.NORTH);
        meteorList2.add(m3_2);
        MeteorSwarm ms2 = new MeteorSwarm("Meteor Swarm 2", meteorList2, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/meteorSwarm/meteorSwarm2.jpg");
        cards.add(ms2);

        List<Meteor> meteorList3 = new ArrayList<>();
        Meteor m1_3 = new Meteor(false, Coordinate.NORTH);
        meteorList3.add(m1_3);
        Meteor m2_3 = new Meteor(false, Coordinate.NORTH);
        meteorList3.add(m2_3);
        Meteor m3_3 = new Meteor(false, Coordinate.WEST);
        meteorList3.add(m3_3);
        Meteor m4_3 = new Meteor(false, Coordinate.EAST);
        meteorList3.add(m4_3);
        Meteor m5_3 = new Meteor(false, Coordinate.SOUTH);
        meteorList3.add(m5_3);
        MeteorSwarm ms3 = new MeteorSwarm("Meteor Swarm 3", meteorList3, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/meteorSwarm/meteorSwarm3.jpg");
        cards.add(ms3);


        Slavers slavers = new Slavers("Slavers",6, 3, 5, 1, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/slavers/slavers.jpg");
        cards.add(slavers);

        OpenSpace os1 = new OpenSpace("Open Space 1", "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/openSpace/openSpace1.jpg");
        cards.add(os1);
        OpenSpace os2 = new OpenSpace("Open Space 2", "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/openSpace/openSpace2.jpg");
        cards.add(os2);
        OpenSpace os3 = new OpenSpace("Open Space 3", "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/openSpace/openSpace3.jpg");
        cards.add(os3);
        OpenSpace os4 = new OpenSpace("Open Space 4", "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/openSpace/openSpace4.jpg");
        cards.add(os4);

        AbandonedShip as1 = new AbandonedShip("Abandoned Ship 1", 1, 2, 3, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/abandonedShip/abandonedShip1.jpg");
        cards.add(as1);
        AbandonedShip as2 = new AbandonedShip("Abandoned Ship 2", 1, 3, 4, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/abandonedShip/abandonedShip2.jpg");
        cards.add(as2);

        List<GoodsBlock> smugglersGoodsBlocksList = new ArrayList<>();
        GoodsBlock sgb1 = new GoodsBlock(3);
        smugglersGoodsBlocksList.add(sgb1);
        GoodsBlock sgb2 = new GoodsBlock(2);
        smugglersGoodsBlocksList.add(sgb2);
        GoodsBlock sgb3 = new GoodsBlock(1);
        smugglersGoodsBlocksList.add(sgb3);
        Smugglers smugglers = new Smugglers("Smugglers", 1, 2, 4, smugglersGoodsBlocksList, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/smugglers/smugglers.jpg");
        cards.add(smugglers);

        List<CannonFire> piratesCannonFireList = new ArrayList<>();
        CannonFire pcf1 = new CannonFire(false, Coordinate.NORTH);
        piratesCannonFireList.add(pcf1);
        CannonFire pcf2 = new CannonFire(true, Coordinate.NORTH);
        piratesCannonFireList.add(pcf2);
        CannonFire pcf3 = new CannonFire(false, Coordinate.NORTH);
        piratesCannonFireList.add(pcf3);
        Pirates pirates = new Pirates("Pirates", 5, 4, 1, piratesCannonFireList, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/pirates/pirates.jpg");
        cards.add(pirates);


        StarDust starDust = new StarDust("Star Dust", "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/starDust/starDust.jpg");
        cards.add(starDust);


        List<GoodsBlock> abandonedStationGoodsBlocksList1 = new ArrayList<>();
        GoodsBlock asgb1_a = new GoodsBlock(3);
        abandonedStationGoodsBlocksList1.add(asgb1_a);
        GoodsBlock asgb1_b = new GoodsBlock(2);
        abandonedStationGoodsBlocksList1.add(asgb1_b);
        AbandonedStation abandonedStation1 = new AbandonedStation("Abandoned Station 1", 1, 5, abandonedStationGoodsBlocksList1, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/abandonedStation/abandonedStation1.jpg");
        cards.add(abandonedStation1);

        List<GoodsBlock> abandonedStationGoodsBlocksList2 = new ArrayList<>();
        GoodsBlock asgb2_a = new GoodsBlock(4);
        abandonedStationGoodsBlocksList2.add(asgb2_a);
        GoodsBlock asgb2_b = new GoodsBlock(4);
        abandonedStationGoodsBlocksList2.add(asgb2_b);
        AbandonedStation abandonedStation2 = new AbandonedStation("Abandoned Station 2", 1, 6, abandonedStationGoodsBlocksList2, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/abandonedStation/abandonedStation2.jpg");
        cards.add(abandonedStation2);


        List<GoodsBlock> goodsBlockList1_1 = new ArrayList<>();
        GoodsBlock gb1_1_1 = new GoodsBlock(4);
        goodsBlockList1_1.add(gb1_1_1);
        GoodsBlock gb2_1_1 = new GoodsBlock(2);
        goodsBlockList1_1.add(gb2_1_1);
        GoodsBlock gb3_1_1 = new GoodsBlock(1);
        goodsBlockList1_1.add(gb3_1_1);
        GoodsBlock gb4_1_1 = new GoodsBlock(1);
        goodsBlockList1_1.add(gb4_1_1);
        GoodsBlock gb5_1_1 = new GoodsBlock(1);
        goodsBlockList1_1.add(gb5_1_1);
        Planet planet1_1 = new Planet(true, goodsBlockList1_1);

        List<GoodsBlock> goodsBlockList2_1 = new ArrayList<>();
        GoodsBlock gb1_2_1 = new GoodsBlock(4);
        goodsBlockList2_1.add(gb1_2_1);
        GoodsBlock gb2_2_1 = new GoodsBlock(3);
        goodsBlockList2_1.add(gb2_2_1);
        GoodsBlock gb3_2_1 = new GoodsBlock(1);
        goodsBlockList2_1.add(gb3_2_1);
        Planet planet2_1 = new Planet(true, goodsBlockList2_1);

        List<GoodsBlock> goodsBlockList3_1 = new ArrayList<>();
        GoodsBlock gb1_3_1 = new GoodsBlock(4);
        goodsBlockList3_1.add(gb1_3_1);
        GoodsBlock gb2_3_1 = new GoodsBlock(1);
        goodsBlockList3_1.add(gb2_3_1);
        GoodsBlock gb3_3_1 = new GoodsBlock(1);
        goodsBlockList3_1.add(gb3_3_1);
        GoodsBlock gb4_3_1 = new GoodsBlock(1);
        goodsBlockList3_1.add(gb4_3_1);
        Planet planet3_1 = new Planet(true, goodsBlockList3_1);

        List<GoodsBlock> goodsBlockList4_1_1 = new ArrayList<>();
        GoodsBlock gb1_4_1 = new GoodsBlock(4);
        goodsBlockList4_1_1.add(gb1_4_1);
        GoodsBlock gb2_4_1 = new GoodsBlock(2);
        goodsBlockList4_1_1.add(gb2_4_1);
        Planet planet4_1 = new Planet(true, goodsBlockList4_1_1);

        List<Planet> planetList1 = new ArrayList<>();
        planetList1.add(planet1_1);
        planetList1.add(planet2_1);
        planetList1.add(planet3_1);
        planetList1.add(planet4_1);

        PlanetCard pl1 = new PlanetCard("Planet Card 1", 3, planetList1, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/planetCard/planetCard1.jpg");
        cards.add(pl1);


        List<GoodsBlock> goodsBlockList1_2 = new ArrayList<>();
        GoodsBlock gb1_1_2 = new GoodsBlock(4);
        goodsBlockList1_2.add(gb1_1_2);
        GoodsBlock gb2_1_2 = new GoodsBlock(4);
        goodsBlockList1_2.add(gb2_1_2);
        Planet planet1_2 = new Planet(true, goodsBlockList1_2);

        List<GoodsBlock> goodsBlockList2_2 = new ArrayList<>();
        GoodsBlock gb1_2_2 = new GoodsBlock(4);
        goodsBlockList2_2.add(gb1_2_2);
        GoodsBlock gb2_2_2 = new GoodsBlock(1);
        goodsBlockList2_2.add(gb2_2_2);
        GoodsBlock gb3_2_2 = new GoodsBlock(1);
        goodsBlockList2_2.add(gb3_2_2);
        Planet planet2_2 = new Planet(true, goodsBlockList2_2);

        List<GoodsBlock> goodsBlockList3_2 = new ArrayList<>();
        GoodsBlock gb1_3_2 = new GoodsBlock(3);
        goodsBlockList3_2.add(gb1_3_2);
        Planet planet3_2 = new Planet(true, goodsBlockList3_2);

        List<Planet> planetList2 = new ArrayList<>();
        planetList2.add(planet1_2);
        planetList2.add(planet2_2);
        planetList2.add(planet3_2);

        PlanetCard pl2 = new PlanetCard("Planet Card 2", 2, planetList2, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/planetCard/planetCard2.jpg");
        cards.add(pl2);


        List<GoodsBlock> goodsBlockList1_3 = new ArrayList<>();
        GoodsBlock gb1_1_3 = new GoodsBlock(3);
        goodsBlockList1_3.add(gb1_1_3);
        GoodsBlock gb2_1_3 = new GoodsBlock(2);
        goodsBlockList1_3.add(gb2_1_3);
        GoodsBlock gb3_1_3 = new GoodsBlock(1);
        goodsBlockList1_3.add(gb3_1_3);
        GoodsBlock gb4_1_3 = new GoodsBlock(1);
        goodsBlockList1_3.add(gb4_1_3);
        Planet planet1_3 = new Planet(true, goodsBlockList1_3);

        List<GoodsBlock> goodsBlockList2_3 = new ArrayList<>();
        GoodsBlock gb1_2_3 = new GoodsBlock(3);
        goodsBlockList2_3.add(gb1_2_3);
        GoodsBlock gb2_2_3 = new GoodsBlock(3);
        goodsBlockList2_3.add(gb2_2_3);
        Planet planet2_3 = new Planet(true, goodsBlockList2_3);

        List<Planet> planetList3 = new ArrayList<>();
        planetList3.add(planet1_3);
        planetList3.add(planet2_3);

        PlanetCard pl3 = new PlanetCard("Planet Card 3", 3, planetList3, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/planetCard/planetCard3.jpg");
        cards.add(pl3);


        List<GoodsBlock> goodsBlockList1_4 = new ArrayList<>();
        GoodsBlock gb1_1_4 = new GoodsBlock(2);
        goodsBlockList1_4.add(gb1_1_4);
        GoodsBlock gb2_1_4 = new GoodsBlock(2);
        goodsBlockList1_4.add(gb2_1_4);
        Planet planet1_4 = new Planet(true, goodsBlockList1_4);

        List<GoodsBlock> goodsBlockList2_4 = new ArrayList<>();
        GoodsBlock gb1_2_4 = new GoodsBlock(3);
        goodsBlockList2_4.add(gb1_2_4);
        Planet planet2_4 = new Planet(true, goodsBlockList2_4);

        List<GoodsBlock> goodsBlockList3_4 = new ArrayList<>();
        GoodsBlock gb1_3_4 = new GoodsBlock(1);
        goodsBlockList3_4.add(gb1_3_4);
        GoodsBlock gb2_3_4 = new GoodsBlock(1);
        goodsBlockList3_4.add(gb2_3_4);
        GoodsBlock gb3_1_4 = new GoodsBlock(1);
        goodsBlockList3_4.add(gb3_1_4);
        Planet planet3_4 = new Planet(true, goodsBlockList3_4);

        List<Planet> planetList4 = new ArrayList<>();
        planetList4.add(planet1_4);
        planetList4.add(planet2_4);
        planetList4.add(planet3_4);

        PlanetCard pl4 = new PlanetCard("Planet Card 4", 1, planetList4, "/it/polimi/ingsw/galaxytrucker/AdventureCards/trainingDeck/planetCard/planetCard4.jpg");
        cards.add(pl4);
    }



    /**
     * Randomly draws one adventure card from the deck and removes it.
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
            }
            else throw new NoCardsException("No cards remaining in the deck");
        }

}
