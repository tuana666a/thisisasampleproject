package vn.parkngo.cloud.backend.security;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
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
public class Principal {
    public static final String DEFAULT_DELIMITER = ":";
    private String accountNameSpaceType;
    private String accountNameSpace;
    private String accountId;
    private String apiKey;

    public static Principal create() {
        return new Principal();
    }

    public static void assertNameSpace(Principal principal, String desired) throws NameSpaceNotMatchException {
        String nameSpace = principal.getAccountNameSpace();
        if (!Objects.equals(nameSpace, desired)) {
            throw new NameSpaceNotMatchException(nameSpace, desired);
        }
    }

    public static void assertNameSpace(Principal principal, NS desired) throws NameSpaceNotMatchException {
        assertNameSpace(principal, desired.build());
    }

    public static Principal parse(String input) throws BadAuthException {
        if (input == null) throw new BadAuthException(null);
        try {
            return JsonUtils.read(input, Principal.class);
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

    public String toJson() throws JsonProcessingException {
        return JsonUtils.toJson(this);
    }
}
