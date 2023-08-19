package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PageableResponse<T> extends BaseResponse<T> {
    private Integer page;
    private Integer size;

    public PageableResponse<T> page(int page) {
        this.page = page;
        return this;
    }

    public PageableResponse<T> size(int size) {
        this.size = size;
        return this;
    }
}
