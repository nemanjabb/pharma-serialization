package rs.nemanja.serialization;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class SerialRegistry {

    private final Map<SerialNumber, SerialStatus> statuses = new HashMap<>();
    private final List<SerialEvent> events = new ArrayList<>();

    public void commission(SerialNumber sn) {
        if(statuses.containsKey(sn)) {
            throw new IllegalStateException("Sn already exists " + sn.serial());
        }

        statuses.put(sn, SerialStatus.COMMISSIONED);
        events.add(new SerialEvent.Commissioned(sn, Instant.now()));
    }

    public SerialStatus getStatus(SerialNumber sn) {
        var status = statuses.get(sn);
        if (status == null) {
            throw new IllegalStateException("Serial Number does not exist " + sn.serial());
        }

        return status;
    }

    public void changeStatus(SerialNumber sn, SerialStatus newStatus) {
        var currentStatus = getStatus(sn);
        if (!isStatusTransitionAllowed(currentStatus, newStatus)) {
            throw new IllegalStateException("Transition " + currentStatus + " -> " + newStatus + " not allowed");
        }
        statuses.put(sn, newStatus);

        var now = Instant.now();
        events.add(
                switch (newStatus) {
                    case COMMISSIONED -> new SerialEvent.Commissioned(sn, now);
                    case DECOMMISSIONED -> new SerialEvent.Decommissioned(sn, now, "bad printing");
                    case EXPORTED -> new SerialEvent.Exported(sn, now, "Serbia");
                    case DESTROYED -> new SerialEvent.Destroyed(sn, now);
                }
        );
    }

    public List<SerialNumber> findByBatch(String batch) {
        return statuses.keySet().stream().filter( sn -> sn.batch().equals(batch)).toList();
    }

    public String describe(SerialEvent event) {

        return switch (event) {
            case SerialEvent.Commissioned(SerialNumber sn, _) -> "Commissioned sn: " + sn.serial();
            case SerialEvent.Decommissioned(SerialNumber sn,_, _) -> "Decommissioned sn: " + sn.serial();
            case SerialEvent.Destroyed(SerialNumber sn, _) -> "Destroyed sn: " + sn.serial();
            case SerialEvent.Exported(SerialNumber sn, _, _) -> "Exported sn: " + sn.serial();
        };
    }

    private boolean isStatusTransitionAllowed(SerialStatus currentStatus, SerialStatus newStatus) {

        return switch (currentStatus) {
            case COMMISSIONED -> newStatus == SerialStatus.DECOMMISSIONED
                    || newStatus == SerialStatus.DESTROYED
                    || newStatus == SerialStatus.EXPORTED;
            case DECOMMISSIONED -> newStatus == SerialStatus.COMMISSIONED
                    || newStatus == SerialStatus.DESTROYED;
            case DESTROYED, EXPORTED -> false;
        };
    }

    public Optional<SerialNumber> findBySerial(String serial) {
        return statuses.keySet().stream().filter( sn -> sn.serial().equals(serial)).findFirst();
    }

    public Map<SerialStatus, Long> countByStatus() {
        return statuses.values().stream()
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
    }

    public Map<Boolean, List<SerialNumber>> partitionByExpired() {
        return statuses.keySet().stream()
                .collect(Collectors.partitioningBy(SerialNumber::isExpired));
    }


    public List<SerialEvent> historyOf(SerialNumber sn) {
        return events.stream()
                .filter(e -> e.sn().equals(sn))
                .toList();
    }

    public List<String> allBatches() {
        return statuses.keySet().stream()
                .map(SerialNumber::batch)
                .distinct()
                .sorted()
                .toList();
    }

}
