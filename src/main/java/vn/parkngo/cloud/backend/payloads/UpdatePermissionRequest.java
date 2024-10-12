package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UpdatePermissionRequest {
    private String nameSpace;

    private String nameSpaceId;

    @NotBlank
    private String accountId;

    @NotBlank
    private String action;

    @NotBlank
    private String resourceType;

    private String resource;
}
