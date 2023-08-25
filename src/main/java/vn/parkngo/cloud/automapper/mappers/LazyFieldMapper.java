package vn.parkngo.cloud.automapper.mappers;

import vn.parkngo.cloud.automapper.configs.AutoMapperOpts;
import vn.parkngo.cloud.automapper.db.TypeConverterDb;
import vn.parkngo.cloud.automapper.db.TypeMapperDb;
import vn.parkngo.cloud.automapper.db.ZeroArgsConstructorDb;
import vn.parkngo.cloud.automapper.exceptions.MissingTypeException;
import vn.parkngo.cloud.automapper.exceptions.NoTypeMapperFoundException;
import vn.parkngo.cloud.automapper.exceptions.ZeroArgumentsConstructorNotFoundException;
import vn.parkngo.cloud.automapper.interfaces.FieldMapper;
import vn.parkngo.cloud.automapper.interfaces.TypeConverter;

import java.lang.reflect.Field;

public class LazyFieldMapper implements FieldMapper {
    protected final TypeMapperDb typeMapperDb;
    protected final TypeConverterDb typeConverterDb;
    protected final ZeroArgsConstructorDb zeroArgsConstructorDb;
    protected Field inputField;
    protected Field outputField;
    protected AutoMapperOpts opts;

    public LazyFieldMapper() {
        this(TypeMapperDb.getInstance(), TypeConverterDb.getInstance(), ZeroArgsConstructorDb.getInstance());
    }

    public LazyFieldMapper(TypeMapperDb typeMapperDb, TypeConverterDb typeConverterDb, ZeroArgsConstructorDb zeroArgsConstructorDb) {
        this.typeMapperDb = typeMapperDb;
        this.typeConverterDb = typeConverterDb;
        this.zeroArgsConstructorDb = zeroArgsConstructorDb;
        this.opts = AutoMapperOpts.DEFAULT;
    }

    public LazyFieldMapper in(Field in) {
        this.inputField = in;
        return this;
    }

    public LazyFieldMapper out(Field out) {
        this.outputField = out;
        return this;
    }

    public LazyFieldMapper opts(AutoMapperOpts opts) {
        this.opts = opts;
        return this;
    }

    @Override
    public void map(Object inputObject, Object outputObject) throws NoTypeMapperFoundException, MissingTypeException {
        assert inputObject != null;
        assert outputObject != null;
        inputField.setAccessible(true);
        outputField.setAccessible(true);
        try {
            Object inputValue = this.inputField.get(inputObject);

            if (inputValue == null) {
                if (opts.allowNull) {
                    outputField.set(outputObject, null);
                }
                return;
            }

            if (inputField.getType().equals(outputField.getType())) {
                // require same type
                outputField.set(outputObject, inputValue);
                return;
            }

            TypeConverter converter = this.typeConverterDb.get(inputField.getType(), outputField.getType());

            if (converter == null) {
                converter = new LazyObjectAutoMapper(typeMapperDb, typeConverterDb, zeroArgsConstructorDb).opts(opts).parse(inputField.getType(), outputField.getType());
            }

            Object outputValue = converter.convert(inputValue);
            outputField.set(outputObject, outputValue);
        } catch (IllegalAccessException | ZeroArgumentsConstructorNotFoundException e) {
            e.printStackTrace();
        }
    }

}
