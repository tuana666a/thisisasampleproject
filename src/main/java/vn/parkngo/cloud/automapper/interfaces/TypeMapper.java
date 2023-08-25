package vn.parkngo.cloud.automapper.interfaces;

import vn.parkngo.cloud.automapper.exceptions.MissingTypeException;
import vn.parkngo.cloud.automapper.exceptions.NoTypeMapperFoundException;

public interface TypeMapper<I, O> {
    O map(I i, O o) throws MissingTypeException, NoTypeMapperFoundException;
}
