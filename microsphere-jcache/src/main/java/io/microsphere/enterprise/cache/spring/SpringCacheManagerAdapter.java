/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.microsphere.enterprise.cache.spring;

import io.microsphere.enterprise.cache.configuration.CacheConfiguration;
import io.microsphere.enterprise.cache.configuration.PropertiesCacheConfiguration;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import java.util.Collection;

import static io.microsphere.lang.function.Streams.stream;
import static java.util.Objects.requireNonNull;
import static java.util.stream.Collectors.toList;
import static javax.cache.Caching.getCachingProvider;

/**
 * Spring {@link CacheManager} adapter based on Java Caching
 * {@link javax.cache.CacheManager}
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @since 1.0.0
 */
public class SpringCacheManagerAdapter implements CacheManager {

    private final javax.cache.CacheManager cacheManager;

    public SpringCacheManagerAdapter() {
        this(getCachingProvider().getCacheManager());
    }

    public SpringCacheManagerAdapter(javax.cache.CacheManager cacheManager) {
        requireNonNull(cacheManager, "The 'cacheManager' argument must not be null!");
        this.cacheManager = cacheManager;
    }

    @Override
    public Cache getCache(String name) {
        javax.cache.Cache cache = getJavaCache(name);
        return new SpringCacheAdapter(cache);
    }

    /**
     * Gets the Java {@link javax.cache.Cache} instance.
     *
     * @param name the name of {@link javax.cache.Cache }
     * @return non-null
     */
    private javax.cache.Cache getJavaCache(String name) {
        javax.cache.Cache cache = cacheManager.getCache(name);
        if (cache == null) {
            CacheConfiguration configuration = new PropertiesCacheConfiguration(cacheManager.getProperties());
            cache = cacheManager.createCache(name, configuration);
        }
        return cache;
    }

    @Override
    public Collection<String> getCacheNames() {
        return stream(cacheManager.getCacheNames())
                .collect(toList());
    }
}
