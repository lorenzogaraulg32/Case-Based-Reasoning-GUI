package cbrlib.packagedata.classificazione.validation;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Iterator;

public class ValidationMatrixResults implements Iterable<MulticlassConfusionMatrix> {

    ArrayList<MulticlassConfusionMatrix> matrixArray;

    //operation between matrix?


    public ValidationMatrixResults()
    {
        this.matrixArray = new ArrayList<>();
    }


    public void addMulticlassConfusionMatrix(MulticlassConfusionMatrix m)
    {
        this.matrixArray.add(m);
    }

    public MulticlassConfusionMatrix getMulticlassConfusionMatrix(int index)
    {
        return this.matrixArray.get(index);
    }


    /* ***************************** */

    @Override
    public @NotNull Iterator<MulticlassConfusionMatrix> iterator()
    {
        return matrixArray.iterator();
    }







}
