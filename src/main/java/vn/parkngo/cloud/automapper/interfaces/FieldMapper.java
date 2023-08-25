package vn.parkngo.cloud.automapper.interfaces;

import vn.parkngo.cloud.automapper.exceptions.MissingTypeException;
import vn.parkngo.cloud.automapper.exceptions.NoTypeMapperFoundException;

public interface FieldMapper {
    void map(Object i, Object o) throws NoTypeMapperFoundException, MissingTypeException;
}
