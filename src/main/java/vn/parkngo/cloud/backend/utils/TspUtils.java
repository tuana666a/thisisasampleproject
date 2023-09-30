package vn.parkngo.cloud.backend.utils;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import lombok.Getter;
import org.springframework.stereotype.Component;
import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;
import vn.parkngo.cloud.backend.constants.ParkingHistoryType;
import vn.parkngo.cloud.backend.constants.ParkingVehicleType;

import java.util.UUID;

@Component
@Getter
public class TspUtils {
    private final BiMap<String, Integer> mapVehicleType;
    private final BiMap<String, Integer> mapHistoryType;
    private final BiMap<Boolean, Integer> mapUserVehicleIsDisabled;

    public TspUtils() {
        mapVehicleType = HashBiMap.create();
        mapVehicleType.put("MOTORBIKE", ParkingVehicleType.PETROL_MOTORBIKE);
        mapVehicleType.put("CAR", ParkingVehicleType.PETROL_CAR);

        mapHistoryType = HashBiMap.create();
        mapHistoryType.put("IN", ParkingHistoryType.IN);
        mapHistoryType.put("OUT", ParkingHistoryType.OUT);

        mapUserVehicleIsDisabled = HashBiMap.create();
        mapUserVehicleIsDisabled.put(true, ParkingCardActivateStatus.DE_ACTIVATED);
        mapUserVehicleIsDisabled.put(false, ParkingCardActivateStatus.ACTIVATED);
    }

    public static String genTspUserVehicleId() {
        return UUID.randomUUID().toString();
    }
}
