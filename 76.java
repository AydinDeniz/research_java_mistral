import org.apache.commons.codec.binary.Hex;
import java.security.SecureRandom;

public class TokenGenerator {
    private static final SecureRandom secureRandom = new SecureRandom();
    private static final int TOKEN_LENGTH = 32;

    public static String generateToken() {
        byte[] token = new byte[TOKEN_LENGTH];
        secureRandom.nextBytes(token);
        return Hex.encodeHexString(token);
    }
}
import org.ehcache.Cache;
import org.ehcache.CacheManager;
import org.ehcache.config.builders.CacheManagerBuilder;
import org.ehcache.xml.XmlConfiguration;

import java.net.URL;

public class CacheManagerUtil {
    private static CacheManager cacheManager;
    private static Cache<String, String> sessionCache;

    static {
        URL myUrl = CacheManagerUtil.class.getResource("/ehcache.xml");
        XmlConfiguration xmlConfig = new XmlConfiguration(myUrl);
        cacheManager = CacheManagerBuilder.newCacheManager(xmlConfig);
        cacheManager.init();
        sessionCache = cacheManager.getCache("sessionCache", String.class, String.class);
    }

    public static Cache<String, String> getSessionCache() {
        return sessionCache;
    }

    public static void shutdown() {
        cacheManager.close();
    }
}
import org.ehcache.Cache;

public class SessionManager {
    private static final Cache<String, String> sessionCache = CacheManagerUtil.getSessionCache();

    public static String createSession(String userId) {
        String token = TokenGenerator.generateToken();
        sessionCache.put(token, userId);
        return token;
    }

    public static boolean validateSession(String token) {
        return sessionCache.containsKey(token);
    }

    public static void invalidateSession(String token) {
        sessionCache.remove(token);
    }

    public static String getUserId(String token) {
        return sessionCache.get(token);
    }
}
public class Main {
    public static void main(String[] args) {
        String userId = "user123";
        String token = SessionManager.createSession(userId);
        System.out.println("Generated Token: " + token);

        if (SessionManager.validateSession(token)) {
            System.out.println("Session is valid.");
        } else {
            System.out.println("Session is invalid.");
        }

        String retrievedUserId = SessionManager.getUserId(token);
        System.out.println("Retrieved User ID: " + retrievedUserId);

        SessionManager.invalidateSession(token);
        if (SessionManager.validateSession(token)) {
            System.out.println("Session is valid.");
        } else {
            System.out.println("Session is invalid.");
        }

        CacheManagerUtil.shutdown();
    }
}