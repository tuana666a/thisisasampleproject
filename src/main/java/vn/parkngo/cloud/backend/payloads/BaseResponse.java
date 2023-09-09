package vn.parkngo.cloud.backend.payloads;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BaseResponse<T> {
    private Boolean success;
    private Integer code;
    private String message;
    private Object error;
    private Integer page;
    private Integer size;
    private final Long timestamp;
    private T data;

    public BaseResponse() {
        this.timestamp = System.currentTimeMillis();
    }

    public static <T1> BaseResponse<T1> success(T1 data) {
        return new BaseResponse<T1>().ok(data).code(0).message("OK");
    }

    public static <T1> BaseResponse<T1> success() {
        return new BaseResponse<T1>().ok().code(0).message("OK");
    }

    public static <T1> BaseResponse<T1> failed(Object data) {
        return new BaseResponse<T1>().nok(data);
    }

    public static <T1> BaseResponse<T1> failed() {
        return new BaseResponse<T1>().nok();
    }

    public BaseResponse<T> ok() {
        this.success = true;
        return this;
    }

    public BaseResponse<T> ok(T data) {
        this.success = true;
        this.data = data;
        return this;
    }

    public BaseResponse<T> nok() {
        this.success = false;
        return this;
    }

    public BaseResponse<T> nok(Object data) {
        this.success = false;
        this.error = data;
        return this;
    }

    public BaseResponse<T> data(T data) {
        this.data = data;
        return this;
    }

    public BaseResponse<T> error(Object data) {
        this.error = data;
        return this;
    }

    public BaseResponse<T> code(Integer code) {
        this.code = code;
        return this;
    }

    public BaseResponse<T> message(String message) {
        this.message = message;
        return this;
    }

    public BaseResponse<T> page(int page) {
        this.page = page;
        return this;
    }

    public BaseResponse<T> size(int size) {
        this.size = size;
        return this;
    }
}
