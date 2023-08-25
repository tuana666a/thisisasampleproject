package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;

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
