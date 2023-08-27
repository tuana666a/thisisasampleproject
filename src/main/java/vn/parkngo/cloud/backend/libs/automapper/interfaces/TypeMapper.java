package vn.parkngo.cloud.backend.libs.automapper.interfaces;

import vn.parkngo.cloud.backend.libs.automapper.exceptions.MissingTypeException;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.NoTypeMapperFoundException;

public interface TypeMapper<I, O> {
    O map(I i, O o) throws MissingTypeException, NoTypeMapperFoundException;
}
