package it.polimi.ingsw.galaxytrucker.model.pieces;

import it.polimi.ingsw.galaxytrucker.enumerations.Color;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The {@code PiecesDeck} class represents the full set of available spaceship components
 * in the Galaxy Trucker game, from which players draw tiles during the ship-building phase.
 * <p>
 * This class initializes and manages all types of components: engines, cabins, cargo holds,
 * cannons, shields, alien add-ons, battery modules, and structural pipes.
 * Components are stored internally in a list and can be drawn randomly.
 * </p>
 *
 * <p><strong>Note:</strong> The actual component classes (e.g., {@code Engine}, {@code Cannon},
 * {@code Cabins}, etc.) must extend or implement {@code Piece}.</p>
 *
 * @author boccolini
 */
public class PiecesDeck {
    private List<Piece> pieces;
    private Random generator;
    private final String lock = "";

    /**
     * Constructs an empty deck and initializes it with all predefined components.
     * The components are added according to the setup rules for a standard flight.
     */
    public PiecesDeck() {
        this.generator = new Random();
        initializePiecesDeck();
    }



    /**
     * Returns the list of all current (undrawn) pieces in the deck.
     *
     * @return the list of remaining components
     */
    public List<Piece> getPieces() {
        return pieces;
    }



    /**
     * Initializes the deck by creating and adding all available component tiles.
     * <p>
     * This includes battery components, cargo holds (standard and hazardous),
     * cabins, engines (single and double), cannons (single and double),
     * structural pipes, shield generators, and alien modules for both purple and brown aliens.
     * </p>
     * <p>
     * This setup corresponds to a complete parts pool from which players draw during ship construction.
     * </p>
     */
    public void initializePiecesDeck() {
        pieces = Collections.synchronizedList(new ArrayList<>());

        BatteryComponent bc1 = new BatteryComponent("Battery Component 1", 3, 2, 1, 0, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery1.jpg");
        pieces.add(bc1);
        BatteryComponent bc2 = new BatteryComponent("Battery Component 2", 3, 0, 2, 0, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery2.jpg");
        pieces.add(bc2);
        BatteryComponent bc3 = new BatteryComponent("Battery Component 3", 3, 1, 2, 0, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery3.jpg");
        pieces.add(bc3);
        BatteryComponent bc4 = new BatteryComponent("Battery Component 4", 2, 2, 1, 1, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery4.jpg");
        pieces.add(bc4);
        BatteryComponent bc5 = new BatteryComponent("Battery Component 5", 3, 0, 0, 1, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery5.jpg");
        pieces.add(bc5);
        BatteryComponent bc6 = new BatteryComponent("Battery Component 6", 3, 1, 1, 1, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery6.jpg");
        pieces.add(bc6);
        BatteryComponent bc7 = new BatteryComponent("Battery Component 7", 3, 2, 2, 2, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery7.jpg");
        pieces.add(bc7);
        BatteryComponent bc8 = new BatteryComponent("Battery Component 8", 0, 0, 0, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery8.jpg");
        pieces.add(bc8);
        BatteryComponent bc9 = new BatteryComponent("Battery Component 9", 0, 0, 0, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery9.jpg");
        pieces.add(bc9);
        BatteryComponent bc10 = new BatteryComponent("Battery Component 10", 0, 0, 3, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery10.jpg");
        pieces.add(bc10);
        BatteryComponent bc11 = new BatteryComponent("Battery Component 11", 3, 0, 0, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery11.jpg");
        pieces.add(bc11);
        BatteryComponent bc12 = new BatteryComponent("Battery Component 12", 1, 2, 0, 0, 3, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery12.jpg");
        pieces.add(bc12);
        BatteryComponent bc13 = new BatteryComponent("Battery Component 13", 1, 2, 1, 0, 3, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery13.jpg");
        pieces.add(bc13);
        BatteryComponent bc14 = new BatteryComponent("Battery Component 14", 2, 0, 0, 0, 3, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery14.jpg");
        pieces.add(bc14);
        BatteryComponent bc15 = new BatteryComponent("Battery Component 15", 2, 0, 1, 0, 3, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery15.jpg");
        pieces.add(bc15);
        BatteryComponent bc16 = new BatteryComponent("Battery Component 16", 2, 1, 2, 0, 3, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery16.jpg");
        pieces.add(bc16);
        BatteryComponent bc17 = new BatteryComponent("Battery Component 17", 0, 0, 0, 1, 3, "/it/polimi/ingsw/galaxytrucker/Pieces/BatteryComponent/battery17.jpg");
        pieces.add(bc17);


        CargoHolds ch1 = new CargoHolds("Cargo Holds 1", 2, 3, 1, 0, 2, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo1.jpg");
        pieces.add(ch1);
        CargoHolds ch2 = new CargoHolds("Cargo Holds 2", 2, 3, 1, 1, 2, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo2.jpg");
        pieces.add(ch2);
        CargoHolds ch3 = new CargoHolds("Cargo Holds 3", 2, 0, 3, 1, 2, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo3.jpg");
        pieces.add(ch3);
        CargoHolds ch4 = new CargoHolds("Cargo Holds 4", 0, 0, 0, 3, 2, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo4.jpg");
        pieces.add(ch4);
        CargoHolds ch5 = new CargoHolds("Cargo Holds 5", 0, 0, 0, 3, 2, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo5.jpg");
        pieces.add(ch5);
        CargoHolds ch6 = new CargoHolds("Cargo Holds 6", 0, 0, 1, 3, 2, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo6.jpg");
        pieces.add(ch6);
        CargoHolds ch7 = new CargoHolds("Cargo Holds 7", 0, 0, 2, 3, 2, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo7.jpg");
        pieces.add(ch7);
        CargoHolds ch8 = new CargoHolds("Cargo Holds 8", 2, 2, 1, 3, 2, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo8.jpg");
        pieces.add(ch8);
        CargoHolds ch9 = new CargoHolds("Cargo Holds 9", 3, 0, 0, 3, 2, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo9.jpg");
        pieces.add(ch9);
        CargoHolds ch10 = new CargoHolds("Cargo Holds 10", 0, 0, 0, 1, 3, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo10.jpg");
        pieces.add(ch10);
        CargoHolds ch11 = new CargoHolds("Cargo Holds 11", 1, 1, 0, 0, 3, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo11.jpg");
        pieces.add(ch11);
        CargoHolds ch12 = new CargoHolds("Cargo Holds 12", 0, 0, 0, 2, 3, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo12.jpg");
        pieces.add(ch12);
        CargoHolds ch13 = new CargoHolds("Cargo Holds 13", 2, 2, 0, 0, 3, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo13.jpg");
        pieces.add(ch13);
        CargoHolds ch14 = new CargoHolds("Cargo Holds 14", 1, 2, 0, 1, 3, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo14.jpg");
        pieces.add(ch14);
        CargoHolds ch15 = new CargoHolds("Cargo Holds 15", 2, 1, 0, 2, 3, false, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo15.jpg");
        pieces.add(ch15);
        CargoHolds ch16 = new CargoHolds("Cargo Holds 16", 0, 1, 2, 3, 1, true, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo16.jpg");
        pieces.add(ch16);
        CargoHolds ch17 = new CargoHolds("Cargo Holds 17", 0, 0, 3, 3, 1, true, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo17.jpg");
        pieces.add(ch17);
        CargoHolds ch18 = new CargoHolds("Cargo Holds 18", 1, 1, 1, 3, 1, true, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo18.jpg");
        pieces.add(ch18);
        CargoHolds ch19 = new CargoHolds("Cargo Holds 19", 2, 0, 1, 3, 1, true, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo19.jpg");
        pieces.add(ch19);
        CargoHolds ch20 = new CargoHolds("Cargo Holds 20", 2, 2, 2, 3, 1, true, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo20.jpg");
        pieces.add(ch20);
        CargoHolds ch21 = new CargoHolds("Cargo Holds 21", 3, 0, 0, 3, 1, true, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo21.jpg");
        pieces.add(ch21);
        CargoHolds ch22 = new CargoHolds("Cargo Holds 22", 0, 0, 0, 1, 2, true, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo22.jpg");
       pieces.add(ch22);
        CargoHolds ch23 = new CargoHolds("Cargo Holds 23", 0, 0, 2, 1, 2, true, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo23.jpg");
        pieces.add(ch23);
        CargoHolds ch24 = new CargoHolds("Cargo Holds 24", 0, 0, 0, 2, 2, true, "/it/polimi/ingsw/galaxytrucker/Pieces/CargoHoles/cargo24.jpg");
        pieces.add(ch24);



        Cabins cab1 = new Cabins("Cabin 1", 0, 3, 0, 1, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin1.jpg");
        pieces.add(cab1);
        Cabins cab2 = new Cabins("Cabin 2", 1, 1, 2, 1, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin2.jpg");
        pieces.add(cab2);
        Cabins cab3 = new Cabins("Cabin 3", 1, 2, 2, 1, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin3.jpg");
        pieces.add(cab3);
        Cabins cab4 = new Cabins("Cabin 4", 2, 0, 0, 1, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin4.jpg");
        pieces.add(cab4);
        Cabins cab5 = new Cabins("Cabin 5", 2, 0, 1, 1, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin5.jpg");
        pieces.add(cab5);
        Cabins cab6 = new Cabins("Cabin 6", 2, 2, 1, 1, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin6.jpg");
        pieces.add(cab6);
        Cabins cab7 = new Cabins("Cabin 7", 0, 3, 1, 2, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin7.jpg");
        pieces.add(cab7);
        Cabins cab8 = new Cabins("Cabin 8", 1, 0, 2, 2, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin8.jpg");
        pieces.add(cab8);
        Cabins cab9 = new Cabins("Cabin 9", 2, 2, 1, 2, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin9.jpg");
        pieces.add(cab9);
        Cabins cab10 = new Cabins("Cabin 10", 3, 0, 0, 2, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin10.jpg");
        pieces.add(cab10);
        Cabins cab11 = new Cabins("Cabin 11", 0, 0, 1, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin11.jpg");
        pieces.add(cab11);
        Cabins cab12 = new Cabins("Cabin 12", 0, 1, 1, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin12.jpg");
        pieces.add(cab12);
        Cabins cab13 = new Cabins("Cabin 13", 0, 0, 2, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin13.jpg");
        pieces.add(cab13);
        Cabins cab14 = new Cabins("Cabin 14", 1, 1, 0, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin14.jpg");
        pieces.add(cab14);
        Cabins cab15 = new Cabins("Cabin 15", 1, 2, 0, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin15.jpg");
        pieces.add(cab15);
        Cabins cab16 = new Cabins("Cabin 16", 2, 2, 0, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin16.jpg");
        pieces.add(cab16);
        Cabins cab17 = new Cabins("Cabin 17", 2, 0, 2, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cabins/cabin17.jpg");
        pieces.add(cab17);


        Piece pipe1 = new Piece("Pipe 1", 3, 0, 3, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Pipes/pipe1.jpg");
        pieces.add(pipe1);

        Piece pipe2 = new Piece("Pipe 2", 1, 0, 3, 3, "/it/polimi/ingsw/galaxytrucker/Pieces/Pipes/pipe2.jpg");
        pieces.add(pipe2);
        Piece pipe3 = new Piece("Pipe 3", 1, 1, 3, 3,"/it/polimi/ingsw/galaxytrucker/Pieces/Pipes/pipe3.jpg");
        pieces.add(pipe3);
        Piece pipe4 = new Piece("Pipe 4", 1, 2, 3, 3,"/it/polimi/ingsw/galaxytrucker/Pieces/Pipes/pipe4.jpg");
        pieces.add(pipe4);
        Piece pipe5 = new Piece("Pipe 5", 2, 0, 3, 3, "/it/polimi/ingsw/galaxytrucker/Pieces/Pipes/pipe5.jpg");
        pieces.add(pipe5);
        Piece pipe6 = new Piece("Pipe 6", 3, 2, 1, 3, "/it/polimi/ingsw/galaxytrucker/Pieces/Pipes/pipe6.jpg");
        pieces.add(pipe6);
        Piece pipe7 = new Piece("Pipe 7", 3, 0, 2, 3, "/it/polimi/ingsw/galaxytrucker/Pieces/Pipes/pipe7.jpg");
        pieces.add(pipe7);
        Piece pipe8 = new Piece("Pipe 8", 3, 2, 2, 3, "/it/polimi/ingsw/galaxytrucker/Pieces/Pipes/pipe8.jpg");
        pieces.add(pipe8);



        Engine e1 = new Engine("Engine 1", 0, 0, 3, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine1.jpg");
        pieces.add(e1);
        Engine e2 = new Engine("Engine 2", 0, 0, 3, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine2.jpg");
        pieces.add(e2);
        Engine e3 = new Engine("Engine 3", 1, 0, 0, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine3.jpg");
        pieces.add(e3);
        Engine e4 = new Engine("Engine 4", 1, 0, 0, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine4.jpg");
        pieces.add(e4);
        Engine e5 = new Engine("Engine 5", 1, 0, 1, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine5.jpg");
        pieces.add(e5);
        Engine e6 = new Engine("Engine 6", 2, 0, 0, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine6.jpg");
        pieces.add(e6);
        Engine e7 = new Engine("Engine 7", 2, 0, 0, 0, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine7.jpg");
        pieces.add(e7);
        Engine e8 = new Engine("Engine 8", 2, 0, 3, 0, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine8.jpg");
        pieces.add(e8);
        Engine e9 = new Engine("Engine 9", 3, 0, 2, 0, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine9.jpg");
        pieces.add(e9);
        Engine e10 = new Engine("Engine 10", 0, 0, 3, 1, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine10.jpg");
        pieces.add(e10);
        Engine e11 = new Engine("Engine 11", 2, 0, 1, 1, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine11.jpg");
        pieces.add(e11);
        Engine e12 = new Engine("Engine 12", 3, 0, 0, 1, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine12.jpg");
        pieces.add(e12);
        Engine e13 = new Engine("Engine 13", 3, 0, 2, 1, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine13.jpg");
        pieces.add(e13);
        Engine e14 = new Engine("Engine 14", 0, 0, 1, 2, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine14.jpg");
        pieces.add(e14);
        Engine e15 = new Engine("Engine 15", 1, 0, 2, 2, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine15.jpg");
        pieces.add(e15);
        Engine e16 = new Engine("Engine 16", 2, 0, 0, 2, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine16.jpg");
        pieces.add(e16);
        Engine e17 = new Engine("Engine 17", 3, 0, 1, 2, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine17.jpg");
        pieces.add(e17);
        Engine e18 = new Engine("Engine 18", 0, 0, 0, 3, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine18.jpg");
        pieces.add(e18);
        Engine e19 = new Engine("Engine 19", 0, 0, 0, 3, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine19.jpg");
        pieces.add(e19);
        Engine e20 = new Engine("Engine 20", 0, 0, 2, 3, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine20.jpg");
        pieces.add(e20);
        Engine e21 = new Engine("Engine 21", 1, 0, 0, 3, 1,"/it/polimi/ingsw/galaxytrucker/Pieces/Engine/SingleEngine/engine21.jpg");
        pieces.add(e21);



        DoubleEngine de1 = new DoubleEngine("Double Engine 1", 1, 0, 0, 0, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/DoubleEngine/doubleEngine1.jpg");
        pieces.add(de1);
        DoubleEngine de2 = new DoubleEngine("Double Engine 2", 1, 0, 3, 0, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/DoubleEngine/doubleEngine2.jpg");
        pieces.add(de2);
        DoubleEngine de3 = new DoubleEngine("Double Engine 3", 2, 0, 0, 0, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/DoubleEngine/doubleEngine3.jpg");
        pieces.add(de3);
        DoubleEngine de4 = new DoubleEngine("Double Engine 4", 3, 0, 1, 0, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/DoubleEngine/doubleEngine4.jpg");
        pieces.add(de4);
        DoubleEngine de5 = new DoubleEngine("Double Engine 5", 1, 0, 1, 1, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/DoubleEngine/doubleEngine5.jpg");
        pieces.add(de5);
        DoubleEngine de6 = new DoubleEngine("Double Engine 6", 2, 0, 2, 2, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/DoubleEngine/doubleEngine6.jpg");
        pieces.add(de6);
        DoubleEngine de7 = new DoubleEngine("Double Engine 7", 3, 0, 0, 2, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/DoubleEngine/doubleEngine7.jpg");
        pieces.add(de7);
        DoubleEngine de8 = new DoubleEngine("Double Engine 8", 0, 0, 3, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/DoubleEngine/doubleEngine8.jpg");
        pieces.add(de8);
        DoubleEngine de9 = new DoubleEngine("Double Engine 9", 2, 0, 0, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Engine/DoubleEngine/doubleEngine9.jpg");
        pieces.add(de9);



        Cannon can1 = new Cannon("Cannon 1", 0, 1, 0, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon1.jpg");
        pieces.add(can1);
        Cannon can2 = new Cannon("Cannon 2", 0, 1, 0, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon2.jpg");
        pieces.add(can2);
        Cannon can3 = new Cannon("Cannon 3", 0, 2, 0, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon3.jpg");
        pieces.add(can3);
        Cannon can4 = new Cannon("Cannon 4", 0, 2, 0, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon4.jpg");
        pieces.add(can4);
        Cannon can5 = new Cannon("Cannon 5", 0, 0, 1, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon5.jpg");
        pieces.add(can5);
        Cannon can6 = new Cannon("Cannon 6", 0, 2, 1, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon6.jpg");
        pieces.add(can6);
        Cannon can7 = new Cannon("Cannon 7", 0, 3, 1, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon7.jpg");
        pieces.add(can7);
        Cannon can8 = new Cannon("Cannon 8", 0, 0, 2, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon8.jpg");
        pieces.add(can8);
        Cannon can9 = new Cannon("Cannon 9", 0, 1, 2, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon9.jpg");
        pieces.add(can9);
        Cannon can10 = new Cannon("Cannon 10", 0, 3, 2, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon10.jpg");
        pieces.add(can10);
        Cannon can11 = new Cannon("Cannon 11", 0, 1, 3, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon11.jpg");
        pieces.add(can11);
        Cannon can12 = new Cannon("Cannon 12", 0, 0, 0, 1, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon12.jpg");
        pieces.add(can12);
        Cannon can13 = new Cannon("Cannon 13", 0, 2, 0, 1, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon13.jpg");
        pieces.add(can13);
        Cannon can14 = new Cannon("Cannon 14", 0, 3, 0, 1, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon14.jpg");
        pieces.add(can14);
        Cannon can15 = new Cannon("Cannon 15", 0, 1, 1, 1, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon15.jpg");
        pieces.add(can15);
        Cannon can16 = new Cannon("Cannon 16", 0, 3, 2, 1, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon16.jpg");
        pieces.add(can16);
        Cannon can17 = new Cannon("Cannon 17", 0, 0, 3, 1, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon17.jpg");
        pieces.add(can17);
        Cannon can18 = new Cannon("Cannon 18", 0, 0, 0, 2, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon18.jpg");
        pieces.add(can18);
        Cannon can19 = new Cannon("Cannon 19", 0, 1, 0, 2, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon19.jpg");
        pieces.add(can19);
        Cannon can20 = new Cannon("Cannon 20", 0, 3, 0, 2, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon20.jpg");
        pieces.add(can20);
        Cannon can21 = new Cannon("Cannon 21", 0, 0, 1, 2, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon21.jpg");
        pieces.add(can21);
        Cannon can22 = new Cannon("Cannon 22", 0, 3, 1, 2, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon22.jpg");
        pieces.add(can22);
        Cannon can23 = new Cannon("Cannon 23", 0, 2, 2, 2, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon23.jpg");
        pieces.add(can23);
        Cannon can24 = new Cannon("Cannon 24", 0, 2, 0, 3, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon24.jpg");
        pieces.add(can24);
        Cannon can25 = new Cannon("Cannon 25", 0, 0, 2, 3, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/SingleCannon/cannon25.jpg");
        pieces.add(can25);




        DoubleCannon dcan1 = new DoubleCannon("Double Cannon 1", 0, 1, 0, 0, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/DoubleCannon/doubleCannon1.jpg");
        pieces.add(dcan1);
        DoubleCannon dcan2 = new DoubleCannon("Double Cannon 2", 0, 2, 0, 0, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/DoubleCannon/doubleCannon2.jpg");
        pieces.add(dcan2);
        DoubleCannon dcan3 = new DoubleCannon("Double Cannon 3", 0, 3, 1, 0, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/DoubleCannon/doubleCannon3.jpg");
        pieces.add(dcan3);
        DoubleCannon dcan4 = new DoubleCannon("Double Cannon 4", 0, 0, 3, 0, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/DoubleCannon/doubleCannon4.jpg");
        pieces.add(dcan4);
        DoubleCannon dcan5 = new DoubleCannon("Double Cannon 5", 0, 2, 3, 0, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/DoubleCannon/doubleCannon5.jpg");
        pieces.add(dcan5);
        DoubleCannon dcan6 = new DoubleCannon("Double Cannon 6", 0, 2, 1, 1, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/DoubleCannon/doubleCannon6.jpg");
        pieces.add(dcan6);
        DoubleCannon dcan7 = new DoubleCannon("Double Cannon 7", 0, 0, 2, 1, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/DoubleCannon/doubleCannon7.jpg");
        pieces.add(dcan7);
        DoubleCannon dcan8 = new DoubleCannon("Double Cannon 8", 0, 3, 0, 2, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/DoubleCannon/doubleCannon8.jpg");
        pieces.add(dcan8);
        DoubleCannon dcan9 = new DoubleCannon("Double Cannon 9", 0, 1, 2, 2, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/DoubleCannon/doubleCannon9.jpg");
        pieces.add(dcan9);
        DoubleCannon dcan10 = new DoubleCannon("Double Cannon 10", 0, 0, 0, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/DoubleCannon/doubleCannon10.jpg");
        pieces.add(dcan10);
        DoubleCannon dcan11 = new DoubleCannon("Double Cannon 11", 0, 1, 0, 3, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/Cannons/DoubleCannon/doubleCannon11.jpg");
        pieces.add(dcan11);



        AlienAddOns ali1 = new AlienAddOns("Alien Add On 1", 1, 0, 1, 1, Color.BROWN, "/it/polimi/ingsw/galaxytrucker/Pieces/AlienAddOns/alienAddOn1.jpg");
        pieces.add(ali1);
        AlienAddOns ali2 = new AlienAddOns("Alien Add On 2", 2, 0, 1, 1, Color.BROWN, "/it/polimi/ingsw/galaxytrucker/Pieces/AlienAddOns/alienAddOn2.jpg");
        pieces.add(ali2);
        AlienAddOns ali3 = new AlienAddOns("Alien Add On 3", 0, 0, 0, 3, Color.BROWN, "/it/polimi/ingsw/galaxytrucker/Pieces/AlienAddOns/alienAddOn3.jpg");
        pieces.add(ali3);
        AlienAddOns ali4 = new AlienAddOns("Alien Add On 4", 0, 1, 0, 3, Color.BROWN, "/it/polimi/ingsw/galaxytrucker/Pieces/AlienAddOns/alienAddOn4.jpg");
        pieces.add(ali4);
        AlienAddOns ali5 = new AlienAddOns("Alien Add On 5", 0, 0, 2, 3, Color.BROWN, "/it/polimi/ingsw/galaxytrucker/Pieces/AlienAddOns/alienAddOn5.jpg");
        pieces.add(ali5);
        AlienAddOns ali6 = new AlienAddOns("Alien Add On 6", 1, 0, 0, 3, Color.BROWN, "/it/polimi/ingsw/galaxytrucker/Pieces/AlienAddOns/alienAddOn6.jpg");
        pieces.add(ali6);
        AlienAddOns ali7 = new AlienAddOns("Alien Add On 7", 1, 0, 2, 2, Color.PURPLE, "/it/polimi/ingsw/galaxytrucker/Pieces/AlienAddOns/alienAddOn7.jpg");
        pieces.add(ali7);
        AlienAddOns ali8 = new AlienAddOns("Alien Add On 8", 2, 0, 2, 2, Color.PURPLE, "/it/polimi/ingsw/galaxytrucker/Pieces/AlienAddOns/alienAddOn8.jpg");
        pieces.add(ali8);
        AlienAddOns ali9 = new AlienAddOns("Alien Add On 9", 0, 0, 0, 3, Color.PURPLE, "/it/polimi/ingsw/galaxytrucker/Pieces/AlienAddOns/alienAddOn9.jpg");
        pieces.add(ali9);
        AlienAddOns ali10 = new AlienAddOns("Alien Add On 10", 0, 2, 0, 3, Color.PURPLE, "/it/polimi/ingsw/galaxytrucker/Pieces/AlienAddOns/alienAddOn10.jpg");
        pieces.add(ali10);
        AlienAddOns ali11 = new AlienAddOns("Alien Add On 11", 0, 0, 1, 3, Color.PURPLE, "/it/polimi/ingsw/galaxytrucker/Pieces/AlienAddOns/alienAddOn11.jpg");
        pieces.add(ali11);
        AlienAddOns ali12 = new AlienAddOns("Alien Add On 12", 2, 0, 0, 3, Color.PURPLE, "/it/polimi/ingsw/galaxytrucker/Pieces/AlienAddOns/alienAddOn12.jpg");
        pieces.add(ali12);



        ShieldGenerator shi1 = new ShieldGenerator("Shield Generator 1", 0, 3, 1, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/ShieldGenerator/shieldGenerator1.jpg");
        pieces.add(shi1);
        ShieldGenerator shi2 = new ShieldGenerator("Shield Generator 2", 1, 1, 0, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/ShieldGenerator/shieldGenerator2.jpg");
        pieces.add(shi2);
        ShieldGenerator shi3 = new ShieldGenerator("Shield Generator 3", 2, 2, 1, 1, "/it/polimi/ingsw/galaxytrucker/Pieces/ShieldGenerator/shieldGenerator3.jpg");
        pieces.add(shi3);
        ShieldGenerator shi4 = new ShieldGenerator("Shield Generator 4", 0, 3, 0, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/ShieldGenerator/shieldGenerator4.jpg");
        pieces.add(shi4);
        ShieldGenerator shi5 = new ShieldGenerator("Shield Generator 5", 0, 2, 2, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/ShieldGenerator/shieldGenerator5.jpg");
        pieces.add(shi5);
        ShieldGenerator shi6 = new ShieldGenerator("Shield Generator 6", 1, 1, 2, 2, "/it/polimi/ingsw/galaxytrucker/Pieces/ShieldGenerator/shieldGenerator6.jpg");
        pieces.add(shi6);
        ShieldGenerator shi7 = new ShieldGenerator("Shield Generator 7", 0, 1, 0, 3, "/it/polimi/ingsw/galaxytrucker/Pieces/ShieldGenerator/shieldGenerator7.jpg");
        pieces.add(shi7);
        ShieldGenerator shi8 = new ShieldGenerator("Shield Generator 8", 0, 2, 2, 3, "/it/polimi/ingsw/galaxytrucker/Pieces/ShieldGenerator/shieldGenerator8.jpg");
        pieces.add(shi8);
    }



    /**
     * Randomly draws a piece from the deck, removing it from the list of available components.
     * <p>
     * Used during the real-time ship-building phase to simulate blind drawing from the central pile.
     * </p>
     *
     * @return a randomly selected {@link Piece}, or {@code null} if the deck is empty
     */
    public Piece drawPiece() {
        //synchronized (lock) {
            if (!pieces.isEmpty()) {
                int index = generator.nextInt(pieces.size());
                Piece p = pieces.get(index);
                pieces.remove(index);
                return p;
            } else
                return null;
        //}
    }

}

