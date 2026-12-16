package rs.nemanja.serialization;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public sealed interface SerialEvent {
    SerialNumber sn();
    record Commissioned(SerialNumber sn, Instant at) implements SerialEvent{}
    record Decommissioned(SerialNumber sn, Instant at, String reason) implements SerialEvent{}
    record Destroyed (SerialNumber sn, Instant at) implements SerialEvent{}
    record Exported(SerialNumber sn, Instant at, String country) implements SerialEvent{}

    default String serialValue() {
        return this.sn().serial();
    }

    static SerialEvent commissioned(SerialNumber sn) {
        return new Commissioned(sn, Instant.now());
    }


}
