package cbrlib.plugin_components.strategyvalidation;

import cbrlib.caso.Case;
import cbrlib.packagedata.validationstrategy.ValidationStrategy;

import java.util.ArrayList;
import java.util.HashMap;

public class LeaveOneOut implements ValidationStrategy {

    public LeaveOneOut() {}


    @Override
    public int getTotalIterations(int datasetSize)
    {
        return datasetSize;
    }


    @Override
    public HashMap<Integer,Case> getTestSet(ArrayList<Case> dataset, int iteration)
    {
        //init
        HashMap<Integer,Case> test = new HashMap<>();
        test.put(iteration,dataset.remove(iteration));
        return test;
    }

}
