package vn.parkngo.cloud.automapper.interfaces;

import vn.parkngo.cloud.automapper.exceptions.MissingTypeException;
import vn.parkngo.cloud.automapper.exceptions.NoTypeMapperFoundException;

public interface TypeConverter<I, O> {
    O convert(I i) throws NoTypeMapperFoundException, MissingTypeException;
}
