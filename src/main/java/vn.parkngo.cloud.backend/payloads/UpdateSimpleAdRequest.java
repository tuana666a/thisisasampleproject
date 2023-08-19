package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Getter
@Setter
public class UpdateSimpleAdRequest {
    @NotEmpty
    private String title;

    private String content;

    private String previewImageFileId;

    private String iconFileId;

    private String link;

    private List<String> links;

    @NotNull
    @Min(0)
    private Long startAt;

    @NotNull
    @Min(0)
    private Long endAt;

    private Integer placement;

    private String targetEndUser;
}
