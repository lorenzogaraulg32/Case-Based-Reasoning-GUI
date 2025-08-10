package cbrlib.packagedata.classificazione.validation;


import cbrlib.metadata.Metadata;
import org.apache.commons.lang3.math.Fraction;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * ATTENZIONE: solo per valori categorici
 *
 * this class is used to generate a n*n Confusion Matrix
 * because a Feature can have "n" Class
 */
public class MulticlassConfusionMatrix {

    private final Metadata mtD;

    private final HashMap<String, Integer> labelIndex;
    private final int[][] GenericConfusionMatrix;
    private int stopInsert = 0;



    public MulticlassConfusionMatrix(Metadata meta)
    {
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

        this.GenericConfusionMatrix = new int[range.size()][range.size()];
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



    /* ****************************
     * calcoli valori
     * ****************************/

    //verticali
    public Fraction getClassPrecision(String className)
    {
        int indexClass = this.labelIndex.get(className);

        int tp = this.GenericConfusionMatrix[indexClass][indexClass];
        int sum = 0;

        for (int i = 0; i < this.GenericConfusionMatrix.length; i++)
        {
            sum = this.GenericConfusionMatrix[i][indexClass] + sum;
        }


        return Fraction.getFraction((int) tp, (int) sum);
    }

    public HashMap<String,Fraction> getAllPrecision()
    {
        HashMap<String,Fraction> result = new HashMap<>();

        for (String key : this.labelIndex.keySet())
        {
            Fraction tmpResult = this.getClassPrecision(key);

            result.put(key,tmpResult);
        }


        return result;
    }


    //orizontali
    public Fraction getClassRecall(String className)
    {
        int indexClass = this.labelIndex.get(className);
        int tp = this.GenericConfusionMatrix[indexClass][indexClass];
        int sum = 0;

        for (int i = 0; i < this.GenericConfusionMatrix[indexClass].length; i++)
        {
            sum = this.GenericConfusionMatrix[indexClass][i] + sum;
        }

        return Fraction.getFraction( tp, sum);
    }

    public  HashMap<String,Fraction>  getAllRecall()
    {
        HashMap<String,Fraction> result = new HashMap<>();
        for (String key : this.labelIndex.keySet())
        {
            Fraction tmpResult = this.getClassRecall(key);
            result.put(key,tmpResult);
        }

        return result;
    }



    public Fraction getAccuracy()
    {
        HashMap<String,Fraction> result = this.getAllPrecision();

        int numerator = 0;
        int denominator = 0;

        for (String key : this.labelIndex.keySet())
        {
            Fraction tmpResult = this.getClassPrecision(key);

            numerator = tmpResult.getNumerator() + numerator;
            denominator = tmpResult.getDenominator() + denominator;
        }

        return  Fraction.getFraction(numerator, denominator);
    }

    public Fraction getWeightedAccuracy()
    {
        HashMap<String,Fraction> resultPrecision = this.getAllPrecision();
        HashMap<String,Fraction> resultRecall = this.getAllRecall();
        Fraction result = null;

        for (String key : this.labelIndex.keySet())
        {
            //prendo le due relative frazioni
            Fraction tmpPrecision = this.getClassRecall(key);
            Fraction tmpRecall = this.getClassRecall(key);

            //moltiplico le due relative
            Fraction tmp = tmpPrecision.multiplyBy(tmpRecall);

            //sommo con le altre frazioni pesate
            if (!(result==null) )
            {
                result = result.add(tmp);
            }
            else
            { result = tmp; }

        }


        return result;
    }


    //generali
    public double getClassF1Score(String className)
    {
        Fraction precision = this.getClassPrecision(className);
        Fraction recall = this.getClassRecall(className);

        double numerator = 2 * precision.doubleValue() * recall.doubleValue();
        double denominator = precision.doubleValue() + recall.doubleValue();

        return numerator / denominator;
    }


}
