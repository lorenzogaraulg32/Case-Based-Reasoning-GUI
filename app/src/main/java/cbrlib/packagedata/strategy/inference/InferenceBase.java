package cbrlib.packagedata.strategy.inference;

import cbrlib.caso.CaseResult;
import cbrlib.logging_exception.logger.Logger;
import cbrlib.packagedata.strategy.Strategy;

import java.util.ArrayList;

public abstract class InferenceBase extends Strategy {

    protected String nameTargetFeature;
    protected ArrayList<CaseResult> Analyzeset;
    protected Integer AnalyzedCases;

    protected Boolean load_completed = false;


    public void load(ArrayList<CaseResult> analizeResult, String nameFeature)
    {
        //set data
        this.Analyzeset = analizeResult;
        this.nameTargetFeature = nameFeature;

        load_completed = true;
    }


    protected void validateStateForInference()
    {
        if ( !this.RequireParametersSet || !this.load_completed )
        {
            Logger.writeLogsErr("Inference", "Parameters and CaseResult must be set before calling this method");
            throw new IllegalStateException("Parameters and CaseResult must be set before calling this method");
        }
    }






}
