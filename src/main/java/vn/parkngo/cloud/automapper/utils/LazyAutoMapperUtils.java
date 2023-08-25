package vn.parkngo.cloud.automapper.utils;

import lombok.Getter;
import vn.parkngo.cloud.automapper.configs.AutoMapperConstants;
import vn.parkngo.cloud.automapper.configs.AutoMapperOpts;
import vn.parkngo.cloud.automapper.db.TypeConverterDb;
import vn.parkngo.cloud.automapper.db.TypeMapperDb;
import vn.parkngo.cloud.automapper.db.ZeroArgsConstructorDb;
import vn.parkngo.cloud.automapper.exceptions.AutoMapperException;
import vn.parkngo.cloud.automapper.exceptions.FailedToGetFirstElementTypeException;
import vn.parkngo.cloud.automapper.exceptions.ZeroArgumentsConstructorNotFoundException;
import vn.parkngo.cloud.automapper.interfaces.AutoMapper;
import vn.parkngo.cloud.automapper.interfaces.TypeConverter;
import vn.parkngo.cloud.automapper.interfaces.TypeMapper;
import vn.parkngo.cloud.automapper.mappers.LazyObjectAutoMapper;

import java.util.LinkedList;
import java.util.List;

@Getter
public class LazyAutoMapperUtils implements AutoMapper {
    private static final LazyAutoMapperUtils INSTANCE = new LazyAutoMapperUtils();
    private final TypeMapperDb typeMapperDb;
    @Getter
    private final TypeConverterDb typeConverterDb;
    @Getter
    private final ZeroArgsConstructorDb zeroArgsConstructorDb;
    private AutoMapperOpts opts;

    public LazyAutoMapperUtils() {
        this(TypeMapperDb.getInstance(), TypeConverterDb.getInstance(), ZeroArgsConstructorDb.getInstance());
    }

    public LazyAutoMapperUtils(TypeMapperDb typeMapperDb, TypeConverterDb typeConverterDb, ZeroArgsConstructorDb zeroArgsConstructorDb) {
        this.typeMapperDb = typeMapperDb;
        this.typeConverterDb = typeConverterDb;
        this.zeroArgsConstructorDb = zeroArgsConstructorDb;
        this.opts = AutoMapperOpts.DEFAULT;
    }

    public static LazyAutoMapperUtils getInstance() {
        return INSTANCE;
    }

    public void initDefaultMapper() {
        typeConverterDb.update(AutoMapperConstants.ASTERISK, String.class.getName(), x -> x == null ? null : String.valueOf(x));
        typeConverterDb.update(String.class, Integer.class, x -> x == null ? null : Integer.parseInt(x));
        typeConverterDb.update(String.class, Long.class, x -> x == null ? null : Long.parseLong(x));
        typeConverterDb.update(String.class, Float.class, x -> x == null ? null : Float.parseFloat(x));
        typeConverterDb.update(String.class, Double.class, x -> x == null ? null : Double.parseDouble(x));
    }

    public LazyAutoMapperUtils opts(AutoMapperOpts opts) {
        this.opts = opts;
        return this;
    }

    public <I, O> LazyObjectAutoMapper<I, O> add(Class<I> inputClass, Class<O> outputClass) throws ZeroArgumentsConstructorNotFoundException {
        return new LazyObjectAutoMapper<I, O>(typeMapperDb, typeConverterDb, zeroArgsConstructorDb).opts(opts).parse(inputClass, outputClass);
    }

    @Override
    public <I, O> O convertIgnoreException(I input, Class<O> targetClass) {
        if (input == null) return null;
        try {
            TypeConverter<I, O> converter = (TypeConverter<I, O>) this.typeConverterDb.get(input.getClass(), targetClass);
            if (converter == null) {
                converter = this.add((Class<I>) input.getClass(), targetClass);
                return converter.convert(input);
            }
        } catch (AutoMapperException ignored) {
        }
        return null;
    }

    @Override
    public <I, O> O convert(I input, Class<O> targetClass) throws AutoMapperException {
        if (input == null) return null;
        TypeConverter<I, O> converter = (TypeConverter<I, O>) this.typeConverterDb.get(input.getClass(), targetClass);
        if (converter == null) {
            converter = this.add((Class<I>) input.getClass(), targetClass);
        }
        return converter.convert(input);
    }

    @Override
    public <I, O> List<O> convertList(List<I> inputs, Class<O> targetClass) throws AutoMapperException {
        if (inputs.size() == 0) return new LinkedList<>();
        I firstElement = inputs.get(0);
        if (firstElement == null) {
            throw new FailedToGetFirstElementTypeException("First element is null");
        }
        TypeConverter<I, O> converter = (TypeConverter<I, O>) this.typeConverterDb.get(firstElement.getClass(), targetClass);
        if (converter == null) {
            converter = this.add((Class<I>) firstElement.getClass(), targetClass);
        }
        List<O> outputs = new LinkedList<>();
        for (I i : inputs) {
            outputs.add(converter.convert(i));
        }
        return outputs;
    }

    @Override
    public <I, O> O mapIgnoreException(I input, O output) {
        if (input == null) return null;
        Class targetClass = output.getClass();
        try {
            TypeMapper<I, O> mapper = (TypeMapper<I, O>) this.typeMapperDb.get(input.getClass(), targetClass);
            if (mapper == null) {
                mapper = this.add((Class<I>) input.getClass(), targetClass);
                return mapper.map(input, output);
            }
        } catch (AutoMapperException ignored) {
        }
        return null;
    }

    @Override
    public <I, O> O map(I input, O output) throws AutoMapperException {
        if (input == null) return null;
        Class targetClass = output.getClass();
        TypeMapper<I, O> mapper = (TypeMapper<I, O>) this.typeMapperDb.get(input.getClass(), targetClass);
        if (mapper == null) {
            mapper = this.add((Class<I>) input.getClass(), targetClass);
        }
        return mapper.map(input, output);
    }
}
