package vn.parkngo.cloud.backend.payloads;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ManyRequest<T> {
    @NotNull
    @Size(min = 1, max = 10)
    @Valid
    private List<T> data;
}
