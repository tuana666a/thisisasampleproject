package vn.parkngo.cloud.backend.configs;

import org.bson.types.ObjectId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import vn.parkngo.cloud.backend.libs.automapper.configs.AutoMapperConstants;
import vn.parkngo.cloud.backend.libs.automapper.db.TypeConverterDb;
import vn.parkngo.cloud.backend.libs.automapper.interfaces.IAutoMapper;
import vn.parkngo.cloud.backend.libs.automapper.AutoMapper;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;

@Configuration
public class AutoMapperConfiguration {

    @Bean
    public IAutoMapper lazyAutoMapperUtils() {
        TypeConverterDb.getInstance().update(AutoMapperConstants.ASTERISK, String.class.getName(), x -> x == null ? null : String.valueOf(x));
        TypeConverterDb.getInstance().update(String.class, ObjectId.class, x -> ObjectIdUtils.optionalObjectId(x));
        TypeConverterDb.getInstance().update(String.class, Integer.class, x -> x == null ? null : Integer.parseInt(x));
        TypeConverterDb.getInstance().update(String.class, Long.class, x -> x == null ? null : Long.parseLong(x));
        TypeConverterDb.getInstance().update(String.class, Double.class, x -> x == null ? null : Double.parseDouble(x));
        return AutoMapper.getInstance();
    }
}
