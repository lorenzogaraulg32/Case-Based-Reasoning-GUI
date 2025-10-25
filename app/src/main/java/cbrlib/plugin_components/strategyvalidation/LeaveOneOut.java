package cbrlib.plugin_components.strategyvalidation;

import cbrlib.caso.Case;
import cbrlib.packagedata.validationstrategy.ValidationStrategy;

import java.util.ArrayList;

public class LeaveOneOut implements ValidationStrategy {

    ArrayList<Integer> TestSetIndex = null;


    public LeaveOneOut() {}


    @Override
    public int getTotalIterations(int datasetSize)
    {
        return datasetSize;
    }

    @Override
    public ArrayList<Integer> getTestSetIndex() {
        return this.TestSetIndex;
    }


    @Override
    public ArrayList<Case> getTestSet(ArrayList<Case> dataset, int iteration)
    {
        //init
        ArrayList<Case> test = new ArrayList<>();
        this.TestSetIndex = new ArrayList<>();

        this.TestSetIndex.add(iteration);
        test.add(dataset.remove(iteration));
        return test;
    }

}
