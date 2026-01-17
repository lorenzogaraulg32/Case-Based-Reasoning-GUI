package cbrlib.packagedata.classificazione;

import cbrlib.caso.CaseResult;
import cbrlib.logging.Logger;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Map;

public interface Classification {

    public void load(ArrayList<CaseResult> analizeResult, String nameFeature);

    public String calcolate();


    /* ********************************************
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
