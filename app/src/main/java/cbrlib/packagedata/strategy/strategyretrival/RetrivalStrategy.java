package cbrlib.packagedata.strategy.strategyretrival;

import cbrlib.caso.Case;
import cbrlib.metadata.Metadata;
import cbrlib.packagedata.strategy.Strategy;
import cbrlib.plugincomponentssystem.annotation.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;
import cbrlib.utils.Pair;

import java.util.ArrayList;
import java.util.Hashtable;

public abstract class RetrivalStrategy extends Strategy {

    protected ArrayList<Integer> IgnoredCaseIndex;


    public abstract ArrayList<Pair<Double, Case>> CalculateRetrivalResult(Case input, ArrayList<Case> dataset, Hashtable<String, Metadata> metaData, Hashtable<String, Integer> featureUsage);


    public void setIgnoredCase(ArrayList<Integer> IgnoredCaseIndex)
    {
        this.IgnoredCaseIndex = null;
        this.IgnoredCaseIndex =  IgnoredCaseIndex;
    }



    /* ------------------------- java Reflection ------------------------*/

    /**
     * this function return the name of all Supported Type of RetrivalStrategy
     * @return ArrayList<String> where String is the name of one of supported types
     */
    public static ArrayList<String> getAllSupportedTypes()
    {
        return LoaderPluginable.getCommonName(PluginableType.RetrivalStrategy.label);
    }

    /**
     *
     * @param typeName name of RetrivalStrategy Type es. "knn"
     * @return "true" is the typename is supported otherwise false
     */
    public static boolean isSupported(String typeName)
    {
        ArrayList<String> typeAccepted = LoaderPluginable.getCommonName(PluginableType.RetrivalStrategy.label);
        return typeAccepted.contains(typeName);
    }


}
