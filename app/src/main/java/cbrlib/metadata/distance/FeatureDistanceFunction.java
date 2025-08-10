package cbrlib.metadata.distance;

import cbrlib.feature.Feature;
import cbrlib.logging.Logger;
import cbrlib.metadata.Metadata;
import cbrlib.plugincomponentssystem.annotation.PluginableType;
import cbrlib.plugincomponentssystem.annotation.specification.DistanceFunctionType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Map;

public interface FeatureDistanceFunction {
    
    /**
     * Calcola la distanza tra due Feature
     * @param ft1 feature1
     * @param ft2 feature2
     * @return null there is no personalizzata distanza, qualsiasi numero double per il resto
     */
    public Double calcolateDistance(Feature ft1, Feature ft2);


    /* ********************************************
     *
     *  UTILITY STATIC FUNCTION
     *
     ***************************************/


    /**
     *
     * <p>
     *     questa funzione data nomeFunction e MetaDFeature
     *     prova a istanziare la funzione di distanza e controllare se quella funzione accetta
     * </p>
     *
     * @param nomeFunction nome della funzione da usare per calcolare la distanza
     * @param MetaDFeature tipo della Feature
     * @return FeatureDistanceFunction l'oggetto con cui poi calcolare la distanza tra due feature
     */
    public static FeatureDistanceFunction choseDistanceFunction(String nomeFunction, Metadata MetaDFeature)
    {
        /*
        try {
            LoaderPluginable.LoadPluginable(); //just in case
        } catch (IOException e) {
            Logger.writeLogsErr("FeatureDistanceFunction","errore di loader");
        }
         */

        FeatureDistanceFunction returnvalue = null;

        //retrive readed Pluginable distance functions
        Map<String, Class<?>> DistanceFunctions = LoaderPluginable.getComponents(PluginableType.FeatureDistanceFunction.label);
        Class<?> DistanceFunction = DistanceFunctions.get(nomeFunction);

        //se la funzione non è nella map table e non è deafault label
        if ( (DistanceFunction == null) && !nomeFunction.equals(DistanceFunctionType.DEFAULT.label) )
        {
            Logger.writeLogsWarn("FeatureDistanceFunction","funzione di distanza non trovata, set default string usage");
        }
        //se la funzione
        else if ( !(DistanceFunction == null) )
        {
            try {
                Constructor<?> cons = DistanceFunction.getConstructor(Metadata.class);
                returnvalue = (FeatureDistanceFunction) cons.newInstance(MetaDFeature);
            }
            catch (NoSuchMethodException e)
            {
                Logger.writeLogsErr("FeatureDistanceFunction","nessun costruttore per la DistanceFunction: "+DistanceFunction.getName());
            }
            catch (InvocationTargetException | InstantiationException | IllegalAccessException e)
            {
                Logger.writeLogsErr("FeatureDistanceFunction",e.getMessage());
            }
        }

        return returnvalue;
    }

    /**
     * this function return the name of all Supported Type of FeatureDistanceFunction
     * @return ArrayList<String> where String is the name of one of supported types
     */
    public static ArrayList<String> getAllSupportedTypes()
    {
        ArrayList<String> FeatureDistanceFunctionList = new ArrayList<>( LoaderPluginable.getCommonName(PluginableType.FeatureDistanceFunction.label) );
        FeatureDistanceFunctionList.add("default");

        return FeatureDistanceFunctionList;
    }

    /**
     *
     * @param typeName name of FeatureDistanceFunction Type es. "Levenstain"
     * @return "true" is the typename is supported otherwise false
     */
    public static boolean isSupported(String typeName)
    {
        ArrayList<String> typeAccepted = LoaderPluginable.getCommonName(PluginableType.FeatureDistanceFunction.label);
        if (typeAccepted.contains(typeName))
        {
            return true;
        }
        else if (typeName.equals("default"))
        {
            return true;
        }

        return false;
    }











}
