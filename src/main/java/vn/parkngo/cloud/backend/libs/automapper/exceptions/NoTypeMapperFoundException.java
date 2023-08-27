package vn.parkngo.cloud.backend.libs.automapper.exceptions;

public class NoTypeMapperFoundException extends AutoMapperException {
    public NoTypeMapperFoundException(String in, String out) {
        super(String.format("%s::%s", in, out));
    }
}
