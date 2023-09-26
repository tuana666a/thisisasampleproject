package vn.parkngo.cloud.backend.controllers;

import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.connector.ClientAbortException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import vn.parkngo.cloud.backend.exceptions.NeedPermissionException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import ai.techpro.springframework.data.mongodb.query.exceptions.QueryResolverException;
import vn.parkngo.cloud.backend.payloads.BaseResponse;
import vn.parkngo.cloud.backend.payloads.InvalidRequestBodyResponse;

import javax.servlet.http.HttpServletRequest;
import javax.validation.ConstraintViolationException;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.stream.Collectors;

@ControllerAdvice
@Slf4j
public class ExceptionController {
    @ExceptionHandler
    public ResponseEntity<?> Exception(Exception e, HttpServletRequest request) {
        log.error(String.join(" ", request.getMethod(), request.getRequestURI()), e);
        return ResponseEntity.status(500).build();
    }

    @ExceptionHandler
    public void ClientAbortException(ClientAbortException e, HttpServletRequest request) {
        log.warn(String.join(" ", request.getMethod(), request.getRequestURI(), e.getMessage()));
    }

    @ExceptionHandler
    public ResponseEntity<?> SafeException(SafeException e) {
        return ResponseEntity.ok(e.toResponse());
    }

    @ExceptionHandler // invalid @RequestParam or @PathVariable
    public ResponseEntity<BaseResponse<?>> ConstraintViolationException(ConstraintViolationException e) {
        List<String> body = e.getConstraintViolations()
                .stream()
                .map(x -> String.join(" ", x.getPropertyPath().toString(), x.getMessage()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(BaseResponse.failed(body).message("INVALID_PARAMS"));
    }

    @ExceptionHandler // invalid @RequestBody
    public ResponseEntity<BaseResponse<?>> MethodArgumentNotValidException(MethodArgumentNotValidException e) {
        InvalidRequestBodyResponse data = new InvalidRequestBodyResponse(e.getBindingResult().getFieldErrors());
        return ResponseEntity.ok(BaseResponse.failed(data).message("INVALID_REQUEST_BODY"));
    }

    @ExceptionHandler // Content-Type is not supported
    public ResponseEntity<BaseResponse<?>> HttpMediaTypeNotSupportedException(HttpMediaTypeNotSupportedException e) {
        return ResponseEntity.badRequest().body(BaseResponse.failed(e.getSupportedMediaTypes()).message("INVALID_CONTENT_TYPE"));
    }

    @ExceptionHandler
    public ResponseEntity<BaseResponse<?>> MissingServletRequestParameterException(MissingServletRequestParameterException e) {
        return ResponseEntity.ok(BaseResponse.failed(e.getParameterName()).message("MISSING_QUERY_PARAMS"));
    }

    @ExceptionHandler
    public ResponseEntity<BaseResponse<?>> UnsupportedEncodingException(UnsupportedEncodingException e) {
        return ResponseEntity.badRequest().body(BaseResponse.failed().message(e.getMessage()));
    }

    @ExceptionHandler
    public ResponseEntity<BaseResponse<?>> NeedPermissionException(NeedPermissionException e) {
        return ResponseEntity.ok(BaseResponse.failed(e.getList()).message(e.getMessage()));
    }

    @ExceptionHandler
    public ResponseEntity<BaseResponse<?>> MismatchInputException(MismatchedInputException e) {
        return ResponseEntity.ok(BaseResponse.failed(e.getTargetType().getSimpleName()).message("MISMATCH_REQUEST_BODY"));
    }

    @ExceptionHandler
    public ResponseEntity<BaseResponse<?>> HttpMessageNotReadableException(HttpMessageNotReadableException e) {
        return ResponseEntity.ok(BaseResponse.failed(e.getMessage()).message("INVALID_REQUEST_BODY"));
    }

    @ExceptionHandler
    public ResponseEntity<BaseResponse<?>> HttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.ok(BaseResponse.failed(e.getSupportedMethods()).message("ALLOW_METHODS"));
    }

    @ExceptionHandler
    public ResponseEntity<BaseResponse<?>> HttpMessageConversionException(HttpMessageConversionException e) {
        return ResponseEntity.ok(BaseResponse.failed().message(e.getMessage()));
    }

    @ExceptionHandler
    public ResponseEntity<?> MethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    @ExceptionHandler
    public ResponseEntity<BaseResponse<?>> MaxUploadSizeExceededException(MaxUploadSizeExceededException e) {
        return ResponseEntity.ok(BaseResponse.failed(e.getMaxUploadSize()).message("MAX_UPLOAD_SIZE_EXCEEDED"));
    }

    @ExceptionHandler // missing request param form data, query params
    public ResponseEntity<BaseResponse<?>> MissingServletRequestPartException(MissingServletRequestPartException e) {
        return ResponseEntity.ok(BaseResponse.failed(e.getRequestPartName()).message("MISSING_SERVLET_REQUEST_PART"));
    }

    @ExceptionHandler
    public ResponseEntity<BaseResponse<?>> QueryException(QueryResolverException e) {
        return ResponseEntity.ok(BaseResponse.failed(e.getMessage()).message("QUERY_EXCEPTION"));
    }
}
