package org.nrg.framework.jcache;

import lombok.extern.slf4j.Slf4j;
import org.ehcache.event.CacheEvent;
import org.ehcache.event.CacheEventListener;

@Slf4j
public class DefaultCacheEventListener implements CacheEventListener<String, String> {
    public DefaultCacheEventListener() {
        log.info("Creating new instance of DefaultCacheEventListener");
    }

    @Override
    public void onEvent(final CacheEvent<? extends String, ? extends String> event) {
        switch (event.getType()) {
            case CREATED:
                log.info("Created a new cache entry {}:\n * Value: {}", event.getKey(), event.getNewValue());
                break;
            case UPDATED:
                log.info("Updated a cache entry {}:\n * Old value: {}\n * New value: {}", event.getKey(), event.getOldValue(), event.getNewValue());
                break;
            case REMOVED:
                log.info("Removed a cache entry {}:\n * Old value: {}\n * New value: {}", event.getKey(), event.getOldValue(), event.getNewValue());
                break;
            case EVICTED:
                log.info("Evicted a cache entry {}:\n * Old value: {}\n * New value: {}", event.getKey(), event.getOldValue(), event.getNewValue());
                break;
            case EXPIRED:
                log.info("Expired a cache entry {}:\n * Old value: {}\n * New value: {}", event.getKey(), event.getOldValue(), event.getNewValue());
                break;
            default:
                log.warn("Unknown event type {}", event.getType());
        }
    }
}
