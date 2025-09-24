package cbrlib.packagedata.classificazione.validation;


import cbrlib.metadata.Metadata;
import org.apache.commons.lang3.math.Fraction;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * ATTENZIONE: solo per valori categorici
 * this class is used to generate a N * M Confusion Matrix (N = M)
 * because a Feature can have "n" Class
 * <br>
 * <br>
 * N ↓ stands for Expected class
 * <br>
 * M → stands for Actual Class
 * <br>
 <table border="1">
 *   <caption>Matrice di Confusione Multiclasse</caption>
 *   <tr>
 *     <th>N * M</th>
 *     <th>Classe A</th>
 *     <th>Classe B</th>
 *     <th>Classe C</th>
 *   </tr>
 *   <tr>
 *     <td>Classe A</td>
 *     <td>10</td>
 *     <td>2</td>
 *     <td>1</td>
 *   </tr>
 *   <tr>
 *     <td>Classe B</td>
 *     <td>8</td>
 *     <td>3</td>
 *     <td>2</td>
 *   </tr>
 *   <tr>
 *     <td>Classe C</td>
 *     <td>9</td>
 *     <td>1</td>
 *     <td>2</td>
 */
public class MulticlassConfusionMatrix {

    private final Metadata mtD;

    private final HashMap<String, Integer> labelIndex;
    private final int[][] GenericConfusionMatrix;
    private int stopInsert = 0;

    private int population = 0;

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


    public void addValue(String ActualValue, String PredictedValue)
    {
        if (this.stopInsert == 1)
        {
           throw new IllegalArgumentException("non sono più accettati input");
        }
        //se expected o actual è null, lo tratto come uno 0 e ignoro
        else if (ActualValue == null || PredictedValue == null)
        {
            return;
        }

        int indexExpected = this.labelIndex.get(ActualValue);
        int indexActual = this.labelIndex.get(PredictedValue);

        this.GenericConfusionMatrix[indexExpected][indexActual]++;
        this.population += 1;
    }

    public boolean endInsertValue()
    {
        this.stopInsert = 1;
        return true;
    }


    /* ****************************
     * get valori
     * ****************************/
    public ArrayList<String> getArrayListOfClassLabel()
    {
        return new ArrayList<>(this.labelIndex.keySet());
    }

    public int getClassIndex(String label)
    {
        return this.labelIndex.get(label);
    }

    public int getPopulation()
    {
        return this.population;
    }

    public int getMatrixCell(int ActualValue, int PredictedValue)
    {
        return this.GenericConfusionMatrix[ActualValue][PredictedValue];
    }



    /* ****************************
     * calcoli valori
     * ****************************/

    //verticali
    public Fraction getClassPrevalence(String className)
    {
        int indexClass = this.labelIndex.get(className);

        int tp = this.GenericConfusionMatrix[indexClass][indexClass];

        //False positive for A class
        int fp = 0;
        for (int i = 0; i < this.GenericConfusionMatrix[indexClass].length; i++)
        {
            fp += this.GenericConfusionMatrix[indexClass][i];
        }

        int P = fp + tp;
        int N = this.population - P;

        return Fraction.getFraction(P, P+N);
    }

    public HashMap<String,Fraction> getAllPrevalence()
    {
        HashMap<String,Fraction> result = new HashMap<>();

        for (String key : this.labelIndex.keySet())
        {
            Fraction tmpResult = this.getClassPrevalence(key);

            result.put(key,tmpResult);
        }

        return result;
    }



    /**
     * this function calculate the <Strong>Precision</Strong> value for a single class <br>also named:
     * <ul>
     *   <li><Strong>Positive Predictive Value(PPV)</Strong></li>
     * </ul>
     *
     * @param className is the name of the feature
     * @return Fraction type rappresentative of Precision for a Feature
     */
    public Fraction getClassPrecision(String className)
    {
        Integer indexClass = this.labelIndex.get(className);
        assert (indexClass != null);

        int tp = this.GenericConfusionMatrix[indexClass][indexClass];
        int sum = 0;

        for (int i = 0; i < this.GenericConfusionMatrix.length; i++)
        {
            sum = this.GenericConfusionMatrix[i][indexClass] + sum;
        }


        return Fraction.getFraction((int) tp, (int) sum);
    }

    /**
     * this function calculate the <Strong>Precision</Strong> value for a single class <br>also named:
     * <ul>
     *   <li><Strong>Positive Predictive Value(PPV)</Strong></li>
     * </ul>
     *
     * @return HashMap(String,Fraction) type rappresentative of Precision for all Feature
     */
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

    /**
     * this function calculate the <Strong>Recall</Strong> value for a single class <br>also named:
     * <ul>
     *   <li><Strong>Sensitivity</Strong></li>
     *   <li><Strong>True positive Rate(TPR)</Strong></li>
     * </ul>
     *
     * @param className is the name of the feature
     * @return Fraction type rappresentative of Recall for a Feature
     */
    public Fraction getClassRecall(String className)
    {
        int indexClass = this.labelIndex.get(className);
        int tp = this.GenericConfusionMatrix[indexClass][indexClass];
        int sum = 0;

        for (int i = 0; i < this.GenericConfusionMatrix[indexClass].length; i++)
        {
            sum = this.GenericConfusionMatrix[indexClass][i] + sum;
        }

        return Fraction.getFraction(tp, sum);
    }


    /**
     * this function calculate the <Strong>Recall</Strong> value for a single class <br>also named:
     * <ul>
     *   <li><Strong>Sensitivity</Strong></li>
     *   <li><Strong>True positive Rate(TPR)</Strong></li>
     * </ul>
     *
     * @return HashMap(String,Fraction) type rappresentative of Recall for all Feature
     */
    public  HashMap<String,Fraction> getAllRecall()
    {
        HashMap<String,Fraction> result = new HashMap<>();
        for (String key : this.labelIndex.keySet())
        {
            Fraction tmpResult = this.getClassRecall(key);
            result.put(key,tmpResult);
        }

        return result;
    }

    /**
     * this function calculate the <Strong>False Negative Rate(FNR)</Strong> value for a single class
     *
     * @implNote this value is Calculated from recall result not directly from the Confusion Matrix
     * @return HashMap(String,Fraction) type rappresentative of False Negative Rate (FNR) for a Feature
     */
    public Fraction getClassFNR(String className)
    {
        Fraction tmpResult = this.getClassRecall(className);

        int tmp = tmpResult.getDenominator();

        //execute 1 - recall result
        Fraction less1 = Fraction.getFraction(tmp, tmp);
        tmpResult = tmpResult.subtract(less1);

        return tmpResult;
    }

    /**
     * this function calculate the <Strong>False Negative Rate(FNR)</Strong> value for a single class
     *
     * @implNote this value is Calculated from recall result not directly from the Confusion Matrix
     * @return HashMap(String,Fraction) type rappresentative of Recall for all Feature
     */
    public HashMap<String,Fraction> getAllFNR(String className)
    {
        HashMap<String,Fraction> tmpAllResult = this.getAllRecall();

        for (String key : tmpAllResult.keySet())
        {
            Fraction tmpResult = tmpAllResult.get(key);
            int tmp = tmpResult.getDenominator();

            //execute 1 - recall result
            Fraction less1 = Fraction.getFraction(tmp, tmp);
            tmpResult = tmpResult.subtract(less1);

            tmpAllResult.put(key,tmpResult);
        }

        return tmpAllResult;
    }




    public Fraction getAccuracyFromPrecision()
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

    public Fraction getAccuracy()
    {
        int numerator = 0;

        for (String key : this.labelIndex.keySet())
        {
            int tp_index = this.labelIndex.get(key);
            numerator += this.GenericConfusionMatrix[tp_index][tp_index];

        }

        return  Fraction.getFraction(numerator, this.population);
    }


    /**
     *
     * @return general Weighted Accuracy
     */
    public double getWeightedAccuracy()
    {
        double result = 0.0;

        for (String key : this.labelIndex.keySet())
        {
            //calcolo il peso della classe
            double classWeight = 0.0;

            //trovo la popolazione per quella classe
            for (int i = 0; i < this.GenericConfusionMatrix.length; i++)
            {
                classWeight += this.GenericConfusionMatrix[this.labelIndex.get(key)][i];
            }
            //calcolo il peso
            classWeight = this.population - classWeight;
            classWeight /= this.population;

            //calcolo la recall della classe
            double tmpRecall = this.getClassRecall(key).doubleValue();

            //moltiplico le due relative
            double tmp = classWeight * tmpRecall;

            //sommo con le altre frazioni pesate
            result += tmp;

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
