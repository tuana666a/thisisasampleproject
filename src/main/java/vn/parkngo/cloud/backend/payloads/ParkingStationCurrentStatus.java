package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ParkingStationCurrentStatus {
    private String id;
    private Long maxNumVehicles;
    private Long maxNumPetrolMotorbikes;
    private Long maxNumElectricMotorbikes;
    private Long maxNumPetrolCars;
    private Long maxNumElectricCars;

    private Long currentNumVehicles;
    private Long currentNumPetrolMotorbikes;
    private Long currentNumElectricMotorbikes;
    private Long currentNumPetrolCars;
    private Long currentNumElectricCars;

    private Long maxNumMonthlyParkingCards;
    private Long maxNumDailyParkingCards;

    private Long currentNumInParkingStationParkingCards;
    private Long currentNumOutParkingStationParkingCards;
    private Long currentNumMonthlyParkingCards;
    private Long currentNumDailyParkingCards;
    private Long currentNumActivatedMonthlyParkingCards;
    private Long currentNumActivatedDailyParkingCards;

    private Long currentNumTspDevices = 0L;
    private Long currentNumTspInactiveDevices = 0L;
    private Long currentNumTspActiveDevices = 0L;
    private Long currentNumCameras = 0L;
    private Long currentNumComputers = 0L;
}
