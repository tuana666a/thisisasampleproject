package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EndUserAccountResponse {
    private String id;

    private String username;
    private String googleId;
    private String facebookId;
    private String phoneNumber;
    private String email;

    private String name;
    private String fullName;
    private String address;

    private String citizenIdCardFileId1;
    private String citizenIdCardFileId2;

    private String avatarFileId;

    private String headquarterId;
    private String parkingStationId;

    private Boolean isDeleted;
    private Boolean isDisabled;

    private Integer level;

    private Long createdAt;
    private Long updatedAt;
}
