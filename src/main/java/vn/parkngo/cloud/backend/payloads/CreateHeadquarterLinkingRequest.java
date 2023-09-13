package vn.parkngo.cloud.backend.payloads;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateHeadquarterLinkingRequest {
    @NotBlank
    private String id1;
    @NotBlank
    private String id2;
}
