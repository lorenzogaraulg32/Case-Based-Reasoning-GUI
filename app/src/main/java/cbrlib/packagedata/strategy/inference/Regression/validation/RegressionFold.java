package cbrlib.packagedata.strategy.inference.Regression.validation;

import cbrlib.logging_exception.logger.Logger;
import org.apache.commons.lang3.math.Fraction;

import java.util.ArrayList;

/**
 * ATTENZIONE: solo per valori numerici
 *  questa classe permette di validare
 *  il dataset dal punto di vista delle componenti della regressione
 *
 */
public class RegressionFold {

    public final int idFold;

    private final ArrayList<Double> RealValue;
    private final ArrayList<Double> InferencedValue;
    private int stopInsert = 0;

    //calcoli

    //for X
    //media ExpectedValue
    private Double realSomma = 0.0;

    /** Varianza Campionaria
     * sommatoria (Xi)^2;
     */
    private Double realSumElv2 = 0.0;

    /* ****************************************** */

    //for Y

    //media ActualValue
    private Double InferencedSomma = 0.0;


    /** Varianza Campionaria
     * sommatoria (Yi)^2;
     */
    private Double InferencedSumElv2 = 0.0;

    /* ****************************************** */
    // for X and Y

    //coovarianz mid part
    /**
     * Sommatoria (Xi * Yi);
     */
    private Double prodottoCoovarianza = 0.0;


    //utility
    //private int stopInsert = 0;

    /* **********************************************************************************/

    public RegressionFold(int idFold)
    {
        this.idFold = idFold;

        this.RealValue = new ArrayList<>();
        this.InferencedValue = new ArrayList<>();
    }

    public void addPrevision(Double realValue, Double InferencedValue)
    {
        if(this.stopInsert == 1)
        {
            throw new IllegalArgumentException("non sono più accettati input");
        }

        if (InferencedValue == null || realValue == null || InferencedValue.isNaN() || realValue.isNaN() )
        {
            Logger.writeLogsWarn("RegressionValidator","value skipped, RealValue or InferenceValue, are null");
            Logger.writeLogsWarn("RegressionValidator","inference_Value: "+ InferencedValue+"; Real_Value: "+realValue);
            return;
        }

        //add Expected Value
        this.RealValue.add(realValue);

        //Utility for Expected later Calculus
        this.realSomma += realValue;
        this.realSumElv2 += Math.pow(realValue, 2);

        //add Actual Value
        this.InferencedValue.add(InferencedValue);

        //Utility for Actual later Calculus
        this.InferencedSomma += InferencedValue;
        this.InferencedSumElv2 += Math.pow(InferencedValue, 2);


        this.prodottoCoovarianza += realValue*InferencedValue;
    }

    public boolean endInsertValue()
    {
        this.stopInsert = 1;
        return true;
    }

    private Double getSampleMeanActual()
    {
        return this.InferencedSomma /  this.InferencedValue.size();
    }

    private Double  getSampleMeanExpected()
    {
        return this.realSomma /  this.RealValue.size();
    }


    /**
     * Questa funzione calcola lo scarto medio
     * @return scarto quadratico medio(SME)
     */
    public Double getResultSME()
    {
        if (InferencedValue.size() != RealValue.size())
        {
            throw new IllegalArgumentException("I due array devono avere la stessa lunghezza.");
        }

        double sommaQuadrati = 0.0;
        for (int i = 0; i < InferencedValue.size(); i++)
        {
            double differenza = InferencedValue.get(i) - RealValue.get(i);
            sommaQuadrati += Math.pow(differenza, 2);
        }

        return (sommaQuadrati / InferencedValue.size());
    }


    /**
     * Questa funzione calcola lo scarto quadratico medio (deviazione standard)
     * @return scarto quadratico medio(RSME)
     */
    public Double getResultRSME()
    {
        if (InferencedValue.size() != RealValue.size())
        {
            throw new IllegalArgumentException("I due array devono avere la stessa lunghezza.");
        }


        return Math.sqrt(this.getResultSME());
    }

    /**
     * Questa funzione calcola il Mean Absolute Error (MAE)
     * @return MAE
     */
    public Double getResultMAE()
    {
        if (InferencedValue.size() != RealValue.size())
        {
            throw new IllegalArgumentException("I due array devono avere la stessa lunghezza.");
        }

        double sommaAssoluti = 0.0;
        for (int i = 0; i < InferencedValue.size(); i++)
        {
            double differenza = Math.abs(InferencedValue.get(i) - RealValue.get(i));
            sommaAssoluti += differenza;
        }

        //se InferencedValue.size() è 0 il risultato è NaN
        return sommaAssoluti / InferencedValue.size();
    }


    public Double getCovarianceSampleVariance()
    {
        if (InferencedValue.size() != RealValue.size())
        {
            throw new IllegalArgumentException("I due array devono avere la stessa lunghezza.");
        }

        double initFraction = Fraction.getFraction(1, (this.InferencedValue.size() - 1)).doubleValue();

        return initFraction * ( this.prodottoCoovarianza - (this.InferencedValue.size() * this.getSampleMeanActual() * this.getSampleMeanExpected()));
    }

    public Double getSampleVarianceExpected()
    {
        double initFraction = Fraction.getFraction(1, (this.RealValue.size() - 1)).doubleValue();

        return initFraction * ( this.realSumElv2 - (this.RealValue.size() * Math.pow(this.getSampleMeanExpected(),2) ));
    }

    public Double getSampleVarianceActual()
    {
        double initFraction = Fraction.getFraction(1, (this.InferencedValue.size() - 1)).doubleValue();

        return initFraction * ( this.InferencedSumElv2 - (this.InferencedValue.size() * Math.pow(this.getSampleMeanActual(),2) ));
    }

    public Double getSampleStandardDeviationExpected()
    {
        return Math.sqrt(this.getSampleVarianceExpected());
    }

    public Double getSampleStandardDeviationActual()
    {
        return Math.sqrt(this.getSampleVarianceActual());
    }

    public Double getCoefficientOfCorrelation()
    {
        return this.getCovarianceSampleVariance() / (this.getSampleStandardDeviationActual() *  this.getSampleStandardDeviationExpected());
    }



}

