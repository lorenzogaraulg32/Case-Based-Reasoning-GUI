package cbrlib.packagedata.strategy.inference.classificazione.validation;


import cbrlib.logging_exception.logger.Logger;
import cbrlib.metadata.Metadata;
import java.util.ArrayList;
import java.util.HashMap;

/**
 *
 *
 *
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

    public final int idFold;
    private final Metadata mtD;

    private final HashMap<String, Integer> labelIndex;
    private final int[][] GenericConfusionMatrix;
    private int stopInsert = 0;

    private int population = 0;

    public MulticlassConfusionMatrix(int idFold,Metadata meta)
    {
        this.idFold = idFold;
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


    public void addValue(String RealValue, String InferenceValue)
    {
        if (this.stopInsert == 1)
        {
           throw new IllegalArgumentException("non sono più accettati input");
        }
        //se expected o actual è null, lo tratto come uno 0 e ignoro
        else if (RealValue == null || InferenceValue == null)
        {
            Logger.writeLogsWarn("MulticlassConfusionMatrix","value skipped, RealValue or InferenceValue, are null");
            Logger.writeLogsWarn("MulticlassConfusionMatrix","inferenced_Value: "+ InferenceValue+"; Real_Value: "+RealValue);
            return;
        }

        int indexReal = this.labelIndex.get(RealValue);
        int indexInference = this.labelIndex.get(InferenceValue);

        this.GenericConfusionMatrix[indexReal][indexInference]++;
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

    public int getMatrixCell(int indexReal, int indexInference)
    {
        return this.GenericConfusionMatrix[indexReal][indexInference];
    }



    /* ****************************
     * calcoli valori
     * ****************************/

    //verticali - singoli
    public Double getClassPrevalence(String className)
    {
        int indexClass = this.labelIndex.get(className);

        int tp = this.GenericConfusionMatrix[indexClass][indexClass];

        //False positive for A class
        int P = 0;
        for (int i = 0; i < this.GenericConfusionMatrix[indexClass].length; i++)
        {
            P += this.GenericConfusionMatrix[indexClass][i];
        }

        return normalizedDiv(P,this.population); //P / (P+N)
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
    public Double getClassPrecision(String className)
    {
        Integer indexClass = this.labelIndex.get(className);
        assert (indexClass != null);

        int tp = this.GenericConfusionMatrix[indexClass][indexClass];
        int sum = 0;

        for (int i = 0; i < this.GenericConfusionMatrix.length; i++)
        {
            sum = this.GenericConfusionMatrix[i][indexClass] + sum;
        }


        return normalizedDiv(tp, sum);
    }


    //verticali - all

    public HashMap<String,Double> getAllPrevalence()
    {
        HashMap<String,Double> result = new HashMap<>();

        for (String key : this.labelIndex.keySet())
        {
            Double tmpResult = this.getClassPrevalence(key);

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
     * @return HashMap(String,Fraction) type rappresentative of Precision for all Feature
     */
    public HashMap<String,Double> getAllPrecision()
    {
        HashMap<String,Double> result = new HashMap<>();

        for (String key : this.labelIndex.keySet())
        {
            Double tmpResult = this.getClassPrecision(key);

            result.put(key,tmpResult);
        }

        return result;
    }


    //orizontali - singoli

    /**
     * this function calculate the <Strong>Recall</Strong> value for a single class <br>also named:
     * <ul>
     *   <li><Strong>Sensitivity</Strong></li>
     *   <li><Strong>True positive Rate(TPR)</Strong></li>
     * </ul>
     *
     * @param className is the name of the feature
     * @return Double value rappresentative of Recall for a Feature
     */
    public Double getClassRecall(String className)
    {
        int indexClass = this.labelIndex.get(className);
        int tp = this.GenericConfusionMatrix[indexClass][indexClass];
        int sum = 0;

        for (int i = 0; i < this.GenericConfusionMatrix[indexClass].length; i++)
        {
            sum = this.GenericConfusionMatrix[indexClass][i] + sum;
        }

        return normalizedDiv(tp, sum);
    }


    /**
     * this function calculate the <Strong>False Negative Rate(FNR)</Strong> value for a single class
     *
     * @implNote this value is Calculated from recall result not directly from the Confusion Matrix
     * @return HashMap(String,Fraction) type rappresentative of False Negative Rate (FNR) for a Feature
     */
    public Double getClassFNR(String className)
    {
        //execute 1 - recall result

        return 1 - this.getClassRecall(className);
    }


    /**
     * this function calculate the <Strong>F1 Score(F1)</Strong> value for a single class
     *
     * @return HashMap(String,Fraction) type rappresentative of F1 Score for all Feature
     */
    public HashMap<String,Double> getAllF1Score()
    {
        HashMap<String,Double> result = new HashMap<>();
        for (String key : this.labelIndex.keySet())
        {
            Double tmpResult = this.getClassF1Score(key);
            result.put(key,tmpResult);
        }

        return result;
    }

    //orizontali - all

    /**
     * this function calculate the <Strong>Recall</Strong> value for a single class <br>also named:
     * <ul>
     *   <li><Strong>Sensitivity</Strong></li>
     *   <li><Strong>True positive Rate(TPR)</Strong></li>
     * </ul>
     *
     * @return HashMap(String,Fraction) type rappresentative of Recall for all Feature
     */
    public  HashMap<String,Double> getAllRecall()
    {
        HashMap<String,Double> result = new HashMap<>();
        for (String key : this.labelIndex.keySet())
        {
            Double tmpResult = this.getClassRecall(key);
            result.put(key,tmpResult);
        }

        return result;
    }


    /**
     * this function calculate the <Strong>False Negative Rate(FNR)</Strong> value for a single class
     *
     * @implNote this value is Calculated from recall result not directly from the Confusion Matrix
     * @return HashMap(String,Fraction) type rappresentative of Recall for all Feature
     */
    public HashMap<String,Double> getAllFNR()
    {
        HashMap<String,Double> tmpAllResult = this.getAllRecall();

        for (String key : tmpAllResult.keySet())
        {
            Double tmpResult = tmpAllResult.get(key);
            //execute 1 - recall result
            Double tmp = 1 - tmpResult;

            tmpAllResult.put(key,tmpResult);
        }

        return tmpAllResult;
    }


    /**
     * this function calculate the <Strong>F1 Score(F1)</Strong> value for a single class
     *
     * @param className is the name of the feature
     * @return Double value rappresentative of F1 Score for a Feature
     */
    public double getClassF1Score(String className)
    {
        Double precision = this.getClassPrecision(className);
        Double recall = this.getClassRecall(className);

        double numerator = 2 * precision * recall;
        double denominator = precision + recall;

        return normalizedDiv(numerator, denominator);
    }


    /* ************************************
     *  general metrics
     * ************************************/
    public Double getAccuracy()
    {
        int numerator = 0;

        for (String key : this.labelIndex.keySet())
        {
            int tp_index = this.labelIndex.get(key);
            numerator += this.GenericConfusionMatrix[tp_index][tp_index];
        }

        return (double) numerator / this.population;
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

            //trovo la popolazione per quella classe
            double classWeight = 0.0;
            for (int i = 0; i < this.GenericConfusionMatrix.length; i++)
            {
                classWeight += this.GenericConfusionMatrix[this.labelIndex.get(key)][i];
            }
            //calcolo il peso
            classWeight = this.population - classWeight;
            classWeight /= this.population;

            //calcolo la recall della classe
            double tmpRecall = this.getClassRecall(key);

            //moltiplico le due relative
            double tmp = classWeight * tmpRecall;

            //sommo con le altre frazioni pesate
            result += tmp;

        }


        return result;
    }

    public double getBalancedAccuracy()
    {
        double sumRecalls = 0.0;
        int numClasses = this.labelIndex.size();

        // Calcola la media delle recall di ogni classe
        for (String key : this.labelIndex.keySet()) {
            sumRecalls += this.getClassRecall(key);
        }

        // Restituisce la media delle recall
        return sumRecalls / numClasses;
    }

    public double normalizedDiv(double numerator, double denominator)
    {
        if (numerator == 0)
        {
            return 0;
        }
        else
        {
            return numerator / denominator;
        }
    }



}
