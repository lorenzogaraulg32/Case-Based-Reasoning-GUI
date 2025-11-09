package cbrlib.packagedata.strategy.strategyvalidation;

import cbrlib.caso.Case;
import cbrlib.packagedata.strategy.Strategy;
import cbrlib.plugincomponentssystem.annotation.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;

import java.util.ArrayList;
import java.util.HashMap;

public abstract class ValidationStrategy extends Strategy {



    /**
     * Calcola il numero totale di iterazioni necessarie per la strategia di validazione.
     *
     * @param datasetSize la dimensione del dataset
     * @return il numero totale di iterazioni
     */
    public abstract int getTotalIterations(int datasetSize);


    /**
     * Restituisce il test set per una specifica iterazione.
     *
     * @param dataset il dataset completo
     * @param iteration l'iterazione corrente (base 0)
     * @return una lista contenente i casi del test set
     */
    public abstract HashMap<Integer,Case> getTestSet(ArrayList<Case> dataset, int iteration);




    /* ------------------------- java Reflection ------------------------*/

    /**
     * this function return the name of all Supported Type of ValidationStrategy
     * @return ArrayList<String> where String is the name of one of supported types
     */
    public static ArrayList<String> getAllSupportedTypes()
    {
        return LoaderPluginable.getCommonName(PluginableType.ValidationStrategy.label);
    }

    /**
     *
     * @param typeName name of ValidationStrategy Type es. "knn"
     * @return "true" is the typename is supported otherwise false
     */
    public static boolean isSupported(String typeName)
    {
        ArrayList<String> typeAccepted = LoaderPluginable.getCommonName(PluginableType.ValidationStrategy.label);
        return typeAccepted.contains(typeName);
    }

}
