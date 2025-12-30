package cbrlib.plugincomponentssystem.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface SupportedFeature {
    String[] value();

}


/*
* example:
*
* @MyAnnotation(value = {"stringa1", "stringa2", "stringa3"})
* public class MyClass {
*   //code
* }
*
*
* */