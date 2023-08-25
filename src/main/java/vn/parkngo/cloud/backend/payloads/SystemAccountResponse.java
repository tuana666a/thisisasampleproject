package vn.parkngo.cloud.backend.payloads;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor

public class SystemAccountResponse {
    private String id;

    private String username;

    private Boolean isDeleted;

    private Boolean isDisabled;

    private Long createdAt;

    private Long updatedAt;
}
