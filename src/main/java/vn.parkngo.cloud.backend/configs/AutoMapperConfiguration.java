package vn.parkngo.cloud.backend.configs;

import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import com.tuana9a.automapperjava.configs.AutoMapperConstants;
import com.tuana9a.automapperjava.db.TypeConverterDb;
import com.tuana9a.automapperjava.interfaces.AutoMapper;
import com.tuana9a.automapperjava.utils.LazyAutoMapperUtils;
import org.bson.types.ObjectId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AutoMapperConfiguration {

    @Bean
    public AutoMapper lazyAutoMapperUtils() {
        TypeConverterDb.getInstance().update(AutoMapperConstants.ASTERISK, String.class.getName(), x -> x == null ? null : String.valueOf(x));
        TypeConverterDb.getInstance().update(String.class, ObjectId.class, x -> ObjectIdUtils.optionalObjectId(x));
        TypeConverterDb.getInstance().update(String.class, Integer.class, x -> x == null ? null : Integer.parseInt(x));
        TypeConverterDb.getInstance().update(String.class, Long.class, x -> x == null ? null : Long.parseLong(x));
        TypeConverterDb.getInstance().update(String.class, Double.class, x -> x == null ? null : Double.parseDouble(x));
        return LazyAutoMapperUtils.getInstance();
    }
}
