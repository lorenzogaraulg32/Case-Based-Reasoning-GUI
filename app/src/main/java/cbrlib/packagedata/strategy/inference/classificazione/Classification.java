package cbrlib.packagedata.strategy.inference.classificazione;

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

public abstract class Classification extends InferenceBase {


    public abstract InferenceResult<String> getResult(ArrayList<CaseResult> analizeResult, Hashtable<String, Metadata> config, String TargetFeature);



    /* *************************************
     *
     *  UTILITY STATIC FUNCTION
     *
     ***************************************/
    public static Classification newClassificationStrategy(String tipo) throws Exception
    {
        //LoaderPluginable.LoadPluginable(); //just in case

        Map<String, Class<?>> ClassificationStrgs = LoaderPluginable.getComponents(PluginableType.ClassificationComponent.label);
        Class<?> ClassificationStrg = ClassificationStrgs.get(tipo);
        if (ClassificationStrg == null)
        {
            Logger.writeLogsErr("CBRChargeConfig", "qui non mi devo mai trovare");
            throw new IllegalAccessException("errore strano");
        }

        Constructor<?> cons = ClassificationStrg.getConstructor();
        return (Classification) cons.newInstance();
    }


    /**
     * this function return the name of all Supported Type of RegressionComponent
     * @return ArrayList<String> where String is the name of one of supported types
     */
    public static ArrayList<String> getAllSupportedTypes()
    {
        return LoaderPluginable.getCommonName(PluginableType.ClassificationComponent.label);
    }


    public static ArrayList<String> getAllSupportedTypes(Boolean OnlySupportValidation)
    {
        return getFilteredSupportedTypes(PluginableType.ClassificationComponent, OnlySupportValidation);
    }


    /**
     *
     * @param typeName name of RegressionComponent Type es. "Media_campionaria"
     * @return "true" is the typename is supported otherwise false
     */
    public static boolean isSupported(String typeName)
    {
        ArrayList<String> typeAccepted = LoaderPluginable.getCommonName(PluginableType.ClassificationComponent.label);
        return typeAccepted.contains(typeName);
    }


}
