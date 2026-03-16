package cbrlib.packagedata.strategy.inference.classificazione.validation;

import java.util.HashMap;

/**
 * @deprecated not used, but maintained or is used as example for the main confusion matrix
 */
public class BinaryConfusionMatrix {

    /**
     *
     *
     * this variabe contains the base information to do all calculation
     * for confusion matrix
     *
     * <table border="1">
     *   <caption>Confusion Matrix Base</caption>
     *   <tr>
     *     <th>Total Population P + N</th>
     *     <th>Predicted Positive(PP)</th>
     *     <th>Predicted Positive(PN)</th>
     *   </tr>
     *   <tr>
     *     <td><strong>Actual Positive(P)<strong/></td>
     *     <td>True Positive(TP)</td>
     *     <td>False Positive(FP)</td>
     *   </tr>
     *   <tr>
     *     <td><strong>Actual Negative(N)<strong/></td>
     *     <td>False Negative(FN)</td>
     *     <td>True Negative(TN)</td>
     *   </tr>
     * </table>
     */
    protected final HashMap<String,Double> confusionMatrix;
    protected Double populationSize;

    public BinaryConfusionMatrix()
    {
        //init matrix
        this.confusionMatrix = new HashMap<>();
        this.confusionMatrix.put("TP", 0.0); //True Positive(TP)
        this.confusionMatrix.put("FN", 0.0); //False Negative(FN)

        this.confusionMatrix.put("FP", 0.0); //False Positive(FP)
        this.confusionMatrix.put("TN", 0.0); //True Negative(TN)
    }

    //correct prediction
    public void addTruePositive(int NumberElement)
    {
        Double tmp = this.confusionMatrix.get("TP");
        this.confusionMatrix.put("TP", tmp+Double.valueOf(NumberElement));
        this.populationSize += 1;
    }

    public void addTrueNegative(int NumberElement)
    {
        Double tmp = this.confusionMatrix.get("FN");
        this.confusionMatrix.put("FN", tmp+Double.valueOf(NumberElement));
        this.populationSize += 1;
    }

    //false prediction
    public void addFalsePositive(int NumberElement)
    {
        Double tmp = this.confusionMatrix.get("FP");
        this.confusionMatrix.put("FP", tmp+Double.valueOf(NumberElement));
        this.populationSize += 1;
    }

    public void addFalseNegative(int NumberElement)
    {
        Double tmp = this.confusionMatrix.get("FN");
        this.confusionMatrix.put("FN", tmp+Double.valueOf(NumberElement));
        this.populationSize += 1;
    }



    //utility on matrix
    public void resetCounter()
    {
        this.confusionMatrix.put("TP", 0.0);
        this.confusionMatrix.put("FN", 0.0);
        this.confusionMatrix.put("FP", 0.0);
        this.confusionMatrix.put("TN", 0.0);
        this.populationSize = 0.0;
    }


    public Double getActualPositive()
    {
        return this.confusionMatrix.get("TP") + this.confusionMatrix.get("FN");
    }

    public Double getActualNegative()
    {
        return this.confusionMatrix.get("FP") + this.confusionMatrix.get("TN");
    }

    public Double getPredictedPositve()
    {
        return this.confusionMatrix.get("TP") + this.confusionMatrix.get("FP");
    }

    public Double getPredictedNegative()
    {
        return this.confusionMatrix.get("FN") + this.confusionMatrix.get("TN");
    }



    /* *****************************
    *
    *  CALCULATIONS
    *
    ******************************* */

    /**
     * this function calculate and return:
     * <ul>
     *      <li>True Positive Rate(TRP)</li>
     *      <li>Recall sensitivity(SEN)</li>
     * </ul>
     * @return a Double value rapresentative of "TRP" o "SEN"
     */
    public Double getTruePositiveRate()
    {
        Double tp = this.confusionMatrix.get("TP");
                                            //actual positive
        return tp/( this.getActualPositive() );
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>False Negative Rate(FNR)</li>
     * </ul>
     * @return a Double value rapresentative of "FNR"
     */
    public Double getFalseNegativeRate()
    {
        return 1 - this.getTruePositiveRate();
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>False Positive Rate(FPR)</li>
     * </ul>
     * @return a Double value rapresentative of "FPR"
     */
    public Double getFalsePositiveRate()
    {
        Double FP = this.confusionMatrix.get("FP");
                                            //actual negative
        return FP/( this.getActualNegative() );
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>True Negative Rate(TNR)</li>
     * </ul>
     * @return a Double value rapresentative of "FPR"
     */
    public Double getTrueNegativeRate()
    {
        return 1 - this.getFalsePositiveRate();
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>Informedness (BM)</li>
     *      <li>Bookmaker Informedness (BM)</li>
     * </ul>
     * @return a Double value rapresentative of "BM"
     */
    public Double getInformedness()
    {
        return this.getTruePositiveRate() + this.getTruePositiveRate() - 1;
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>Prevalence Threshold (PT)</li>
     * </ul>
     * @return a Double value rapresentative of "PT"
     */
    public Double getPrevalenceThreshold()
    {
        return ( ( Math.sqrt( this.getTruePositiveRate() * this.getFalsePositiveRate() ) ) - this.getFalsePositiveRate() ) /
                                    ( this.getTruePositiveRate() + this.getFalsePositiveRate() );
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>Prevalence(P)</li>
     * </ul>
     * @return a Double value rapresentative of "P"
     */
    public Double getPrevalence()
    {
        return this.getActualPositive() / ( this.getActualPositive() + this.getActualNegative() );
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>Positive predictive value (PPV)</li>
     * </ul>
     * @return a Double value rapresentative of "PPV"
     */
    public Double getPositivePredictiveValue()
    {
        return this.confusionMatrix.get("TP") + ( this.confusionMatrix.get("TP") + this.confusionMatrix.get("FP") );
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>Negative predictive value (NPV)</li>
     * </ul>
     * @return a Double value rapresentative of "NPV"
     */
    public Double getNegativePredictiveValue()
    {
        return this.confusionMatrix.get("TN") / ( this.confusionMatrix.get("TN") + this.confusionMatrix.get("FN") );
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>Positive likelihood ratio (LR+)</li>
     * </ul>
     * @return a Double value rapresentative of "LR+"
     */
    public Double getPositiveLikelihoodRatio()
    {
        return this.getTruePositiveRate() / this.getFalsePositiveRate();
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>Negative likelihood ratio (LR−)</li>
     * </ul>
     * @return a Double value rapresentative of "LR−"
     */
    public Double getNegativeLikelihoodRatio()
    {
        return this.getFalseNegativeRate() / this.getTrueNegativeRate();
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>Accuracy (ACC)</li>
     * </ul>
     * @return a Double value rapresentative of "ACC"
     */
    public Double getAccuracy()
    {
                                            //numeratore                                                //denumeratore
        return ( this.confusionMatrix.get("TP") + this.confusionMatrix.get("TN") / ( this.getActualPositive() + this.getActualNegative() ) );
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>False discovery rate (FDR)</li>
     * </ul>
     * @return a Double value rapresentative of "FDR"
     */
    public Double getFalseDiscoveryRate()
    {
        return 1 - this.getPositivePredictiveValue();
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>False omission rate (FOR)</li>
     * </ul>
     * @return a Double value rapresentative of "FOR"
     */
    public Double getFalseOmissionRate()
    {
        return 1 - this.getNegativePredictiveValue();
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>Markedness (MK)</li>
     *      <li>deltaP (Δp)</li>
     * </ul>
     * @return a Double value rapresentative of "FOR"
     */
    public Double getMarkedness()
    {
        return 1 - ( this.getPositivePredictiveValue() + this.getNegativePredictiveValue() );
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>Diagnostic odds ratio (DOR)</li>
     * </ul>
     * @return a Double value rapresentative of "DOR"
     */
    public Double getDiagnosticOddsRatio()
    {
        return this.getPositiveLikelihoodRatio() / this.getNegativeLikelihoodRatio();
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>Balanced accuracy (BA)</li>
     * </ul>
     * @return a Double value rapresentative of "BA"
     */
    public Double getBalancedAccuracy()
    {
        return ( this.getTruePositiveRate() + this.getTrueNegativeRate() ) / 2;
    }

    /**
     * this function calculate and return:
     * <ul>
     *      <li>F1 Score (F1S)</li>
     * </ul>
     * @return a Double value rapresentative of "F1S"
     */
    public Double getF1Score()
    {
        return ( 2 * this.confusionMatrix.get("TP")) / ( 2 * this.confusionMatrix.get("TP") + this.confusionMatrix.get("FP") + this.confusionMatrix.get("FN") );
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>Fowlkes–Mallows index (FM)</li>
     * </ul>
     * @return a Double value rapresentative of "FM"
     */
    public Double getFowlkesMallowsIndex()
    {
        return Math.sqrt( this.getPositivePredictiveValue() + this.getTruePositiveRate() );
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>phi</li>
     *      <li>Matthews Correlation Coefficient (MCC)</li>
     * </ul>
     * @return a Double value rapresentative of "MCC"
     */
    public Double getMatthewsCorrelationCoefficient()
    {
        return Math.sqrt( ( this.getTruePositiveRate() * this.getTrueNegativeRate() * this.getPositivePredictiveValue() * this.getNegativePredictiveValue() ) ) -
                Math.sqrt( ( this.getFalseNegativeRate() * this.getFalsePositiveRate() * this.getFalseOmissionRate() * this.getFalseDiscoveryRate() ) );
    }


    /**
     * this function calculate and return:
     * <ul>
     *      <li>Threat score (TS)</li>
     *      <li>critical success index (CSI)</li>
     *      <li>Jaccard index</li>
     * </ul>
     * @return a Double value rapresentative of "TS"
     */
    public Double getThreatScore()
    {
        return ( this.confusionMatrix.get("TP")) / ( this.confusionMatrix.get("TP") + this.confusionMatrix.get("FP") + this.confusionMatrix.get("FN") );
    }

}