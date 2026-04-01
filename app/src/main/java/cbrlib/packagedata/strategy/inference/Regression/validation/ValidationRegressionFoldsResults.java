package cbrlib.packagedata.strategy.inference.Regression.validation;

import cbrlib.logging_exception.logger.Logger;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.function.ToDoubleFunction;


/**
 * Represents a collection of regression validation results, managing multiple
 * {@code RegressionValidatorFold} objects and providing methods to compute
 * statistical metrics such as averages and deviations across folds.
 *
 * Instances of this class are iterable, allowing traversal over the contained
 * {@code RegressionValidatorFold} objects.
 */
public class ValidationRegressionFoldsResults implements Iterable<RegressionFold> {

    ArrayList<RegressionFold> matrixArray;

    public ValidationRegressionFoldsResults()
    {
        this.matrixArray = new ArrayList<>();
    }

    public void addRegressionValidatorFold(RegressionFold m)
    {
        if (m == null)
        {   throw new IllegalArgumentException("Multiclass confusion matrix must be not null"); }

        this.matrixArray.add(m);
    }

    public RegressionFold getRegressionValidatorFold(int index)
    {
        if(index < 0 || index >= this.matrixArray.size())
        {   return null;   }

        return this.matrixArray.get(index);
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
    public @NotNull Iterator<RegressionFold> iterator()
    {
        return matrixArray.iterator();
    }


    /* *********************
    *
    * elaboration metrics
    *
     *********************** */

    private Double averageGeneralRegressionFoldMetrics(ToDoubleFunction<RegressionFold> extractor)
    {
        ensureNotEmpty();

        //solo 1 elemento
        if (matrixArray.size() == 1)
        {
            return extractor.applyAsDouble(matrixArray.get(0));
        }

        //n elementi
        //TODO: se una matrice è vuota? va ignorata la matrice
        double sum = 0.0;
        int analyzedFolds = 0;
        for (RegressionFold matrix : matrixArray)
        {
            double tempElm = extractor.applyAsDouble(matrix);
            if ( (!Double.isNaN(tempElm)) || (!Double.isInfinite(tempElm)) || (!(tempElm == 0.0)) )
            {
                sum += tempElm;
                analyzedFolds+=1;
            }
            else
            {
                Logger.writeLogsWarn("ValidationRegressionFoldsResults", "NaN or infinite value detected in fold metrics. Ignoring this fold");
            }
        }


        return sum / analyzedFolds;
    }

    private double deviationGeneralRegressionFoldMetrics(ToDoubleFunction<RegressionFold> extractor)
    {
        ensureNotEmpty();

        //solo 1 elemento
        if (matrixArray.size() == 1)
        {
            return 0.0;
        }

        //n elementi
        double average = this.averageGeneralRegressionFoldMetrics(extractor);
        double sumSquaredDiff = 0.0;
        for (RegressionFold matrix : matrixArray)
        {
            double value = extractor.applyAsDouble(matrix);
            double diff = value - average;
            sumSquaredDiff += diff * diff;
        }

        return Math.sqrt(sumSquaredDiff / matrixArray.size());
    }


    /* ************ Mapped Method ***************** */
    public double getAverageSME()
    {
        return averageGeneralRegressionFoldMetrics(RegressionFold::getResultSME);
    }

    public double getDeviationSME()
    {
        return deviationGeneralRegressionFoldMetrics(RegressionFold::getResultSME);
    }


    public double getAverageRSME()
    {
        return averageGeneralRegressionFoldMetrics(RegressionFold::getResultRSME);
    }

    public double getAverageMAE()
    {
        return averageGeneralRegressionFoldMetrics(RegressionFold::getResultMAE);
    }

    public double getAverageCSA()
    {
        return averageGeneralRegressionFoldMetrics(RegressionFold::getCovarianceSampleVariance);
    }

    public double getAverageCOC()
    {
        return averageGeneralRegressionFoldMetrics(RegressionFold::getCoefficientOfCorrelation);
    }


}
