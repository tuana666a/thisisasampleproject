package vn.parkngo.cloud.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.web.filter.OncePerRequestFilter;
import vn.parkngo.cloud.backend.constants.NS;
import vn.parkngo.cloud.backend.exceptions.NotFoundException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.models.KSoftwareAccount;
import vn.parkngo.cloud.backend.models.Principal;
import vn.parkngo.cloud.backend.models.SoftwareAccount;
import vn.parkngo.cloud.backend.services.AuthService;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

import static java.util.Objects.isNull;

public class SoftwareAccountHeaderFilter extends OncePerRequestFilter {
    private final MongoTemplate mongoTemplate;

    public SoftwareAccountHeaderFilter(MongoTemplate mongoTemplate) {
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
            if (!Objects.equals(parts[0], "PSSA") && !Objects.equals(parts[0], "SA")) {
                // other mechanism
                chain.doFilter(request, response);
                return;
            }
            String[] idAndKey = Principal.split(parts[1]);
            if (idAndKey.length != 2) {
                chain.doFilter(request, response);
                return;
            }
            String accountId = idAndKey[0];
            String apiKey = idAndKey[1];
            SoftwareAccount account = mongoTemplate.findOne(new Query(Criteria.where(KSoftwareAccount.id).is(accountId).and(KSoftwareAccount.apiKey).is(apiKey)), SoftwareAccount.class);
            if (isNull(account)) throw new NotFoundException(NS.builder().softwareAccounts(accountId));
            Principal principal = new Principal();
            principal.setAccountId(accountId);
            principal.setApiKey(apiKey);
            principal.setAccountNameSpace(NS.builder().softwareAccounts(accountId).build());
            AuthService.setCurrentPrincipal(principal);
        } catch (SafeException ignored) {
        } catch (Exception e) {
            logger.error(request.getMethod() + " " + request.getRequestURL(), e);
        }
        chain.doFilter(request, response);
    }
}
