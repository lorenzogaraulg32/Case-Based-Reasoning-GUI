package cbrlib.packagedata.classificazione.validation;

import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;

public class ValidationMatrixResults implements Iterable<MulticlassConfusionMatrix> {

    ArrayList<MulticlassConfusionMatrix> matrixArray;


    public ValidationMatrixResults()
    {
        this.matrixArray = new ArrayList<>();
    }


    public void addMulticlassConfusionMatrix( MulticlassConfusionMatrix m)
    {
        if (m == null)
        {   throw new IllegalArgumentException("Multiclass confusion matrix must be not null"); }

        this.matrixArray.add(m);
    }

    public MulticlassConfusionMatrix getMulticlassConfusionMatrix(int index)
    {
        if(index < 0 || index >= this.matrixArray.size())
        {   return null;   }

        return this.matrixArray.get(index);
    }

    public ArrayList<String> getAllClassLabel()
    {
        ensureNotEmpty();
        return this.matrixArray.get(0).getArrayListOfClassLabel();
    }

    private void ensureNotEmpty()
    {
        if (matrixArray.isEmpty())
        {
            throw new IllegalStateException("Nessuna MulticlassConfusionMatrix disponibile.");
        }
    }


    /* ************ iterator ***************** */

    @Override
    public @NotNull Iterator<MulticlassConfusionMatrix> iterator()
    {
        return matrixArray.iterator();
    }


    /* ************ Mapped Method ***************** */

    /* ************ General Method ***************** */
    public double getAverageAccuracy()
    {
        return averageGeneralMatrixMetrics(MulticlassConfusionMatrix::getAccuracy);
    }

    public double getAverageWeightedAccuracy()
    {
        return averageGeneralMatrixMetrics(MulticlassConfusionMatrix::getWeightedAccuracy);
    }

    public double getAverageBalancedAccuracy()
    {
        return averageGeneralMatrixMetrics(MulticlassConfusionMatrix::getBalancedAccuracy);
    }

    public double getDeviationAccuracy()
    {
        return deviationGeneralMatrixMetrics(MulticlassConfusionMatrix::getAccuracy);
    }

    public double getDeviationWeightedAccuracy()
    {
        return deviationGeneralMatrixMetrics(MulticlassConfusionMatrix::getWeightedAccuracy);
    }

    public double getDeviationBalancedAccuracy()
    {
        return deviationGeneralMatrixMetrics(MulticlassConfusionMatrix::getBalancedAccuracy);
    }


    /* **************** All Class Method **************** */
    public HashMap<String, Double> getAverageAllFNR()
    {
        return averageClassMatrixMetrics(MulticlassConfusionMatrix::getAllFNR);
    }

    public HashMap<String, Double> getAverageAllPrevalence()
    {
        return averageClassMatrixMetrics(MulticlassConfusionMatrix::getAllPrevalence);
    }

    public HashMap<String, Double> getAverageAllPrecision()
    {
        return averageClassMatrixMetrics(MulticlassConfusionMatrix::getAllPrecision);
    }

    public HashMap<String, Double> getAverageAllRecall()
    {
        return averageClassMatrixMetrics(MulticlassConfusionMatrix::getAllRecall);
    }

    public HashMap<String, Double> getDeviationAllFNR()
    {
        return deviationClassMatrixMetrics(MulticlassConfusionMatrix::getAllFNR);
    }

    public HashMap<String, Double> getDeviationAllPrevalence()
    {
        return deviationClassMatrixMetrics(MulticlassConfusionMatrix::getAllPrevalence);
    }

    public HashMap<String, Double> getDeviationAllPrecision()
    {
        return deviationClassMatrixMetrics(MulticlassConfusionMatrix::getAllPrecision);
    }

    public HashMap<String, Double> getDeviationAllRecall()
    {
        return deviationClassMatrixMetrics(MulticlassConfusionMatrix::getAllRecall);
    }


    /* ******************* Class Method ****************** */
    public double getAverageClassPrevalence(String className)
    {
        return getAverageClassScore(matrix -> matrix.getClassF1Score(className));
    }


    public double getAverageClassPrecision(String className)
    {
        return getAverageClassScore(matrix -> matrix.getClassF1Score(className));
    }


    public double getAverageClassRecall(String className)
    {
        return getAverageClassScore(matrix -> matrix.getClassF1Score(className));
    }


    public double getAverageClassFNR(String className)
    {
        return getAverageClassScore(matrix -> matrix.getClassF1Score(className));
    }


    public double getAverageClassF1Score(String className)
    {
        return getAverageClassScore(matrix -> matrix.getClassF1Score(className));
    }

    /* ************************************
     *  general elaboration metrics
     * ************************************/

    private double getAverageClassScore(ToDoubleFunction<MulticlassConfusionMatrix> extractor)
    {
        ensureNotEmpty();
        if (matrixArray.size() == 1)
        {
            extractor.applyAsDouble(matrixArray.get(0));
        }

        double sum = 0.0;
        for (MulticlassConfusionMatrix matrix : matrixArray)
        {
            sum += extractor.applyAsDouble(matrix);
        }
        return sum / matrixArray.size();
    }


    private double averageGeneralMatrixMetrics(ToDoubleFunction<MulticlassConfusionMatrix> extractor)
    {
        ensureNotEmpty();

        //solo 1 elemento
        if (matrixArray.size() == 1)
        {
            return extractor.applyAsDouble(matrixArray.get(0));
        }

        //n elementi
        double sum = 0.0;
        for (MulticlassConfusionMatrix matrix : matrixArray)
        {
            sum += extractor.applyAsDouble(matrix);
        }
        return sum / matrixArray.size();
    }

    private double deviationGeneralMatrixMetrics(ToDoubleFunction<MulticlassConfusionMatrix> extractor)
    {
        ensureNotEmpty();

        //solo 1 elemento
        if (matrixArray.size() == 1)
        {
            return 0.0;
        }

        //n elementi
        double average = averageGeneralMatrixMetrics(extractor);
        double sumSquaredDiff = 0.0;
        for (MulticlassConfusionMatrix matrix : matrixArray)
        {
            double value = extractor.applyAsDouble(matrix);
            double diff = value - average;
            sumSquaredDiff += diff * diff;
        }

        return Math.sqrt(sumSquaredDiff / matrixArray.size());
    }


    private HashMap<String, Double> averageClassMatrixMetrics(Function<MulticlassConfusionMatrix, Map<String, Double>> extractor)
    {
        ensureNotEmpty();

        //solo 1 elemento
        if (matrixArray.size() == 1)
        {
            return new HashMap<>(extractor.apply(matrixArray.get(0)));
        }

        //n elementi
        HashMap<String, Double> sums = new HashMap<>();
        for (MulticlassConfusionMatrix matrix : matrixArray)
        {
            Map<String, Double> values = extractor.apply(matrix);

            for (Map.Entry<String, Double> entry : values.entrySet())
            {
                sums.merge(entry.getKey(), entry.getValue(), Double::sum);
            }
        }

        HashMap<String, Double> averages = new HashMap<>();
        for (Map.Entry<String, Double> entry : sums.entrySet())
        {
            averages.put(entry.getKey(), entry.getValue() / matrixArray.size());
        }
        return averages;
    }

    private HashMap<String, Double> deviationClassMatrixMetrics(Function<MulticlassConfusionMatrix, Map<String, Double>> extractor)
    {
        ensureNotEmpty();
        if (matrixArray.size() == 1)
        {
            HashMap<String, Double> zeros = new HashMap<>();
            Map<String, Double> singleValues = extractor.apply(matrixArray.get(0));
            for (String key : singleValues.keySet())
            {
                zeros.put(key, 0.0);
            }
            return zeros;
        }

        HashMap<String, Double> averages = averageClassMatrixMetrics(extractor);
        HashMap<String, Double> sumSquaredDiff = new HashMap<>();

        for (MulticlassConfusionMatrix matrix : matrixArray)
        {
            Map<String, Double> values = extractor.apply(matrix);
            for (String key : averages.keySet())
            {
                double value = values.getOrDefault(key, 0.0);
                double diff = value - averages.get(key);
                sumSquaredDiff.merge(key, diff * diff, Double::sum);
            }
        }

        HashMap<String, Double> deviations = new HashMap<>();
        for (Map.Entry<String, Double> entry : sumSquaredDiff.entrySet())
        {
            deviations.put(entry.getKey(), Math.sqrt(entry.getValue() / matrixArray.size()));
        }
        return deviations;
    }



}
