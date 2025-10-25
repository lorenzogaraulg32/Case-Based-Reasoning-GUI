package cbrlib.plugin_components.strategyvalidation;

import cbrlib.caso.Case;
import cbrlib.packagedata.validationstrategy.ValidationStrategy;

import java.util.ArrayList;
import java.util.HashMap;

public class LeaveOneOut implements ValidationStrategy {

    ArrayList<Integer> TestSetIndex = null;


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
        this.TestSetIndex = new ArrayList<>();

        this.TestSetIndex.add(iteration);
        test.put(iteration,dataset.remove(iteration));
        return test;
    }

}
