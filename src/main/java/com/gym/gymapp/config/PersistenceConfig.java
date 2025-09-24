package com.gym.gymapp.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.springframework.context.annotation.*;
import org.springframework.core.env.Environment;
import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import jakarta.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import java.util.Properties;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = "com.gym.gymapp.repository",
        entityManagerFactoryRef = "entityManagerFactory",
        transactionManagerRef = "transactionManager"
)
@PropertySource("classpath:application.properties")
@ComponentScan(basePackages = "com.gym.gymapp")
public class PersistenceConfig {

    private final Environment env;
    public PersistenceConfig(Environment env) { this.env = env; }

    // ---------- DataSource ----------
    @Bean(destroyMethod = "close")
    public DataSource dataSource() {
        HikariConfig cfg = new HikariConfig();
        cfg.setDriverClassName(req("db.driver"));
        cfg.setJdbcUrl(req("db.url"));
        cfg.setUsername(req("db.username"));
        cfg.setPassword(req("db.password"));
        cfg.setMaximumPoolSize(10);
        cfg.setMinimumIdle(2);
        cfg.setPoolName("gymapp-pool");
        return new HikariDataSource(cfg);
    }

    // ---------- JPA EMF ----------
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
        HibernateJpaVendorAdapter vendor = new HibernateJpaVendorAdapter();
        vendor.setGenerateDdl(false);
        vendor.setShowSql(Boolean.parseBoolean(opt("hibernate.show_sql", "true")));

        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setDataSource(dataSource);
        emf.setJpaVendorAdapter(vendor);
        // სად ვსკანავთ @Entity კლასებს
        emf.setPackagesToScan(opt("jpa.packages", "com.gym.gymapp.model"));
        emf.setJpaProperties(jpaProps());
        return emf;
    }

    private Properties jpaProps() {
        Properties p = new Properties();
        p.setProperty("hibernate.hbm2ddl.auto", opt("hibernate.hbm2ddl.auto", "validate"));
        p.setProperty("hibernate.dialect", opt("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect"));
        p.setProperty("hibernate.format_sql", "true");
        p.setProperty("hibernate.jdbc.time_zone", "UTC");
        return p;
    }

    // ---------- Tx Manager ----------
    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }

    // ---------- Flyway ----------
    @Bean
    public Flyway flyway(DataSource dataSource) {
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations(opt("flyway.locations", "classpath:db/migration"))
                .load();
        flyway.migrate();
        return flyway;
    }

    @Bean
    public PersistenceExceptionTranslationPostProcessor exceptionTranslation() {
        return new PersistenceExceptionTranslationPostProcessor();
    }

    // helpers
    private String req(String key) {
        String v = env.getProperty(key);
        if (v == null || v.isBlank()) {
            throw new IllegalStateException("Missing required property: " + key);
        }
        return v;
    }
    private String opt(String key, String def) {
        String v = env.getProperty(key);
        return (v == null || v.isBlank()) ? def : v;
    }
}
