package cbrlib.packagedata.classificazione.validation;


import cbrlib.metadata.Metadata;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * ATTENZIONE: solo per valori categorici
 *
 * this class is used to generate a n*n Confusion Matrix
 * because a Feature can have "n" Class
 */
public class MulticlassToBinaryConfusionMatrix extends ConfusionMatrix {

    private final Metadata mtD;

    private final HashMap<String, Integer> labelIndex;
    private final Double[][] GenericConfusionMatrix;
    private int stopInsert = 0;


    //TODO capire come fare una matrice di confusione per un classificatore che predice n


    public MulticlassToBinaryConfusionMatrix(Metadata meta)
    {
        super();
        this.mtD = meta;

        //only support array of string
        ArrayList<Object> range = mtD.getRange();
        if ( !(range.get(0) instanceof String) )
        {
            throw new IllegalArgumentException("errore accettati solo range stringa");
        }

        //init labelIndex hashmap
        this.labelIndex = new HashMap<>();
        for ( int i = 0; i < range.size(); i++ )
        {
            this.labelIndex.put((String) range.get(i), i);
        }
        this.GenericConfusionMatrix = new Double[range.size()][range.size()];
    }


    public void addValue(String expected, String actual)
    {
        if (this.stopInsert == 1)
        {
            throw new IllegalArgumentException("non sono più accettati input");
        }
        //se expected o actual è null, lo tratto come uno 0 e ignoro
        else if (expected == null || actual == null)
        {
            return;
        }

        int indexExpected = this.labelIndex.get(expected);
        int indexActual = this.labelIndex.get(actual);

        this.GenericConfusionMatrix[indexExpected][indexActual]++;
    }

    public boolean endInsertValue()
    {
        this.stopInsert = 1;
        return true;
    }



}
