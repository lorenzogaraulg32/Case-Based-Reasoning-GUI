package cbrlib.packagedata.classificazione;

import cbrlib.caso.CaseResult;
import cbrlib.plugincomponentssystem.annotation.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;

import java.util.ArrayList;

public interface Classification {

    public void load(ArrayList<CaseResult> analizeResult, String nameFeature);

    public String calcolate();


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
