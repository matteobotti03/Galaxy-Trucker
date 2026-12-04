package it.polimi.ingsw.galaxytrucker.model.pieces;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BatteryComponentTest {

    private BatteryComponent batteryComponent;

    @BeforeEach
    void setUp() {
        batteryComponent = new BatteryComponent("Battery Component 1", 1, 0, 1, 0, 3, "");
    }

    @Test
    void testConstructorAndGetters() {
        assertEquals("Battery Component 1", batteryComponent.name);
        assertEquals(3, batteryComponent.getInitialBatteries());
        assertEquals(3, batteryComponent.getNumBatteries());
        assertEquals(1, batteryComponent.north);
        assertEquals(0, batteryComponent.south);
        assertEquals(1, batteryComponent.east);
        assertEquals(0, batteryComponent.west);
    }

    @Test
    void testRemoveBatteriesWithSufficientPower() {
        batteryComponent.removeBatteries(3);
        assertEquals(0, batteryComponent.getNumBatteries());
    }

    @Test
    void testRemoveBatteriesWithoutSufficientPower() {
        batteryComponent.removeBatteries(4);
        assertEquals(3, batteryComponent.getNumBatteries());
    }

    @Test
    void testToStringContainsCorrectInfo() {
        String str = batteryComponent.toString();
        assertTrue(str.contains("name: Battery Component 1"));
        assertTrue(str.contains("north: 1"));
        assertTrue(str.contains("east: 1"));
        assertTrue(str.contains("south: 0"));
        assertTrue(str.contains("west: 0"));
        assertTrue(str.contains("numBatteries: 3"));
    }
}
