package org.nrg.framework.utilities;

import lombok.Getter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Getter
@Accessors(prefix = "_")
@Slf4j
public class CacheHelper {
    private final CacheManager _cacheManager;

    @Autowired
    public CacheHelper(final CacheManager cacheManager) {
        _cacheManager = cacheManager;
    }

    public void dumpCache() {
        Map<String, Cache> caches = _cacheManager.getCacheNames().stream().map(_cacheManager::getCache).collect(Collectors.toMap(Cache::getName, Function.identity()));
        log.warn("Found {} caches:", caches.size());
        caches.keySet().forEach(key -> log.warn(" * {}", key));
        caches.values().forEach(cache -> {
            log.warn("Cache {}:", cache.getName());
        });
    }
}
