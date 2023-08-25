package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.LinkedHashMap;

@Getter
@Setter
public class UpdateNotificationRequest {
    private String title;
    private String body;
    private LinkedHashMap data;
    @Size(min = 1)
    @Size(max = 200)
    private String image; // image url
    private String targetEndUser;
    @NotNull
    private Long notifyAt;
}
