package rs.nemanja.serialization;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

public class SerialRegistry {

    private final SequencedMap<SerialNumber, SerialStatus> statuses = new LinkedHashMap<>();
    private final List<SerialEvent> events = new ArrayList<>();

    public void commission(SerialNumber sn) {
        if(statuses.containsKey(sn)) {
            throw new IllegalStateException("Sn already exists " + sn.serial());
        }

        statuses.put(sn, SerialStatus.COMMISSIONED);
        events.add(SerialEvent.commissioned(sn));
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

    public List<SerialNumber> sortedByExpiry() {
        return statuses.keySet().stream().sorted(Comparator.comparing(SerialNumber::expiry)).toList();
    }

    public List<SerialNumber> sortedByBatchThenSerial() {
        return statuses.keySet().stream().sorted(Comparator.comparing(SerialNumber::batch).thenComparing(SerialNumber::serial)).toList();
    }

    public Map<String, Integer> countByBatch(){
        Map<String, Integer> retVal = new HashMap<>();
        for(SerialNumber sn : statuses.keySet()) {
            retVal.merge(sn.batch(), 1, Integer::sum);
        }
        return retVal;
    }

    public List<SerialEvent> allEvents(){
        return events.stream().toList();
    }

    public List<SerialNumber> expiringWithin(int days) {
        return statuses.keySet().stream().filter( sn -> sn.expiresWithin(days) ).sorted(Comparator.comparing(SerialNumber::expiry)).toList();
    }

    public Map<String, String> serialsPerBatchAsText() {
        return statuses.keySet().stream().collect(toMap(SerialNumber::batch, SerialNumber::serial,(a,b) -> a + ", " + b));
    }

    public Optional<SerialNumber> firstCommissioned() {
        return Optional.ofNullable(statuses.firstEntry()).map(Map.Entry::getKey);
    }

    public Optional<SerialNumber> lastCommissioned() {
        return Optional.ofNullable(statuses.lastEntry()).map(Map.Entry::getKey);
    }

    public Map<String, LocalDate> earliestExpiryByBatch() {
        return statuses.keySet().stream()
                .collect(toMap(
                        SerialNumber::batch,
                        SerialNumber::expiry,
                        (a, b) -> a.isBefore(b) ? a:b));
    }

}
