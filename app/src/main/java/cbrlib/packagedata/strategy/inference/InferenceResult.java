package cbrlib.packagedata.strategy.inference;

import java.util.Hashtable;

//valore di raccomandazione
public class InferenceResult<T> {


    private final T result;
    public final Integer analyzedPopulationInc;

    private final Hashtable<String, String> stringResultInfo;
    private final Hashtable<String, Double> numericResultInfo;



    /**
     * create empty Result
     */
    public InferenceResult()
    {
        this.result = null;
        this.stringResultInfo = new Hashtable<>();
        this.numericResultInfo =  new Hashtable<>();
        this.analyzedPopulationInc = 0;
    }

    /**
     * create
     */
    public InferenceResult(T result, Integer analyzedPopulationInc)
    {
        this.result = result;
        this.stringResultInfo = new Hashtable<>();
        this.numericResultInfo =  new Hashtable<>();
        this.analyzedPopulationInc = analyzedPopulationInc;
    }


    public InferenceResult(T result,
                           Hashtable<String, String> stringResultInfo,
                           Hashtable<String, Double> numericResultInfo,
                           Integer AnalyzedPopulationInc)
    {
        this.result = result;
        this.stringResultInfo = stringResultInfo;
        this.numericResultInfo = numericResultInfo;
        this.analyzedPopulationInc = AnalyzedPopulationInc;
    }


    /**
     * return the result elaborated
     * @return the inference result
     */
    public T getResult()
    {
        return result;
    }
    public  Integer getAnalyzedPopulationInc()
    {
        return analyzedPopulationInc;
    }


    public Hashtable<String, String> getStringResultInfo() {return stringResultInfo;}

    public Hashtable<String, Double> getNumericResultInfo() {return numericResultInfo;}

}


//  /\_/\
// ( o.o )
//  > ^ <
