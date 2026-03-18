package cbrlib.metadata.distance;

import cbrlib.feature.Feature;
import cbrlib.logging_exception.logger.Logger;
import cbrlib.metadata.Metadata;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.annotation.SupportedFeature;
import cbrlib.plugincomponentssystem.annotation.specification.DefaultLabel;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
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
     *     Questa funzione data nomeFunction e MetaDFeature
     *     prova a istanziare la funzione di distanza e controllare se quella funzione accetta
     * </p>
     *
     * @param nomeFunction nome della funzione da usare per calcolare la distanza
     * @param MetaDFeature tipo della Feature
     * @return FeatureDistanceFunction l'oggetto con cui poi calcolare la distanza tra due feature
     */
    public static FeatureDistanceFunction choseDistanceFunction(String nomeFunction, Metadata MetaDFeature)
    {
        FeatureDistanceFunction returnvalue = null;

        //retrive readed Pluginable distance functions
        Map<String, Class<?>> DistanceFunctions = LoaderPluginable.getComponents(PluginableType.FeatureDistanceFunction.label);
        Class<?> DistanceFunction = DistanceFunctions.get(nomeFunction);

        //se la funzione non è nella map table e non è default label
        if ( (DistanceFunction == null) && !nomeFunction.equals(DefaultLabel.DEFAULT.label) )
        {
            Logger.writeLogsWarn("FeatureDistanceFunction","funzione di distanza non trovata, set default string usage");
        }
        //se la funzione esiste
        else if (DistanceFunction != null)
        {
            //check if this distance function is valid for this type of data
            String[] supportedFeature = DistanceFunction.getAnnotation(SupportedFeature.class).value();
            String commonName = MetaDFeature.getClass().getAnnotation(CommonName.class).name();

            //se la funzione di distanza supporta questo metadato
            if (Arrays.asList(supportedFeature).contains(commonName))
            {
                //prova a istanziare il la funzione di distanza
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
            else
            {
                Logger.writeLogsErr("FeatureDistanceFunction","la funzione di distanza: "+nomeFunction+" non supporta il metadato: "+MetaDFeature.getName()+" set Default");
            }
        }

        return returnvalue;
    }

    /**
     * this function return the name of all Supported Type of FeatureDistanceFunction
     * @return ArrayList<String> where String is the name of one of supported types
     */
    public static ArrayList<String> getAllisLoadedTypes()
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
