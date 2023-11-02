package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Op<T> {
    private Integer type;
    private Long timestamp;
    private T object;

    public static class Type {
        public static final int INSERT = 0;
        public static final int CREATE = INSERT;
        public static final int UPDATE = 1;
        public static final int DELETE = 2;
    }
}
