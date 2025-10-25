package cbrlib.packagedata.validationstrategy;

import cbrlib.caso.Case;

import java.util.ArrayList;
import java.util.HashMap;

public interface ValidationStrategy {

    /**
     * Calcola il numero totale di iterazioni necessarie per la strategia di validazione.
     *
     * @param datasetSize la dimensione del dataset
     * @return il numero totale di iterazioni
     */
    int getTotalIterations(int datasetSize);


    /**
     * Restituisce il test set per una specifica iterazione.
     *
     * @param dataset il dataset completo
     * @param iteration l'iterazione corrente (base 0)
     * @return una lista contenente i casi del test set
     */
    HashMap<Integer,Case> getTestSet(ArrayList<Case> dataset, int iteration);

    /* *
     * Restituisce il training set per una specifica iterazione.
     *
     * @param dataset il dataset completo
     * @param iteration l'iterazione corrente (base 0)
     * @return una lista contenente i casi del training set
     */
    /*ArrayList<Case> getTrainingSet(ArrayList<Case> dataset, int iteration);*/






}
