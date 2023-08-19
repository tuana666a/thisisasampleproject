package vn.parkngo.cloud.backend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import vn.parkngo.cloud.backend.utils.ObjectIdToStringSerializer;

import java.util.List;

@Document(collection = "settings")
@Getter
@Setter
@ToString(exclude = {"id"})
public class Settings {
    @Id
    @JsonIgnore
    private ObjectId id;
    public String baseUrl;
    public String vipQrBaseUrl;
    public List<String> availableLanguages;
    public String initDataRootAccountPassword;
    public String initDataRootAllowPageCodes;
    public String initDataRootDefaultPageCode;
}
