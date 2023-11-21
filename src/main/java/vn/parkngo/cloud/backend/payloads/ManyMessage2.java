package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ManyMessage2<T> extends ManyMessage<T> {
    private String parkingStationId;
    private String headquarterId;
}
