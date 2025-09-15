package com.gym.gymapp.config;

import org.flywaydb.core.Flyway;                  // <- სწორი იმპორტი
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.env.Environment;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;

import javax.sql.DataSource;
import java.util.Properties;

@Configuration
public class PersistenceConfig {

    @Bean
    public Flyway flyway(DataSource dataSource, Environment env) {
        // აიღე ლოკაციები და სხვა პარამეტრები properties-დან ან გამოიყენე ნაგულისხმები
        String locations = env.getProperty("flyway.locations", "classpath:db/migration");
        boolean baselineOnMigrate = Boolean.parseBoolean(env.getProperty("flyway.baselineOnMigrate", "true"));

        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations(locations)
                .baselineOnMigrate(baselineOnMigrate)
                .load();

        // გაუშვი მიგრაციები აქ — სანამ EntityManagerFactory შეიქმნება
        flyway.migrate();
        return flyway;
    }

    @Bean
    @DependsOn("flyway") // უზრუნველყოს, რომ მიგრაცია დასრულებულია
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource, Environment env) {
        var emf = new LocalContainerEntityManagerFactoryBean();
        emf.setDataSource(dataSource);
        emf.setPackagesToScan("com.gym.gymapp.model");
        emf.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

        Properties jpa = new Properties();
        jpa.setProperty("hibernate.hbm2ddl.auto", env.getProperty("jpa.hibernate.ddl-auto", "validate"));
        jpa.setProperty("hibernate.dialect", env.getProperty("jpa.dialect", "org.hibernate.dialect.PostgreSQLDialect"));
        jpa.setProperty("hibernate.show_sql", env.getProperty("jpa.show-sql", "false"));
        emf.setJpaProperties(jpa);
        return emf;
    }
}
