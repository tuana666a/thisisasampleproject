package vn.parkngo.cloud.automapper.exceptions;

import lombok.Getter;

@Getter
public class ZeroArgumentsConstructorNotFoundException extends AutoMapperException {
    private final Class<?> klass;

    public ZeroArgumentsConstructorNotFoundException(Class<?> klass) {
        super("Zero arguments constructor not found for class " + klass.getName());
        this.klass = klass;
    }

}
