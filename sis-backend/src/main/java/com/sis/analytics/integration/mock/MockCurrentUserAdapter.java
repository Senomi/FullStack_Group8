package com.sis.analytics.integration.mock;

import com.sis.analytics.integration.port.CurrentUserPort;
import com.sis.analytics.support.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Optional;

/**
 * Stand-in for Member 01's login while their module is not ready: the caller names a mock
 * user in the {@code X-Mock-User} header, for example {@code X-Mock-User: admin} or
 * {@code X-Mock-User: SC/2022/001}. A missing or unknown header means anonymous (401).
 * It uses its own header so it never clashes with Member 01's JWT in {@code Authorization}.
 */
@Component
@ConditionalOnProperty(name = "app.analytics.integration.member1", havingValue = "mock", matchIfMissing = true)
public class MockCurrentUserAdapter implements CurrentUserPort {

    public static final String HEADER = "X-Mock-User";

    private final MockDataset dataset;

    public MockCurrentUserAdapter(MockDataset dataset) {
        this.dataset = dataset;
    }

    @Override
    public Optional<CurrentUser> currentUser() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes servletAttributes)) {
            return Optional.empty();
        }
        HttpServletRequest request = servletAttributes.getRequest();
        String username = request.getHeader(HEADER);
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        String wanted = username.trim();
        return dataset.data().users().stream()
                .filter(user -> user.username().equalsIgnoreCase(wanted))
                .findFirst()
                .map(MockUser::toCurrentUser);
    }
}
