package cbrlib.packagedata.Regression;

import cbrlib.logging.Logger;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Map;

public interface Regression {

    public Double Calcolate(ArrayList<Double> numbers);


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
