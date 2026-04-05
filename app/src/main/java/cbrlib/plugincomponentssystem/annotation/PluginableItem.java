package cbrlib.plugincomponentssystem.annotation;


import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface PluginableItem {

    PluginableType typeAddon();
    String commonName();

}
