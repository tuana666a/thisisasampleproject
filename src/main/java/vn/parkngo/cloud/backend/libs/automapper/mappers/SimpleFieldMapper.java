package vn.parkngo.cloud.backend.libs.automapper.mappers;

import vn.parkngo.cloud.backend.libs.automapper.configs.AutoMapperOpts;
import vn.parkngo.cloud.backend.libs.automapper.db.TypeConverterDb;
import vn.parkngo.cloud.backend.libs.automapper.db.TypeMapperDb;
import vn.parkngo.cloud.backend.libs.automapper.db.ZeroArgsConstructorDb;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.MissingTypeException;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.NoTypeMapperFoundException;
import vn.parkngo.cloud.backend.libs.automapper.exceptions.ZeroArgumentsConstructorNotFoundException;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.FieldMapper;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.TypeConverter;

import java.lang.reflect.Field;

public class SimpleFieldMapper implements FieldMapper {
    protected final TypeMapperDb typeMapperDb;
    protected final TypeConverterDb typeConverterDb;
    protected final ZeroArgsConstructorDb zeroArgsConstructorDb;
    protected Field inputField;
    protected Field outputField;
    protected AutoMapperOpts opts;

    public SimpleFieldMapper() {
        this(TypeMapperDb.getInstance(), TypeConverterDb.getInstance(), ZeroArgsConstructorDb.getInstance());
    }

    public SimpleFieldMapper(TypeMapperDb typeMapperDb, TypeConverterDb typeConverterDb, ZeroArgsConstructorDb zeroArgsConstructorDb) {
        this.typeMapperDb = typeMapperDb;
        this.typeConverterDb = typeConverterDb;
        this.zeroArgsConstructorDb = zeroArgsConstructorDb;
        this.opts = AutoMapperOpts.DEFAULT;
    }

    public SimpleFieldMapper in(Field in) {
        this.inputField = in;
        return this;
    }

    public SimpleFieldMapper out(Field out) {
        this.outputField = out;
        return this;
    }

    public SimpleFieldMapper opts(AutoMapperOpts opts) {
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
                converter = new SimpleObjectMapper(typeMapperDb, typeConverterDb, zeroArgsConstructorDb).opts(opts).parse(inputField.getType(), outputField.getType());
            }

            Object outputValue = converter.convert(inputValue);
            outputField.set(outputObject, outputValue);
        } catch (IllegalAccessException | ZeroArgumentsConstructorNotFoundException e) {
            e.printStackTrace();
        }
    }

}
