import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

public class HibernateConfig {
    private static final String YAML_FILE = "config.yaml";

    public static SessionFactory getSessionFactory() {
        Configuration config = new Configuration();

        try {
            Map<String, Object> yamlConfig = readYamlConfig(YAML_FILE);
            Map<String, String> envConfig = System.getenv();

            // Merge environment variables with YAML config
            for (Map.Entry<String, String> entry : envConfig.entrySet()) {
                yamlConfig.put(entry.getKey(), entry.getValue());
            }

            // Set Hibernate configuration properties
            config.setProperty("hibernate.connection.driver_class", (String) yamlConfig.get("driverClass"));
            config.setProperty("hibernate.connection.url", (String) yamlConfig.get("url"));
            config.setProperty("hibernate.connection.username", (String) yamlConfig.get("username"));
            config.setProperty("hibernate.connection.password", (String) yamlConfig.get("password"));
            config.setProperty("hibernate.hbm2ddl.auto", (String) yamlConfig.get("hbm2ddlAuto"));
            config.setProperty("hibernate.show_sql", (String) yamlConfig.get("showSql"));
            config.setProperty("hibernate.format_sql", (String) yamlConfig.get("formatSql"));

            // Initialize Hibernate connection pool
            ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder().applySettings(config.getProperties()).build();
            SessionFactory sessionFactory = config.buildSessionFactory(serviceRegistry);

            return sessionFactory;
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize Hibernate connection pool", e);
        }
    }

    private static Map<String, Object> readYamlConfig(String yamlFile) throws FileNotFoundException {
        ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        return mapper.readValue(new FileInputStream(new File(yamlFile)), Map.class);
    }
}