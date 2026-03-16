package cbrlib.plugincomponentssystem.loaderplugin;

import cbrlib.logging_exception.logger.Logger;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import com.google.common.collect.ImmutableSet;
import com.google.common.reflect.ClassPath;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class LoaderPluginable {

    private static Map<String, Map<String, Class<?>>> pluginableItem;

    public static void LoadPluginable() throws IOException
    {
        if (pluginableItem == null)
        {
            pluginableItem = new Hashtable<>();
            List<Class<?>> classSet = findAllClassesUsingGoogle();

            //per ogni tipo di item plaggabile
            for ( PluginableType tipo : PluginableType.values() )
            {
                Map<String, Class<?>> components = new Hashtable<>();
                //per ogni singola classe
                for ( Class<?> component : classSet )
                {
                    //System.out.println("analize class: "+component.getSimpleName());

                    //         verifico la componente sia corretta                                       // verifico che sia presente l'annotazione CommonName
                    if ( ( component.getAnnotation(PluginableItem.class).typeAddon().equals(tipo) ) && ( component.isAnnotationPresent(CommonName.class) ) )
                    {
                        CommonName ann = component.getAnnotation(CommonName.class);
                        components.put(ann.name(), component);
                        //System.out.println("add class: "+ component.getSimpleName());
                    }
                }

                pluginableItem.put( tipo.label, Collections.unmodifiableMap(components) );
            }

        }

        pluginableItem = Collections.unmodifiableMap(pluginableItem);
    }

    private static List<Class<?>> findAllClassesUsingGoogle() throws IOException
    {
        ClassPath loaction = ClassPath.from(ClassLoader.getSystemClassLoader());

        ImmutableSet<ClassPath.ClassInfo> class_set = loaction.getAllClasses();
        Stream<ClassPath.ClassInfo> convStream = class_set.stream();

        //pre filtraggio per vedere solo le classi dentro la libreria
        convStream = convStream.filter((prefitering) -> {

            String packageName = prefitering.getPackageName();
            String[] pathPackage = packageName.split("\\.");
            return pathPackage[0].equals("cbrlib");

        });

        Stream<Class<?>> clazs = convStream.map(ClassPath.ClassInfo::load);

        // filtraggio per areve solo le classi della libreria che hanno questa notazione
        Stream<Class<?>> ClassFiltered = clazs.filter( (ClassUnfiltered) -> ClassUnfiltered.isAnnotationPresent(PluginableItem.class));

        return ClassFiltered.collect( Collectors.toList() );
    }

    /**
     * force reload PluginSystem
     * @throws Exception
     */
    public static void ReloadPluginable() throws Exception
    {
        pluginableItem = null;
        LoadPluginable();
    }

    private static void LocalLoadPluginable() throws RuntimeException
    {
        try
        {
            LoadPluginable();
        }
        catch (IOException e) {
            Logger.writeLogsErr("LoaderPluginable: ","Failed to load pluginable items "+e.getLocalizedMessage());
            throw new RuntimeException(e);
        }
        catch (Exception e) {
            Logger.writeLogsErr("LoaderPluginable: ","genercic error: "+e.getLocalizedMessage());
        }
    }


    /* ************************************
     *
     *  CLASS UTILITY
     *
     * *************************************/

    /**
     *
     * @param name type of PluginableType
     * @return a Map of CommonName of the class and Class
     */
    public static Map<String, Class<?>> getComponents (String name)
    {
        LocalLoadPluginable();
        //assert (pluginableItem != null);

        return pluginableItem.get(name);
    }

    /**
     *
     * @param name type of PluginableType
     * @return Array list of CommonName
     */
    public static ArrayList<String> getCommonName (String name)
    {
        LocalLoadPluginable();

        //assert (pluginableItem != null);

        return new ArrayList<String>( pluginableItem.get(name).keySet() );
    }


}