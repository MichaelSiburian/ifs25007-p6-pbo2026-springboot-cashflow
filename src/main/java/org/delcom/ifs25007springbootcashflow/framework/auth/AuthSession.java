package org.delcom.ifs25007springbootcashflow.framework.auth;

import org.delcom.ifs25007springbootcashflow.domain.entity.User;
import org.delcom.ifs25007springbootcashflow.domain.repository.IUserRepository;
import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;
import jakarta.servlet.http.Cookie;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Sesi login: VaadinSession + cookie bertanda tangan (HMAC) agar login tetap
 * ada setelah sesi HTTP berakhir. Setelah logout, sesi tidak dipulihkan dari cookie.
 */
public final class AuthSession {

    private static final String USER_KEY = "CASHFLOW_USER";
    private static final String LOGGED_OUT_KEY = "CASHFLOW_LOGGED_OUT";
    private static final String COOKIE_NAME = "cashflow_auth";
    private static final int COOKIE_MAX_AGE = 7 * 24 * 3600;
    private static final byte[] SECRET = secret();

    private AuthSession() {
    }

    public static void login(User user) {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(USER_KEY, user);
        session.setAttribute(LOGGED_OUT_KEY, Boolean.FALSE);
        writeCookie(token(user.id()), COOKIE_MAX_AGE);
    }

    public static void logout() {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(USER_KEY, null);
        session.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        writeCookie("", 0);
    }

    /** Pengguna aktif (data terbaru dari database) atau kosong bila belum login. */
    public static Optional<User> currentUser(IUserRepository users) {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null || Boolean.TRUE.equals(session.getAttribute(LOGGED_OUT_KEY))) {
            return Optional.empty();
        }
        Object cached = session.getAttribute(USER_KEY);
        Optional<User> user = cached instanceof User u ? users.findById(u.id()) : fromCookie(users);
        user.ifPresent(found -> session.setAttribute(USER_KEY, found));
        return user;
    }

    private static Optional<User> fromCookie(IUserRepository users) {
        VaadinRequest request = VaadinService.getCurrentRequest();
        Cookie[] cookies = request == null ? null : request.getCookies();
        if (cookies == null) {
            return Optional.empty();
        }
        for (Cookie cookie : cookies) {
            if (COOKIE_NAME.equals(cookie.getName())) {
                return verify(cookie.getValue()).flatMap(users::findById);
            }
        }
        return Optional.empty();
    }

    private static void writeCookie(String value, int maxAge) {
        VaadinResponse response = VaadinService.getCurrentResponse();
        if (response == null) {
            return;
        }
        Cookie cookie = new Cookie(COOKIE_NAME, value);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(maxAge);
        response.addCookie(cookie);
    }

    private static String token(int userId) {
        return userId + "." + sign(String.valueOf(userId));
    }

    private static Optional<Integer> verify(String token) {
        int dot = token == null ? -1 : token.indexOf('.');
        if (dot < 1) {
            return Optional.empty();
        }
        String id = token.substring(0, dot);
        byte[] expected = sign(id).getBytes(StandardCharsets.UTF_8);
        byte[] given = token.substring(dot + 1).getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, given)) {
            return Optional.empty();
        }
        try {
            return Optional.of(Integer.parseInt(id));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static String sign(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] secret() {
        String configured = System.getProperty("SESSION_SECRET", System.getenv("SESSION_SECRET"));
        if (configured != null && !configured.isBlank()) {
            return configured.getBytes(StandardCharsets.UTF_8);
        }
        byte[] random = new byte[32];
        new SecureRandom().nextBytes(random);
        return random;
    }
}
