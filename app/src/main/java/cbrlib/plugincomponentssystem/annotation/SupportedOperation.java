package cbrlib.plugincomponentssystem.annotation;

import cbrlib.plugincomponentssystem.annotation.specification.OperationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface SupportedOperation {

    OperationType[] SupportedType();
}
