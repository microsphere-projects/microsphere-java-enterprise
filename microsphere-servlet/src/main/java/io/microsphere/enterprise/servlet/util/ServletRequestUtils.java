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
package io.microsphere.enterprise.servlet.util;

import io.microsphere.util.BaseUtils;

import javax.servlet.ServletRequest;

/**
 * The utilities class for {@link ServletRequest}
 *
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 * @see ServletRequest
 * @since 1.0.0
 */
public abstract class ServletRequestUtils extends BaseUtils {

    /**
     * Gets the attribute value of the given {@link ServletRequest}.
     *
     * @param request       the {@link ServletRequest}, may be {@code null}
     * @param attributeName the attribute name
     * @param <T>           the type of the attribute value
     * @return the attribute value, or {@code null} if the request is {@code null} or the attribute is absent
     */
    @SuppressWarnings("unchecked")
    public static <T> T getAttribute(ServletRequest request, String attributeName) {
        return request == null ? null : (T) request.getAttribute(attributeName);
    }

    /**
     * Sets the attribute value to the given {@link ServletRequest}.
     *
     * @param request        the {@link ServletRequest}
     * @param attributeName  the attribute name
     * @param attributeValue the attribute value
     */
    public static void setAttribute(ServletRequest request, String attributeName, Object attributeValue) {
        if (request == null || attributeName == null || attributeValue == null) {
            return;
        }
        request.setAttribute(attributeName, attributeValue);
    }
}
