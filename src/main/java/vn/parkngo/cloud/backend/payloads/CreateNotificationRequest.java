package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateNotificationRequest {
    private String title;
    private String body;
    private Object data;
    @Size(min = 1)
    @Size(max = 200)
    private String image; // image url
    private String targetEndUser;
    @NotNull
    private Long notifyAt;
}
