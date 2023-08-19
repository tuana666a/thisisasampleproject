package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

@Getter
@Setter
public class ManyRequest<T> {
    @NotNull
    @Size(min = 1, max = 10)
    @Valid
    private List<T> data;
}
