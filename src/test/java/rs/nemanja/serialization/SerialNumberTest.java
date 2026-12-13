package rs.nemanja.serialization;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SerialNumberTest {

    @Test
    void shouldCreateValidSerialNumber(){
        var sn = new SerialNumber("01234567891011","ABC123", "B001", LocalDate.of(2027, 1,1 ));
        assertEquals("B001", sn.batch());
    }

    @Test
    void shouldRejectShortGtin() {
        assertThrows(IllegalArgumentException.class,
                () -> new SerialNumber("123", "ABC123", "B001", LocalDate.of(2027,1,1)));
    }

    @Test
    void shouldRejectGtinWithCharacters(){
        assertThrows(IllegalArgumentException.class,
                () -> new SerialNumber("123ABCS0892834", "ABC123", "B001", LocalDate.of(2027,1,1)));
    }

    @Test
    void shouldRejectNullSerial(){
        assertThrows(IllegalArgumentException.class,
                () -> new SerialNumber("01234567891011", null, "B001", LocalDate.of(2027,1,1)));
    }

    @Test
    void shouldRejectEmptySerial(){
        assertThrows(IllegalArgumentException.class,
                () -> new SerialNumber("01234567891011", "", "B001", LocalDate.of(2027,1,1)));
    }

    @Test
    void shouldRejectSerialWithMoreThan20Characters(){
        assertThrows(IllegalArgumentException.class,
                () -> new SerialNumber("01234567891011", "ABC12336789876543212345", "B001", LocalDate.of(2027,1,1)));
    }

    @Test
    void shouldAcceptSerialWithExactly20Characters() {
        var sn = new SerialNumber("01234567891011", "A".repeat(20), "B001", LocalDate.of(2027,1,1));
        assertEquals(20, sn.serial().length());
    }

    @Test
    void shouldRejectEmptyBatch(){
        assertThrows(IllegalArgumentException.class,
                () -> new SerialNumber("01234567891011", "123142342345", "", LocalDate.of(2027,1,1)));
    }

    @Test
    void shouldRejectNullExpiry(){
        assertThrows(IllegalArgumentException.class,
                () -> new SerialNumber("01234567891011", "123142342345", "B001", null));
    }
}
