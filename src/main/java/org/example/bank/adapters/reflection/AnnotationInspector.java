package org.example.bank.adapters.reflection;

import org.example.bank.application.annotations.Audited;
import org.example.bank.application.annotations.RequiresRole;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;

public class AnnotationInspector
{
    public void inspect(Class<?> type)
    {
        System.out.println("Class: " + type.getName());
        System.out.println("@Audited: " + type.isAnnotationPresent(Audited.class));

        Method[] methods = type.getDeclaredMethods();
        Arrays.sort(methods, Comparator.comparing(Method::toGenericString));

        System.out.println("Declared methods:");
        for (Method method : methods)
        {
            System.out.println("  " + method.toGenericString());
        }

        System.out.println("Methods with @RequiresRole:");
        for (Method method : methods)
        {
            RequiresRole role = method.getAnnotation(RequiresRole.class);
            if (role != null)
                System.out.println("  " + method.getName() + " -> " + role.value());
        }
    }
}
