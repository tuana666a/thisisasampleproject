package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Deprecated
public class HeadquarterUserAccountResponse {
    private String id;

    private String username;
    private String phoneNumber;
    private String email;

    private String name;
    private String fullName;
    private String address;

    private String headquarterId;
    private String avatarFileId;

    private Boolean isDeleted;
    private Boolean isDisabled;

    private Long createdAt;
    private Long updatedAt;
}
