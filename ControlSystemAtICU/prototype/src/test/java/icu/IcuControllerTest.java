package icu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/** Needs a Maude installation (MAUDE_HOME) and runs against the real ICU.maude. */
@Timeout(60)
class IcuControllerTest {
    private IcuController icu;

    @BeforeEach
    void start() {
        icu = new IcuController(Main.maudeHome(), Path.of("../ICU.maude"));
    }

    @AfterEach
    void stop() {
        icu.close();
    }

    @Test
    void normalReadingsNeedNoAction() {
        icu.reading(Vital.PRESSURE, 120);
        assertEquals(List.of(), icu.actions());
    }

    @Test
    void dropperKeepsRunningUntilPressureRecovers() {
        icu.reading(Vital.PRESSURE, 80);
        icu.reading(Vital.PRESSURE, 100);
        assertEquals(List.of("DROPPER ON"), icu.actions());
        icu.reading(Vital.PRESSURE, 120);
        assertEquals(List.of(), icu.actions());
    }

    @Test
    void alertStaysUntilAcknowledged() {
        icu.reading(Vital.PAIN, 8);
        icu.reading(Vital.PAIN, 3);
        assertEquals(List.of("CALL NURSE: pain"), icu.actions());
        assertTrue(icu.acknowledge(Vital.PAIN));
        assertEquals(List.of(), icu.actions());
    }

    @Test
    void alertReturnsIfTheValueIsStillAbnormal() {
        icu.reading(Vital.HEART, 150);
        icu.acknowledge(Vital.HEART);
        assertEquals(List.of("CALL NURSE: heart"), icu.actions());
        assertEquals("heart(150, heartAlert)", icu.monitor(Vital.HEART));
    }

    @Test
    void implausibleReadingStopsTheDevice() {
        icu.reading(Vital.OXYGEN, 80);
        icu.reading(Vital.OXYGEN, 150);
        assertEquals(List.of("CHECK SENSOR: oxygen"), icu.actions());
        icu.reading(Vital.OXYGEN, 97);
        assertEquals(List.of(), icu.actions());
    }

    @Test
    void surgeryFollowsTheModel() {
        assertFalse(icu.surgery("make-incision"));
        assertTrue(icu.surgery("anaesthetise"));
        assertTrue(icu.surgery("make-incision"));
        assertTrue(icu.surgery("connection-lost"));
        assertTrue(icu.operatingRoom().contains("robot(stopped)"));
        assertFalse(icu.surgery("start-operating"));
    }
}
