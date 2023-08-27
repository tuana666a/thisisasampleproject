package vn.parkngo.cloud.backend.libs.automapper.interfaces;

import vn.parkngo.cloud.backend.libs.automapper.exceptions.MissingTypeException;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.NoTypeMapperFoundException;

public interface FieldMapper {
    void map(Object i, Object o) throws NoTypeMapperFoundException, MissingTypeException;
}
