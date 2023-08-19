package vn.parkngo.cloud.backend.utils;

import vn.parkngo.cloud.backend.constants.ParkingVehicleType;
import vn.parkngo.cloud.backend.models.Headquarter;
import vn.parkngo.cloud.backend.models.ParkingStation;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class ParkingFeeUtils {
    private Map<Integer, Function<ParkingStation, Double>> monthlyParkingStationMappers;
    private Map<Integer, Function<ParkingStation, Double>> dailyParkingStationMappers;
    private Map<Integer, Function<Headquarter, Double>> monthlyHeadquarterMappers;
    private Map<Integer, Function<Headquarter, Double>> dailyHeadquarterMappers;

    @PostConstruct
    private void postConstruct() {
        this.monthlyParkingStationMappers = new HashMap<>();
        this.monthlyParkingStationMappers.put(ParkingVehicleType.PETROL_MOTORBIKE, ParkingStation::getMonthlyPetrolMotorbikeParkingFee);
        this.monthlyParkingStationMappers.put(ParkingVehicleType.PETROL_CAR, ParkingStation::getMonthlyPetrolCarParkingFee);
        this.monthlyParkingStationMappers.put(ParkingVehicleType.ELECTRIC_MOTORBIKE, ParkingStation::getMonthlyElectricMotorbikeParkingFee);
        this.monthlyParkingStationMappers.put(ParkingVehicleType.ELECTRIC_CAR, ParkingStation::getMonthlyElectricCarParkingFee);

        this.dailyParkingStationMappers = new HashMap<>();
        this.dailyParkingStationMappers.put(ParkingVehicleType.PETROL_MOTORBIKE, ParkingStation::getDailyPetrolMotorbikeParkingFee);
        this.dailyParkingStationMappers.put(ParkingVehicleType.PETROL_CAR, ParkingStation::getDailyPetrolCarParkingFee);
        this.dailyParkingStationMappers.put(ParkingVehicleType.ELECTRIC_MOTORBIKE, ParkingStation::getDailyElectricMotorbikeParkingFee);
        this.dailyParkingStationMappers.put(ParkingVehicleType.ELECTRIC_CAR, ParkingStation::getDailyElectricCarParkingFee);

        this.monthlyHeadquarterMappers = new HashMap<>();
        this.monthlyHeadquarterMappers.put(ParkingVehicleType.PETROL_MOTORBIKE, Headquarter::getMonthlyPetrolMotorbikeParkingFee);
        this.monthlyHeadquarterMappers.put(ParkingVehicleType.PETROL_CAR, Headquarter::getMonthlyPetrolCarParkingFee);
        this.monthlyHeadquarterMappers.put(ParkingVehicleType.ELECTRIC_MOTORBIKE, Headquarter::getMonthlyElectricMotorbikeParkingFee);
        this.monthlyHeadquarterMappers.put(ParkingVehicleType.ELECTRIC_CAR, Headquarter::getMonthlyElectricCarParkingFee);

        this.dailyHeadquarterMappers = new HashMap<>();
        this.dailyHeadquarterMappers.put(ParkingVehicleType.PETROL_MOTORBIKE, Headquarter::getDailyPetrolMotorbikeParkingFee);
        this.dailyHeadquarterMappers.put(ParkingVehicleType.PETROL_CAR, Headquarter::getDailyPetrolCarParkingFee);
        this.dailyHeadquarterMappers.put(ParkingVehicleType.ELECTRIC_MOTORBIKE, Headquarter::getDailyElectricMotorbikeParkingFee);
        this.dailyHeadquarterMappers.put(ParkingVehicleType.ELECTRIC_CAR, Headquarter::getDailyElectricCarParkingFee);
    }

    public Double getMonthlyParkingStationParkingFee(ParkingStation x, Integer vehicleType) {
        Function<ParkingStation, Double> getter = this.monthlyParkingStationMappers.get(vehicleType);
        if (getter == null) {
            throw new NullPointerException("getter");
        }
        return getter.apply(x);
    }

    public Double getDailyParkingStationParkingFee(ParkingStation x, Integer vehicleType) {
        Function<ParkingStation, Double> getter = this.dailyParkingStationMappers.get(vehicleType);
        if (getter == null) {
            throw new NullPointerException("getter");
        }
        return getter.apply(x);
    }

    public Double getMonthlyHeadquarterParkingFee(Headquarter x, Integer vehicleType) {
        Function<Headquarter, Double> getter = this.monthlyHeadquarterMappers.get(vehicleType);
        if (getter == null) {
            throw new NullPointerException("getter");
        }
        return getter.apply(x);
    }

    public Double getDailyHeadquarterParkingFee(Headquarter x, Integer vehicleType) {
        Function<Headquarter, Double> getter = this.dailyHeadquarterMappers.get(vehicleType);
        if (getter == null) {
            throw new NullPointerException("getter");
        }
        return getter.apply(x);
    }
}
