package rs.nemanja.serialization;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SerialRegistryTest {

    private static final String GTIN = "01234567891011";
    private static final LocalDate FUTURE = LocalDate.now().plusYears(1);
    private static final LocalDate PAST = LocalDate.now().minusDays(1);

    private SerialRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new SerialRegistry();
    }

    private SerialNumber sn(String serial, String batch, LocalDate expiry) {
        return new SerialNumber(GTIN, serial, batch, expiry);
    }

    @Test
    void findBySerialReturnsValueWhenPresentAndEmptyWhenMissing() {
        registry.commission(sn("SN1", "B001", FUTURE));

        String[] st = new String[] {"test", "test2"};

        assertTrue(registry.findBySerial("SN1").isPresent());
        assertTrue(registry.findBySerial("UNKNOWN").isEmpty());
    }

    @Test
    void countByStatusGroupsCorrectly() {
        var destroyed = sn("SN1", "B001", FUTURE);
        registry.commission(destroyed);
        registry.commission(sn("SN2", "B001", FUTURE));
        registry.commission(sn("SN3", "B001", FUTURE));
        registry.changeStatus(destroyed, SerialStatus.DESTROYED);

        var counts = registry.countByStatus();

        assertEquals(2L, counts.get(SerialStatus.COMMISSIONED));
        assertEquals(1L, counts.get(SerialStatus.DESTROYED));
    }

    @Test
    void partitionByExpiredSplitsExpiredAndValid() {
        var expired = sn("SN1", "B001", PAST);
        var valid = sn("SN2", "B001", FUTURE);
        registry.commission(expired);
        registry.commission(valid);

        var result = registry.partitionByExpired();

        assertEquals(List.of(expired), result.get(true));
        assertEquals(List.of(valid), result.get(false));
    }

    @Test
    void historyOfReturnsEventsInOrder() {
        var serial = sn("SN1", "B001", FUTURE);
        registry.commission(serial);
        registry.changeStatus(serial, SerialStatus.DECOMMISSIONED);

        var history = registry.historyOf(serial);

        assertEquals(2, history.size());
        assertInstanceOf(SerialEvent.Commissioned.class, history.get(0));
        assertInstanceOf(SerialEvent.Decommissioned.class, history.get(1));
    }

    @Test
    void allBatchesAreDistinctAndSorted() {
        registry.commission(sn("SN1", "B002", FUTURE));
        registry.commission(sn("SN2", "B001", FUTURE));
        registry.commission(sn("SN3", "B002", FUTURE));

        assertEquals(List.of("B001", "B002"), registry.allBatches());
    }

    @Test
    void notAllowedTransitionThrows() {
        var serial = sn("SN1", "B001", FUTURE);
        registry.commission(serial);
        registry.changeStatus(serial, SerialStatus.DESTROYED);

        assertThrows(IllegalStateException.class,
                () -> registry.changeStatus(serial, SerialStatus.COMMISSIONED));
    }
}