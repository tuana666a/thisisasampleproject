package vn.parkngo.cloud.backend.utils;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import vn.parkngo.cloud.backend.constants.ParkingCardActivateStatus;
import vn.parkngo.cloud.backend.constants.ParkingHistoryType;
import vn.parkngo.cloud.backend.constants.ParkingVehicleType;

public class TspMapperUtils {
    public static BiMap<String, Integer> vehicleType = HashBiMap.create();
    ;
    public static BiMap<String, Integer> historyType = HashBiMap.create();
    ;
    public static BiMap<Boolean, Integer> uvIsDisabled = HashBiMap.create();
    ;

    static {
        vehicleType.put("MOTORBIKE", ParkingVehicleType.PETROL_MOTORBIKE);
        vehicleType.put("CAR", ParkingVehicleType.PETROL_CAR);
        //
        historyType.put("IN", ParkingHistoryType.IN);
        historyType.put("OUT", ParkingHistoryType.OUT);
        //
        uvIsDisabled.put(true, ParkingCardActivateStatus.DE_ACTIVATED);
        uvIsDisabled.put(false, ParkingCardActivateStatus.ACTIVATED);
    }
}
