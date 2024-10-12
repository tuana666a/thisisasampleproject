package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CreateSimpleAdRequest {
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
