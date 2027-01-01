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
package io.microsphere.enterprise.inject.standard.observer;

import io.microsphere.enterprise.inject.util.Events;

import javax.enterprise.event.Observes;
import javax.enterprise.event.ObservesAsync;
import javax.enterprise.event.Reception;
import javax.enterprise.event.TransactionPhase;
import javax.enterprise.inject.spi.Bean;
import javax.enterprise.inject.spi.BeanManager;
import javax.enterprise.inject.spi.DefinitionException;
import javax.enterprise.inject.spi.EventContext;
import javax.enterprise.inject.spi.InjectionPoint;
import javax.enterprise.inject.spi.ObserverMethod;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;

import static io.microsphere.enterprise.inject.util.Injections.createMethodParameterInjectionPoint;
import static io.microsphere.enterprise.inject.util.Qualifiers.getQualifiers;
import static io.microsphere.lang.function.ThrowableAction.execute;
import static io.microsphere.reflect.MemberUtils.isStatic;
import static io.microsphere.text.FormatUtils.format;

/**
 * {@link ObserverMethod} based on Java Reflection.
 *
 * @param <T>
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy</a>
 */
public class ReflectiveObserverMethod<T> implements ObserverMethod<T> {

    private static final ThreadLocal<Object> beanInstanceThreadLocal = new ThreadLocal<>();

    /**
     * Bean instance or {@link Bean}
     */
    private final Object bean;

    private final Method method;

    private final BeanManager beanManager;

    private final List<ObserverMethodParameter> observerMethodParameters;

    private final ObserverMethodParameter observedParameter;

    private final Reception reception;

    private final TransactionPhase transactionPhase;

    private final boolean async;


    public ReflectiveObserverMethod(Object bean, Method method, BeanManager beanManager) {
        this.bean = bean;
        this.method = method;
        this.beanManager = beanManager;
        this.observerMethodParameters = Events.getObserverMethodParameters(method);
        this.observedParameter = Events.getObservedParameter(observerMethodParameters);
        Observes observes = observedParameter.getAnnotation(Observes.class);
        if (observes != null) {
            async = false;
            this.reception = observes.notifyObserver();
            this.transactionPhase = observes.during();
        } else {
            ObservesAsync observesAsync = observedParameter.getAnnotation(ObservesAsync.class);
            async = true;
            this.reception = observesAsync.notifyObserver();
            this.transactionPhase = null;
        }
    }

    @Override
    public Class<?> getBeanClass() {
        return method.getDeclaringClass();
    }

    @Override
    public Type getObservedType() {
        return observedParameter.getParameterizedType();
    }

    @Override
    public Set<Annotation> getObservedQualifiers() {
        return getQualifiers(observedParameter);
    }

    @Override
    public Reception getReception() {
        return reception;
    }

    @Override
    public TransactionPhase getTransactionPhase() {
        return transactionPhase;
    }

    @Override
    public void notify(T event) {

    }

    @Override
    public void notify(EventContext<T> eventContext) {
        int size = observerMethodParameters.size();
        Object[] parameterValues = new Object[size];
        for (int i = 0; i < size; i++) {
            ObserverMethodParameter parameter = observerMethodParameters.get(i);
            parameterValues[i] = resolveParameterValue(eventContext, parameter);
        }

        Object beanInstance = resolveBeanInstance();

        Object object = isStatic(method) ? null : beanInstance;
        // set the bean instance into ThreadLocal
        setBeanInstance(beanInstance);
        // invoke the observer method
        try {
            execute(() -> method.invoke(object, parameterValues));
        } finally {
            clearBeanInstance();
        }
    }

    protected Object resolveBeanInstance() {
        Object beanInstance = null;
        if (this.bean instanceof Bean) {
            Bean bean = (Bean) this.bean;
            beanInstance = beanManager.getReference(bean, bean.getBeanClass(), null);
        } else {
            beanInstance = this.bean;
        }
        return beanInstance;
    }

    protected Bean getBean() {
        return bean instanceof Bean ? (Bean) this.bean : null;
    }

    private Object resolveParameterValue(EventContext<T> eventContext, ObserverMethodParameter parameter) {
        if (parameter.isObserved()) {
            return eventContext.getEvent();
        } else if (parameter.isMetadata()) {
            return eventContext.getMetadata();
        } else if (parameter.isInjected()) {
            InjectionPoint injectionPoint = createMethodParameterInjectionPoint(
                    parameter.getParameter(), parameter.getIndex(), getMethod(), getBean());
            return beanManager.getInjectableReference(injectionPoint, null);
        }
        String message = format("The observer method[{}] can't resolve the parameter[{}]",
                method, parameter.getParameter());
        throw new DefinitionException(message);
    }

    @Override
    public boolean isAsync() {
        return async;
    }

    @Override
    public String toString() {
        return "ReflectiveObserverMethod{" +
                "instance=" + bean +
                ", method=" + method +
                ", parameters=" + observerMethodParameters +
                ", reception=" + reception +
                ", transactionPhase=" + transactionPhase +
                ", async=" + async +
                '}';
    }

    public Method getMethod() {
        return method;
    }

    public List<ObserverMethodParameter> getObserverMethodParameters() {
        return observerMethodParameters;
    }

    public ObserverMethodParameter getObservedParameter() {
        return observedParameter;
    }

    /**
     * Gets the bean instance from the observer method
     *
     * @return non-null
     */
    public static Object getBeanInstance() {
        return beanInstanceThreadLocal.get();
    }

    private static void setBeanInstance(Object beanInstance) {
        beanInstanceThreadLocal.set(beanInstance);
    }

    private static void clearBeanInstance() {
        beanInstanceThreadLocal.remove();
    }

}
