package vn.parkngo.cloud.backend.libs.automapper.interfaces;

import vn.parkngo.cloud.backend.libs.automapper.exceptions.MissingTypeException;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.NoTypeMapperFoundException;

public interface TypeConverter<I, O> {
    O convert(I i) throws NoTypeMapperFoundException, MissingTypeException;
}
