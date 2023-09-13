package vn.parkngo.cloud.backend.security;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.BadAuthException;
import vn.parkngo.cloud.backend.exceptions.NameSpaceNotMatchException;
import vn.parkngo.cloud.backend.utils.JsonUtils;

import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Slf4j
public class Authentication {
    public static final String DEFAULT_DELIMITER = ":";
    private String nameSpaceType;
    private String nameSpace;
    private String accountId;
    private String apiKey;

    public static Authentication create() {
        return new Authentication();
    }

    public static void assertNameSpace(Authentication authentication, String desired) throws NameSpaceNotMatchException {
        String nameSpace = authentication.getNameSpace();
        if (!Objects.equals(nameSpace, desired)) {
            throw new NameSpaceNotMatchException(nameSpace, desired);
        }
    }

    public static void assertNameSpace(Authentication authentication, NS desired) throws NameSpaceNotMatchException {
        assertNameSpace(authentication, desired.build());
    }

    public static Authentication parse(String input) throws BadAuthException {
        if (input == null) throw new BadAuthException(null);
        try {
            return JsonUtils.read(input, Authentication.class);
        } catch (JsonProcessingException e) {
            throw new BadAuthException(input);
        }
    }

    public static String join(String... parts) {
        return String.join(DEFAULT_DELIMITER, parts);
    }

    public static String[] split(String input) {
        return input.split(DEFAULT_DELIMITER);
    }

    public void setNameSpace(String nameSpace) {
        this.nameSpace = nameSpace;
    }

    public void setNameSpace(NS nameSpace) {
        this.nameSpace = nameSpace.build();
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public void setAccountId(ObjectId accountId) {
        this.accountId = String.valueOf(accountId);
    }

    public String toJson() throws JsonProcessingException {
        return JsonUtils.toJson(this);
    }

    @Override
    public String toString() {
        try {
            return this.toJson();
        } catch (JsonProcessingException e) {
            log.error("Authentication", e);
            return "Error";
        }
    }
}
