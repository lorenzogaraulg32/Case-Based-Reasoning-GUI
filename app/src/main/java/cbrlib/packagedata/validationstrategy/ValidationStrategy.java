package cbrlib.packagedata.validationstrategy;

import cbrlib.caso.Case;

import java.util.ArrayList;

public interface ValidationStrategy {

    /**
     * Calcola il numero totale di iterazioni necessarie per la strategia di validazione.
     *
     * @param datasetSize la dimensione del dataset
     * @return il numero totale di iterazioni
     */
    int getTotalIterations(int datasetSize);

    /**
     * Restituisce gli indici dei casi utilizzati nell'ultimo test set.
     * Se getTestSet non è stato ancora chiamato, restituisce null.
     *
     * @return lista degli indici del test set più recente, null se getTestSet non è stato chiamato
     */
    ArrayList<Integer> getTestSetIndex();


    /**
     * Restituisce il test set per una specifica iterazione.
     *
     * @param dataset il dataset completo
     * @param iteration l'iterazione corrente (base 0)
     * @return una lista contenente i casi del test set
     */
    ArrayList<Case> getTestSet(ArrayList<Case> dataset, int iteration);

    /* *
     * Restituisce il training set per una specifica iterazione.
     *
     * @param dataset il dataset completo
     * @param iteration l'iterazione corrente (base 0)
     * @return una lista contenente i casi del training set
     */
    /*ArrayList<Case> getTrainingSet(ArrayList<Case> dataset, int iteration);*/






}
