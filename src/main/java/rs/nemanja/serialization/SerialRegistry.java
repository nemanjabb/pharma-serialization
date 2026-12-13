package rs.nemanja.serialization;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SerialRegistry {

    private final Map<SerialNumber, SerialStatus> statuses = new HashMap<>();

    public void commission(SerialNumber sn) {
        if(statuses.containsKey(sn)) {
            throw new IllegalStateException("Sn already exists " + sn.serial());
        }

        statuses.put(sn, SerialStatus.COMMISSIONED);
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
    }

    public List<SerialNumber> findByBatch(String batch) {
        return statuses.keySet().stream().filter( sn -> sn.batch().equals(batch)).toList();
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

}
