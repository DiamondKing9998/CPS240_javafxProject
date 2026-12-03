package com.dynamicformbuilder.elements;

import java.util.LinkedHashMap;
import java.util.Map;

public abstract class ElementControlFactory {

    private static final Map<Class<? extends FormElement>, ElementControlFactory> REGISTRY = new LinkedHashMap<>();

    static {

        register(TextElement.class, new TextControlFactory());
        register(NumberElement.class, new NumberControlFactory());
        register(ChoiceElement.class, new ChoiceControlFactory());

    }

    public static void register(Class<? extends FormElement> type, ElementControlFactory factory) {

        REGISTRY.put(type, factory);

    }

    public static ElementControlFactory forElement(FormElement element) {

        Class<?> type = element.getClass();

        while (type != null && FormElement.class.isAssignableFrom(type)) {

            ElementControlFactory factory = REGISTRY.get(type);
            if (factory != null) return factory;
            type = type.getSuperclass();

        }

        throw new IllegalArgumentException("No control factory registered for " + element.getClass().getSimpleName());

    }

    protected abstract ElementControl createControl(FormElement element);

    public final ElementRow createRow(FormElement element) {

        return new ElementRow(element, createControl(element));

    }

}