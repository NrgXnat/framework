package org.nrg.framework.jcache;

import lombok.extern.slf4j.Slf4j;
import org.nrg.framework.generics.GenericUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.cache.jcache.JCacheCacheManager;
import org.springframework.cache.jcache.config.JCacheConfigurerSupport;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import javax.cache.Caching;
import javax.cache.spi.CachingProvider;
import java.util.List;
import java.util.stream.Collectors;

import static org.nrg.framework.jcache.JCacheHelper.JCACHE_PROVIDER_DEFAULT;
import static org.nrg.framework.jcache.JCacheHelper.JCACHE_PROVIDER_ENV;

@Configuration
@EnableCaching
@ComponentScan("org.nrg.framework.jcache")
@Slf4j
public class CachingConfiguration extends JCacheConfigurerSupport {
    @Value("${" + JCACHE_PROVIDER_ENV + ":" + JCACHE_PROVIDER_DEFAULT + "}")
    private String _cacheProvider;

    @Bean
    @Override
    public org.springframework.cache.CacheManager cacheManager() {
        return new JCacheCacheManager(getCachingProvider().getCacheManager());
    }

    @Bean
    public KeyGenerator defaultHibernateEntityCacheKeyGenerator() {
        return new DefaultHibernateEntityCacheKeyGenerator();
    }

    private CachingProvider getCachingProvider() {
        List<CachingProvider> providers = GenericUtils.convertToTypedList(Caching.getCachingProviders());
        log.debug("Found {} caching providers: {}", providers.size(), providers.stream().map(CachingProvider::getClass).map(Class::getName).collect(Collectors.joining(", ")));
        if (providers.size() == 1) {
            return Caching.getCachingProvider();
        }
        return Caching.getCachingProvider(JCacheHelper.getCachingProviderClass(_cacheProvider));
    }
}
