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
import vn.parkngo.cloud.backend.libs.automapper.interfaces.TypeMapper;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

public class SimpleObjectMapper<I, O> implements TypeMapper<I, O>, TypeConverter<I, O> {
    private final TypeMapperDb typeMapperDb;
    private final TypeConverterDb typeConverterDb;
    private final ZeroArgsConstructorDb zeroArgsConstructorDb;
    private Class<O> outputClass;
    private List<FieldMapper> fieldMappers;
    private AutoMapperOpts opts;

    public SimpleObjectMapper() {
        this(TypeMapperDb.getInstance(), TypeConverterDb.getInstance(), ZeroArgsConstructorDb.getInstance());
    }

    public SimpleObjectMapper(TypeMapperDb typeMapperDb, TypeConverterDb typeConverterDb, ZeroArgsConstructorDb zeroArgsConstructorDb) {
        this.typeMapperDb = typeMapperDb;
        this.typeConverterDb = typeConverterDb;
        this.zeroArgsConstructorDb = zeroArgsConstructorDb;
        this.opts = AutoMapperOpts.DEFAULT;
    }

    public SimpleObjectMapper<I, O> opts(AutoMapperOpts opts) {
        this.opts = opts;
        return this;
    }

    public SimpleObjectMapper<I, O> parse(Class<I> inputClass, Class<O> outputClass) throws ZeroArgumentsConstructorNotFoundException {
        this.outputClass = outputClass;
        this.fieldMappers = new LinkedList<>();

        Map<String, Field> inputFields = new HashMap<>();
        for (Field field : inputClass.getDeclaredFields()) {
            inputFields.put(field.getName(), field);
        }

        Map<String, Field> outputFields = new HashMap<>();
        for (Field field : outputClass.getDeclaredFields()) {
            outputFields.put(field.getName(), field);
        }

        Set<String> keys = inputFields.keySet();
        keys.retainAll(outputFields.keySet()); // intersect to get same keys in both object

        for (String key : keys) {
            Field inputField = inputFields.get(key);
            Field outputField = outputFields.get(key);
            if (List.class.isAssignableFrom(inputField.getType())) { // if field can be assigned to type List -> then it a child of List
                fieldMappers.add(new ListFieldMapper(typeMapperDb, typeConverterDb, zeroArgsConstructorDb).in(inputField).out(outputField).opts(opts));
            } else {
                fieldMappers.add(new SimpleFieldMapper(typeMapperDb, typeConverterDb, zeroArgsConstructorDb).in(inputField).out(outputField).opts(opts));
            }
        }

        this.typeMapperDb.updateIfNotExist(inputClass, outputClass, this);
        this.typeConverterDb.updateIfNotExist(inputClass, outputClass, this);
        this.zeroArgsConstructorDb.updateIfNotExist(outputClass);
        return this;
    }

    @Override
    public O convert(I i) throws NoTypeMapperFoundException, MissingTypeException {
        if (i == null) return null;
        try {
            Constructor<O> outputZeroArgsConstructor = this.zeroArgsConstructorDb.get(outputClass);
            O o = outputZeroArgsConstructor.newInstance();
            this.map(i, o);
            return o;
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public O map(I i, O o) throws MissingTypeException, NoTypeMapperFoundException {
        if (i == null) return null;
        for (FieldMapper fieldMapper : fieldMappers) {
            fieldMapper.map(i, o);
        }
        return o;
    }
}
