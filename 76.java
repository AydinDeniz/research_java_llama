import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class SessionTokenGenerator {
    private static final CacheManager cacheManager = CacheManager.getInstance();
    private static final Cache sessionTokenCache = cacheManager.getCache("sessionTokenCache");

    public static String generateSessionToken(String username) {
        String sessionToken = UUID.randomUUID().toString();
        Element element = new Element(username, sessionToken);
        sessionTokenCache.put(element);
        sessionTokenCache.setExpiration(element, 30, TimeUnit.MINUTES); // expire in 30 minutes
        return sessionToken;
    }

    public static boolean validateSessionToken(String sessionToken) {
        return sessionTokenCache.get(sessionToken) != null;
    }

    public static void invalidateSessionToken(String sessionToken) {
        sessionTokenCache.remove(sessionToken);
    }
}
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        // Authenticate user
        // ...

        String sessionToken = SessionTokenGenerator.generateSessionToken(username);
        resp.setHeader("Session-Token", sessionToken);
    }
}
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/protected")
public class ProtectedServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String sessionToken = req.getHeader("Session-Token");
        if (!SessionTokenGenerator.validateSessionToken(sessionToken)) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // Process request
        // ...
    }
}
import net.sf.ehcache.CacheManager;

public class SessionTokenCacheInitializer {
    public static void init() {
        CacheManager.getInstance().addCache("sessionTokenCache");
    }
}