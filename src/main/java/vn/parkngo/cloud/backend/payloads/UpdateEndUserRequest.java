package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateEndUserRequest {
    private String phoneNumber;

    private String email;

    private String name;

    private String fullName;

    private String address;
}
