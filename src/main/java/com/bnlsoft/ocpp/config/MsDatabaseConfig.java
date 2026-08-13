package com.bnlsoft.ocpp.config;

import javax.sql.DataSource;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@EnableJpaRepositories(
	basePackages = "com.bnlsoft.ocpp.rest.ms_database", 
	entityManagerFactoryRef = "msEntityManager", 
	transactionManagerRef = "msTransactionManager"
)
public class MsDatabaseConfig {
	
	@Primary
    @Bean
    public LocalContainerEntityManagerFactoryBean msEntityManager() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(msDataSource());
        em.setPackagesToScan(new String[] {"com.bnlsoft.ocpp.rest.ms_database"});
        em.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        return em;
    }
	
	@Primary
    @Bean
    @ConfigurationProperties(prefix="spring.ds-ms.hikari")
    public DataSource msDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Primary
    @Bean
    public PlatformTransactionManager msTransactionManager() {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(msEntityManager().getObject());
        return transactionManager;
    }
	
	
}
