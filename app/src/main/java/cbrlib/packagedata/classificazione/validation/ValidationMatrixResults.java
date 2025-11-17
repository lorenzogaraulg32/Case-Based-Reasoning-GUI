package cbrlib.packagedata.classificazione.validation;

import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;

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

    public ArrayList<String> getAllClassLabel()
    {
        return this.matrixArray.get(0).getArrayListOfClassLabel();
    }

    private void ensureNotEmpty()
    {
        if (matrixArray.isEmpty())
        {
            throw new IllegalStateException("Nessuna MulticlassConfusionMatrix disponibile.");
        }
    }




    /* ***************************** */

    @Override
    public @NotNull Iterator<MulticlassConfusionMatrix> iterator()
    {
        return matrixArray.iterator();
    }


    /* ************ Mapped Method ***************** */

    public double getAverageAccuracy()
    {
        return averageScalarMetric(MulticlassConfusionMatrix::getAccuracy);
    }

    public double getAverageWeightedAccuracy()
    {
        return averageScalarMetric(MulticlassConfusionMatrix::getWeightedAccuracy);
    }

    public double getAverageBalancedAccuracy()
    {
        return averageScalarMetric(MulticlassConfusionMatrix::getBalancedAccuracy);
    }

    public double getAverageClassPrevalence(String className)
    {
        ensureNotEmpty();
        if (matrixArray.size() == 1)
        {
            return matrixArray.get(0).getClassPrevalence(className);
        }

        double sum = 0.0;
        for (MulticlassConfusionMatrix matrix : matrixArray)
        {
            sum += matrix.getClassPrevalence(className);
        }
        return sum / matrixArray.size();
    }

    public Map<String, Double> getAverageAllPrevalence()
    {
        return averageMapMetric(MulticlassConfusionMatrix::getAllPrevalence);
    }

    public double getAverageClassPrecision(String className)
    {
        ensureNotEmpty();
        if (matrixArray.size() == 1)
        {
            return matrixArray.get(0).getClassPrecision(className);
        }


        double sum = 0.0;
        for (MulticlassConfusionMatrix matrix : matrixArray)
        {
            sum += matrix.getClassPrecision(className);
        }
        return sum / matrixArray.size();
    }

    public Map<String, Double> getAverageAllPrecision()
    {
        return averageMapMetric(MulticlassConfusionMatrix::getAllPrecision);
    }

    public double getAverageClassRecall(String className)
    {
        ensureNotEmpty();
        if (matrixArray.size() == 1)
        {
            return matrixArray.get(0).getClassRecall(className);
        }
        double sum = 0.0;


        for (MulticlassConfusionMatrix matrix : matrixArray)
        {
            sum += matrix.getClassRecall(className);
        }
        return sum / matrixArray.size();
    }

    public Map<String, Double> getAverageAllRecall()
    {
        return averageMapMetric(MulticlassConfusionMatrix::getAllRecall);
    }

    public double getAverageClassFNR(String className)
    {
        ensureNotEmpty();
        if (matrixArray.size() == 1)
        {
            return matrixArray.get(0).getClassFNR(className);
        }
        double sum = 0.0;
        for (MulticlassConfusionMatrix matrix : matrixArray)
        {
            sum += matrix.getClassFNR(className);
        }
        return sum / matrixArray.size();
    }

    public Map<String, Double> getAverageAllFNR()
    {
        return averageMapMetric(matrix -> matrix.getAllFNR(null));
    }

    public double getAverageClassF1Score(String className)
    {
        ensureNotEmpty();
        if (matrixArray.size() == 1)
        {
            return matrixArray.get(0).getClassF1Score(className);
        }
        double sum = 0.0;
        for (MulticlassConfusionMatrix matrix : matrixArray)
        {
            sum += matrix.getClassF1Score(className);
        }
        return sum / matrixArray.size();
    }

    private double averageScalarMetric(ToDoubleFunction<MulticlassConfusionMatrix> extractor)
    {
        ensureNotEmpty();
        if (matrixArray.size() == 1)
        {
            return extractor.applyAsDouble(matrixArray.get(0));
        }
        double sum = 0.0;
        for (MulticlassConfusionMatrix matrix : matrixArray)
        {
            sum += extractor.applyAsDouble(matrix);
        }
        return sum / matrixArray.size();
    }

    private HashMap<String, Double> averageMapMetric(Function<MulticlassConfusionMatrix, Map<String, Double>> extractor) {
        ensureNotEmpty();
        if (matrixArray.size() == 1)
        {
            return new HashMap<>(extractor.apply(matrixArray.get(0)));
        }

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






}
