package vn.parkngo.cloud.backend.security;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.parkngo.cloud.backend.Runtime;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.ParkingStationSoftwareAccount;
import vn.parkngo.cloud.backend.models.UParkingStationSoftwareAccount;
import vn.parkngo.cloud.backend.utils.CCriteria;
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

/**
 * ParkingStationSoftwareAccountApiKey
 */
public class PSSAHeaderFilter extends OncePerRequestFilter {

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
            Query q = new Query(CCriteria.idIs(accountObjectId).and(UParkingStationSoftwareAccount.apiKey).is(apiKey));
            ParkingStationSoftwareAccount account = Optional.ofNullable(Runtime.mongoTemplate.findOne(q, ParkingStationSoftwareAccount.class))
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
