package vn.parkngo.cloud.backend.payloads;

import lombok.Getter;
import lombok.Setter;
import org.springframework.validation.FieldError;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
public class InvalidRequestBodyResponse {
    private List<FieldErrorResponse> fields;

    public InvalidRequestBodyResponse(List<FieldError> fieldErrorList) {
        this.fields = fieldErrorList.stream().map(x -> new FieldErrorResponse(x.getField(), x.getDefaultMessage())).collect(Collectors.toList());
    }
}
