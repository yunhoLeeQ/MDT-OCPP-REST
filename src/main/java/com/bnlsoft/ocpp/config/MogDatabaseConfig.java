package com.bnlsoft.ocpp.config;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@EnableJpaRepositories(
	basePackages = "com.bnlsoft.ocpp.rest.mog_database", 
	entityManagerFactoryRef = "mogEntityManager", 
	transactionManagerRef = "mogTransactionManager"
)
public class MogDatabaseConfig {
	
    @Bean
    public LocalContainerEntityManagerFactoryBean mogEntityManager() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(mogDataSource());
        em.setPackagesToScan(new String[] {"com.bnlsoft.ocpp.rest.mog_database"});
        em.setJpaVendorAdapter(new HibernateJpaVendorAdapter());
        return em;
    }
	
    @Bean
    @ConfigurationProperties(prefix="spring.ds-mog.hikari")
    public DataSource mogDataSource() {
        return DataSourceBuilder.create().build();
    }

    @Bean
    public PlatformTransactionManager mogTransactionManager() {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(mogEntityManager().getObject());
        return transactionManager;
    }	
	

	
}
