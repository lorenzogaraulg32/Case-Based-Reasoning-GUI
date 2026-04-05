package cbrlib.packagedata.strategy.inference.Regression;

import cbrlib.caso.CaseResult;
import cbrlib.logging_exception.logger.Logger;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.strategy.inference.InferenceBase;
import cbrlib.packagedata.strategy.inference.InferenceResult;
import cbrlib.plugincomponentssystem.annotation.OperatorInfo;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Map;

public abstract class Regression extends InferenceBase {


    protected ArrayList<Double> ValueExtraction(ArrayList<CaseResult> analizeResult, String TargetFeature)
    {
        ArrayList<Double> extractedValues = new ArrayList<>();
        for (CaseResult elm: analizeResult)
        {
            Object value = elm.getFeature(TargetFeature).getValore();
            if (! (value == null) )
            {
                if ( !(value instanceof Double) )
                {
                    Logger.writeLogsErr("RegressionInference", "Feature Not Double Type");
                    throw new IllegalArgumentException("no Double value");
                }
                extractedValues.add((Double)value);
            }
        }

        return extractedValues;
    }


    public abstract InferenceResult<Double> getResult(ArrayList<CaseResult> analizeResult, Hashtable<String, Metadata> config, String TargetFeature);





    /* ********************************************
     *
     *  UTILITY STATIC FUNCTION
     *
     ***************************************/
    public static Regression newRegressionStrategy(String tipo) throws Exception
    {
        //LoaderPluginable.LoadPluginable(); //just in case

        Map<String, Class<?>> RegressionStrgs = LoaderPluginable.getComponents(PluginableType.RegressionComponent.label);
        Class<?> RegressionStrg = RegressionStrgs.get(tipo);
        if (RegressionStrg == null)
        {
            Logger.writeLogsErr("CBRChargeConfig", "qui non mi devo mai trovare");
            throw new IllegalAccessException("errore strano");
        }

        Constructor<?> cons = RegressionStrg.getConstructor();
        return (Regression) cons.newInstance();
    }


    /**
     * this function return the name of all Supported Type of RegressionComponent
     * @return ArrayList<String> where String is the name of one of supported types
     */
    public static ArrayList<String> getAllSupportedTypes()
    {
        return LoaderPluginable.getCommonName(PluginableType.RegressionComponent.label);
    }


    /**
     * Retrieves all supported types of regression components based on the specified validation support condition.
     *
     * @param OnlySupportValidation a boolean flag indicating whether to include only types that support validation.
     *                             If true, only types with validation support will be included; otherwise, all types are included regardless of validation.
     * @return an ArrayList of strings representing the names of supported regression component types.
     */
    public static ArrayList<String> getAllSupportedTypes(Boolean OnlySupportValidation)
    {
        return getFilteredSupportedTypes(PluginableType.RegressionComponent, OnlySupportValidation);
    }




    /**
     *
     * @param typeName name of RegressionComponent Type es. "Media_campionaria"
     * @return "true" is the typename is supported otherwise false
     */
    public static boolean isSupported(String typeName)
    {
        ArrayList<String> typeAccepted = LoaderPluginable.getCommonName(PluginableType.RegressionComponent.label);
        return typeAccepted.contains(typeName);
    }

}
