package vn.parkngo.cloud.backend.payloads;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class KeyValueResponse {
    private String key;
    private Object value;
}
