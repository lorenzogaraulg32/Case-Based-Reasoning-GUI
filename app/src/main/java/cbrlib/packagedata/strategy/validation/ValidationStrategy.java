package cbrlib.packagedata.strategy.validation;

import cbrlib.caso.Case;
import cbrlib.logging_exception.logger.Logger;
import cbrlib.packagedata.strategy.Strategy;
import cbrlib.plugincomponentssystem.annotation.specification.PluginableType;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public abstract class ValidationStrategy extends Strategy {

    protected Integer totalIteration = null;
    protected Integer actualIteration = null;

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

    /**
     * Verifica se l'ennesimo esperimento di verifica è terminato.
     * <ul>
     *      <li>se restituisce {@code true} alla prossima iterazione, deve essere usata una nuova matrice di confusione</li>
     *      <li>se restituisce {@code false} alla prossima iterazione, deve essere usata la stessa matrice di confusione</li>
     * </ul>
     *
     *
     *
     * @return {@code true} se l'esperimento è terminato, {@code false} altrimenti.
     */
    public abstract boolean isFoldEnd();




    /* ------------------------- java Reflection ------------------------*/

    /* ********************************************
     *
     *  UTILITY STATIC FUNCTION
     *
     ***************************************/


    public static ValidationStrategy newValidationStrategy(String tipo) throws Exception
    {
        //LoaderPluginable.LoadPluginable(); //just in case

        Map<String, Class<?>> ValidationStrgs = LoaderPluginable.getComponents(PluginableType.ValidationStrategy.label);
        Class<?> ValidationStrg = ValidationStrgs.get(tipo);
        if (ValidationStrg == null)
        {
            Logger.writeLogsErr("CBRChargeConfig", "qui non mi devo mai trovare");
            throw new IllegalAccessException("errore strano");
        }

        Constructor<?> cons = ValidationStrg.getConstructor();
        return (ValidationStrategy) cons.newInstance();
    }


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
