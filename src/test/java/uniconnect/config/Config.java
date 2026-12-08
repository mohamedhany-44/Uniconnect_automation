package uniconnect.config;

import java.io.InputStream;
import java.util.Properties;

/**
 * Reads settings. Precedence, first match wins:
 * 1. -D system property, for example -DbaseUrl=http://127.0.0.1:5173
 * 2. src/test/resources/config.properties, when present
 * 3. environment variable QA_<KEY>, for example QA_PASSWORD
 * 4. the built-in default
 */
public class Config {
    private static final Properties FILE = new Properties();
    private static final String ENV_PREFIX = "QA_";

    static {
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                FILE.load(in);
            }
        } catch (Exception e) {
            throw new RuntimeException("Cannot read config.properties", e);
        }
    }

    public static String get(String key, String fallback) {
        String fromCommandLine = System.getProperty(key);
        if (isSet(fromCommandLine)) {
            return fromCommandLine;
        }
        String fromFile = FILE.getProperty(key);
        if (isSet(fromFile)) {
            return fromFile;
        }
        String fromEnvironment = System.getenv(ENV_PREFIX + key.toUpperCase().replace('.', '_'));
        if (isSet(fromEnvironment)) {
            return fromEnvironment;
        }
        return fallback;
    }

    private static boolean isSet(String value) {
        return value != null && !value.trim().isEmpty() && !value.startsWith("${");
    }

    public static String baseUrl()  { return get("baseUrl", "http://127.0.0.1:5173"); }
    public static String browser()  { return get("browser", "chrome").toLowerCase(); }
    public static boolean headless(){ return Boolean.parseBoolean(get("headless", "true")); }
    public static int timeout()     { return Integer.parseInt(get("timeout.seconds", "10")); }
    public static String password() { return get("password", ""); }

    /** role name used in the feature files -> email */
    public static String emailFor(String role) {
        return get(role.toLowerCase() + ".email", "");
    }
}
