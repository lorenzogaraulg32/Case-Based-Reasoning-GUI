package cbrlib.packagedata.strategy.inference;

import cbrlib.caso.CaseResult;
import cbrlib.logging_exception.logger.Logger;
import cbrlib.packagedata.strategy.Strategy;

import java.util.ArrayList;

public abstract class InferenceBase extends Strategy {


    protected Integer AnalyzedCases;

    protected Boolean load_completed = false;


    protected void validateStateForInference()
    {
        if ( !this.RequireParametersSet)
        {
            Logger.writeLogsErr("Inference", "Parameters must be set before calling this method");
            throw new IllegalStateException("Parameters must be set before calling this method");
        }
    }






}
