/*
 * framework: org.nrg.framework.test.OrmTestConfiguration
 * XNAT http://www.xnat.org
 * Copyright (c) 2017, Washington University School of Medicine
 * All Rights Reserved
 *
 * Released under the Simplified BSD.
 */

package org.nrg.framework.test;

import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.hibernate.boot.model.naming.ImplicitNamingStrategyLegacyHbmImpl;
import org.hibernate.boot.model.naming.PhysicalNamingStrategy;
import org.nrg.framework.jcache.DefaultHibernateEntityCacheKeyGenerator;
import org.nrg.framework.orm.DatabaseHelper;
import org.nrg.framework.orm.hibernate.AggregatedAnnotationSessionFactoryBean;
import org.nrg.framework.orm.hibernate.HibernateEntityPackageList;
import org.nrg.framework.orm.hibernate.PrefixedPhysicalNamingStrategy;
import org.nrg.framework.utilities.BasicXnatResourceLocator;
import org.nrg.framework.utilities.CacheHelper;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.PropertiesFactoryBean;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.cache.jcache.JCacheCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.SimpleDriverDataSource;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.ResourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.cache.Caching;
import javax.cache.spi.CachingProvider;
import javax.persistence.EntityManager;
import javax.sql.DataSource;
import java.io.IOException;
import java.net.URI;
import java.sql.Driver;
import java.util.List;
import java.util.Properties;

/**
 * Provides a re-usable test configuration for setting up in-memory ORM environment. This shouldn't be used in
 * production code and should eventually be refactored into an NRG test tools library.
 */
@Configuration
@EnableTransactionManagement
@EnableCaching
@Slf4j
public class OrmTestConfiguration {
    @Value("${jdbc.driver.class:org.h2.Driver}")
    private String  _jdbcDriverClass;
    @Value("${jdbc.url:jdbc:h2:mem:test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE}")
    private String  _jdbcUrl;
    @Value("${jdbc.username:sa}")
    private String  _jdbcUsername;
    @Value("${jdbc.password:}")
    private String  _jdbcPassword;
    @Value("${hibernate.dialect:org.hibernate.dialect.H2Dialect}")
    private String  _dialect;
    @Value("${hibernate.hbm2ddl.auto:create-drop}")
    private String  _hbm2ddlAuto;
    @Value("${hibernate.show-sql:false}")
    private boolean _showSql;
    @Value("${hibernate.cache.use_second_level_cache:true}")
    private boolean _useSecondLevelCache;
    @Value("${hibernate.cache.use_query_cache:true}")
    private boolean _useQueryCache;
    @Value("${hibernate.cache.region.factory_class:org.hibernate.cache.jcache.internal.JCacheRegionFactory}")
    private String  _regionFactoryClass;
    @Value("${hibernate.javax.cache.provider:org.ehcache.jsr107.EhcacheCachingProvider}")
    private String  _cacheProvider;
    @Value("${hibernate.javax.cache.uri:org/nrg/framework/test/xnat-cache.xml}")
    private String  _cacheUri;

    @Bean
    public DataSource dataSource() {
        final Class<? extends Driver> driverClass;
        try {
            driverClass = Class.forName(_jdbcDriverClass).asSubclass(Driver.class);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("An error occurred trying to get the driver class " + _jdbcDriverClass, e);
        }
        final SimpleDriverDataSource dataSource = new SimpleDriverDataSource();
        dataSource.setDriverClass(driverClass);
        dataSource.setUrl(_jdbcUrl);
        dataSource.setUsername(_jdbcUsername);
        dataSource.setPassword(_jdbcPassword);
        return dataSource;
    }

    @Bean
    public PhysicalNamingStrategy physicalNamingStrategy() {
        return new PrefixedPhysicalNamingStrategy("xhbm");
    }

    @Bean
    public PropertiesFactoryBean hibernateProperties() throws IOException {
        final Properties properties = new Properties();
        properties.setProperty("hibernate.dialect", _dialect);
        properties.setProperty("hibernate.hbm2ddl.auto", _hbm2ddlAuto);
        properties.setProperty("hibernate.show_sql", Boolean.toString(_showSql));
        properties.setProperty("hibernate.cache.use_second_level_cache", Boolean.toString(_useSecondLevelCache));
        properties.setProperty("hibernate.cache.use_query_cache", Boolean.toString(_useQueryCache));
        properties.setProperty("hibernate.cache.region.factory_class", _regionFactoryClass);
        properties.setProperty("hibernate.javax.cache.provider", _cacheProvider);
        properties.setProperty("hibernate.javax.cache.uri", BasicXnatResourceLocator.getResource(_cacheUri).getURI().toString());
        properties.setProperty("hibernate.javax.cache.missing_cache_strategy", "create");

        final PropertiesFactoryBean bean = new PropertiesFactoryBean();
        bean.setProperties(properties);
        return bean;
    }

    @Bean
    public FactoryBean<SessionFactory> sessionFactory(final DataSource dataSource,
                                                      @Qualifier("hibernateProperties") final Properties properties,
                                                      final PhysicalNamingStrategy physicalNamingStrategy,
                                                      @Autowired(required = false) final List<HibernateEntityPackageList> packageLists) {
        final AggregatedAnnotationSessionFactoryBean bean = new AggregatedAnnotationSessionFactoryBean();
        bean.setEntityPackageLists(packageLists);
        bean.setDataSource(dataSource);
        bean.setHibernateProperties(properties);
        bean.setImplicitNamingStrategy(new ImplicitNamingStrategyLegacyHbmImpl());
        bean.setPhysicalNamingStrategy(physicalNamingStrategy);
        return bean;
    }

    @Bean
    public ResourceTransactionManager transactionManager(final FactoryBean<SessionFactory> sessionFactory) throws Exception {
        return new HibernateTransactionManager(sessionFactory.getObject());
    }

    @Bean
    public TransactionTemplate transactionTemplate(final PlatformTransactionManager transactionManager) {
        return new TransactionTemplate(transactionManager);
    }

    @Bean
    public EntityManager entityManager(final FactoryBean<SessionFactory> sessionFactory) throws Exception {
        return sessionFactory.getObject().createEntityManager();
    }

    @Bean
    public JdbcTemplate jdbcTemplate() {
        return new JdbcTemplate(dataSource());
    }

    @Bean
    public NamedParameterJdbcTemplate namedParameterJdbcTemplate() {
        return new NamedParameterJdbcTemplate(dataSource());
    }

    @Bean
    public DatabaseHelper databaseHelper(final NamedParameterJdbcTemplate template, final TransactionTemplate transactionTemplate) {
        return new DatabaseHelper(template, transactionTemplate);
    }

    @Bean
    public javax.cache.CacheManager jCacheManager() throws IOException {
        URI uri = BasicXnatResourceLocator.getResource(_cacheUri).getURI();
        log.info("Using URI {} for cache URI", uri);

        final CachingProvider provider = Caching.getCachingProvider();
        return provider.getCacheManager(uri, getClass().getClassLoader());
    }

    @Bean
    public CacheManager cacheManager() throws IOException {
        return new JCacheCacheManager(jCacheManager());
    }

    @Bean
    public CacheHelper cacheHelper(final CacheManager cacheManager) {
        return new CacheHelper(cacheManager);
    }

    @Bean
    public KeyGenerator entityCacheKeyGenerator() {
        return new DefaultHibernateEntityCacheKeyGenerator();
    }
}
