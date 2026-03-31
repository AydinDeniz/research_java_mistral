72
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.yaml.snakeyaml.Yaml;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

public class HibernateConfig {

    private static final String CONFIG_FILE = "config.yaml";

    public static void main(String[] args) {
        try {
            Map<String, Object> config = loadConfig();
            mergeEnvVariables(config);
            initializeHibernate(config);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Map<String, Object> loadConfig() throws IOException {
        Yaml yaml = new Yaml();
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            return yaml.load(input);
        }
    }

    private static void mergeEnvVariables(Map<String, Object> config) {
        Map<String, String> env = System.getenv();
        for (Map.Entry<String, String> entry : env.entrySet()) {
            config.putIfAbsent(entry.getKey(), entry.getValue());
        }
    }

    private static void initializeHibernate(Map<String, Object> config) {
        Configuration configuration = new Configuration();
        configuration.setProperty("hibernate.connection.driver_class", (String) config.get("db.driver"));
        configuration.setProperty("hibernate.connection.url", (String) config.get("db.url"));
        configuration.setProperty("hibernate.connection.username", (String) config.get("db.username"));
        configuration.setProperty("hibernate.connection.password", (String) config.get("db.password"));
        configuration.setProperty("hibernate.c3p0.min_size", (String) config.get("db.pool.minSize"));
        configuration.setProperty("hibernate.c3p0.max_size", (String) config.get("db.pool.maxSize"));
        configuration.setProperty("hibernate.c3p0.timeout", (String) config.get("db.pool.timeout"));
        configuration.setProperty("hibernate.c3p0.max_statements", (String) config.get("db.pool.maxStatements"));
        configuration.setProperty("hibernate.dialect", (String) config.get("db.dialect"));

        SessionFactory sessionFactory = configuration.buildSessionFactory();
        System.out.println("Hibernate initialized successfully");
    }
}