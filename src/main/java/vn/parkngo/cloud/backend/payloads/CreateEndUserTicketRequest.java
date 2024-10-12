package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateEndUserTicketRequest {
    private String title;
    private String content;

    @NotNull
    private Integer type;

    private String endUserPhoneNumber;
    private String image;
}
