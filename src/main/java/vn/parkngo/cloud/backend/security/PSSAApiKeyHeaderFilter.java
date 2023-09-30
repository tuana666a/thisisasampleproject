package vn.parkngo.cloud.backend.security;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.SoftwareAccount;
import vn.parkngo.cloud.backend.models.UpdateSoftwareAccount;
import vn.parkngo.cloud.backend.utils.C;
import vn.parkngo.cloud.backend.utils.ObjectIdUtils;
import vn.parkngo.cloud.backend.utils.SecurityContextUtils;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

import static java.util.Objects.isNull;

// parking station software account api key
public class PSSAApiKeyHeaderFilter extends OncePerRequestFilter {
    private final MongoTemplate mongoTemplate;

    public PSSAApiKeyHeaderFilter(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        try {
            String auth = Optional.ofNullable(request.getHeader("Authorization")).orElse(request.getHeader("authorization"));
            if (isNull(auth)) {
                chain.doFilter(request, response);
                return;
            }
            String[] parts = auth.split("\\s+");
            if (parts.length != 2) {
                chain.doFilter(request, response);
                return;
            }
            if (!Objects.equals(parts[0], "PSSA")) {
                // other mechanism
                chain.doFilter(request, response);
                return;
            }
            String[] idAndKey = Authentication.split(parts[1]);
            if (idAndKey.length != 2) {
                chain.doFilter(request, response);
                return;
            }
            String accountId = idAndKey[0];
            ObjectId accountObjectId = ObjectIdUtils.force(accountId);
            String apiKey = idAndKey[1];
            Query q = new Query(C.id(accountObjectId).and(UpdateSoftwareAccount.apiKey).is(apiKey));
            SoftwareAccount account = Optional.ofNullable(mongoTemplate.findOne(q, SoftwareAccount.class))
                    .orElseThrow(() -> new NotFoundException(NS.create().softwareAccounts(accountId)));
            Authentication authentication = new Authentication();
            authentication.setAccountId(accountId);
            authentication.setApiKey(apiKey);
            authentication.setNameSpace(NS.create().parkingStations(account.getParkingStationId()).softwareAccounts(accountId));
            SecurityContextUtils.setAuthentication(authentication);
        } catch (SafeException ignored) {
        } catch (Exception e) {
            logger.error(request.getMethod() + " " + request.getRequestURL(), e);
        }
        chain.doFilter(request, response);
    }
}
