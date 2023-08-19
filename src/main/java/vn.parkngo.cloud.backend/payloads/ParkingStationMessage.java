package vn.parkngo.cloud.backend.payloads;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Getter
@Setter

public class ParkingStationMessage {
    private String id;
    private String parkingStationCode;

    private String name;
    private String address;
    private String mapUrl;
    private @Deprecated String avatarUrl;
    private @Deprecated String parkingStationImageUrl;

    private Double latitude;
    private Double longitude;

    private Long maxNumVehicles;
    private Long maxNumPetrolMotorbikes;
    private Long maxNumElectricMotorbikes;
    private Long maxNumPetrolCars;
    private Long maxNumElectricCars;

    private @Deprecated Long currentNumVehicles;
    private @Deprecated Long currentNumPetrolMotorbikes;
    private @Deprecated Long currentNumElectricMotorbikes;
    private @Deprecated Long currentNumPetrolCars;
    private @Deprecated Long currentNumElectricCars;

    private String parkingFeeUnit;

    private Double dailyParkingFee;
    private Double dailyPetrolMotorbikeParkingFee;
    private Double dailyElectricMotorbikeParkingFee;
    private Double dailyPetrolCarParkingFee;
    private Double dailyElectricCarParkingFee;

    private Double monthlyParkingFee;
    private Double monthlyPetrolMotorbikeParkingFee;
    private Double monthlyElectricMotorbikeParkingFee;
    private Double monthlyPetrolCarParkingFee;
    private Double monthlyElectricCarParkingFee;

    private Long maxNumMonthlyParkingCards;
    private Long maxNumDailyParkingCards;

    private Long currentNumMonthlyParkingCards;
    private Long currentNumDailyParkingCards;
    private Long currentNumActivatedMonthlyParkingCards;
    private Long currentNumActivatedDailyParkingCards;
    private Long currentNumActivatedParkingCards;
    private Long currentNumInParkingStationParkingCards;
    private Long currentNumOutParkingStationParkingCards;

    private Integer openTime;
    private Integer closedTime;

    private Double rating;

    private String headquarterId;

    private String softwareAccountId;

    private Long createdAt;
    private Long updatedAt;
}
