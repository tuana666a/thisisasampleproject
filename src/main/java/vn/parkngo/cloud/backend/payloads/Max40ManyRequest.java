package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

@Getter
@Setter
public class Max40ManyRequest<T> {
    @NotNull
    @Size(min = 1, max = 40)
    @Valid
    private List<T> data;
}
