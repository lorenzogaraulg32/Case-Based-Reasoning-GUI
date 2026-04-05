package cbrlib.plugincomponentssystem.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;


/**
 * serve a mappare il nome della classe con un nome comune
 * da usare nei metadati esterni
 */
@Deprecated
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface CommonName {

    /**
     * nome nei metadataFile
     */
    String name();

}
