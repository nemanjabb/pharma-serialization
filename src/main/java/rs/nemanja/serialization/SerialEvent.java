package rs.nemanja.serialization;

import java.time.Instant;

public sealed interface SerialEvent {
    SerialNumber sn();
    record Commissioned(SerialNumber sn, Instant at) implements SerialEvent{}
    record Decommissioned(SerialNumber sn, Instant at, String reason) implements SerialEvent{}
    record Destroyed (SerialNumber sn, Instant at) implements SerialEvent{}
    record Exported(SerialNumber sn, Instant at, String country) implements SerialEvent{}
}
