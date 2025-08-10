package testprogettazione;



import cbrlib.plugincomponentssystem.annotation.PluginableItem;
import cbrlib.feature.Feature;
import com.google.common.collect.ImmutableSet;
import com.google.common.reflect.ClassPath;


import java.io.IOException;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


public class testreflection {

    /* *****************************
     *
     *  TEST PROGETTAZIONE
     *
     ******************************/

     //@Test
    void listclassinpachage() throws Exception
     {
        Set<Class> allClasses = findAllClassesUsingGoogleGuice("cbrlib.metadata");

        System.out.println("check arrivato get all classes from pachage");
        for (Class<?> classe : allClasses)
        {
            System.out.println("---------------------------------");
            System.out.println(classe.getSimpleName());
            AnnotatedType[] pippo = classe.getAnnotatedInterfaces();

            for (AnnotatedType annotatedType : pippo)
            {

                Type pp = annotatedType.getType();

                String pp2 = pp.getTypeName();

                System.out.println( pp.getTypeName() );

                System.out.println(pp.getTypeName().equals( Feature.class.getTypeName() ) );
            }


        }

         System.out.println("\n\n----------------------------------------------\n");
         List<Class<?>> pp = findAllClassesMethod2();
         System.out.println("classi co annotazione in cbrlib: "+ pp.size());
    }

    private static List<Class<?>> findAllClassesMethod2() throws ClassNotFoundException, IOException {
        ClassPath loaction = ClassPath.from(ClassLoader.getSystemClassLoader());

        ImmutableSet<ClassPath.ClassInfo> class_set = loaction.getAllClasses();
        Stream<ClassPath.ClassInfo> convStream = class_set.stream();

        convStream = convStream.filter((prefitering) -> {

            String packageName = prefitering.getPackageName();
            String[] pathPackage = packageName.split("\\.");
            return pathPackage[0].equals("cbrlib");

        });

        Stream<Class<?>> clazs = convStream.map(ClassPath.ClassInfo::load);

        Stream<Class<?>> ClassFiltered = clazs.filter( (ClassUnfiltered) -> ClassUnfiltered.isAnnotationPresent(PluginableItem.class));

        return ClassFiltered.collect( Collectors.toList() );
    }


    public Set<Class> findAllClassesUsingGoogleGuice(String packageName) throws Exception
    {
        return ClassPath.from(ClassLoader.getSystemClassLoader())
                .getAllClasses()
                .stream()
                .filter( clazz -> clazz.getPackageName().equalsIgnoreCase(packageName) )
                .map( clazz -> clazz.load() )
                .collect( Collectors.toSet() );
    }


    /* ************************************
     *
     *
     *
     * *************************************/




    /* ************************************
    *
    *
    *
    * *************************************/




}
