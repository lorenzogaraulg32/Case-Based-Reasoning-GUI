package cbrlib.plugin_components.strategyvalidation;

import cbrlib.caso.Case;
import cbrlib.packagedata.validationstrategy.ValidationStrategy;

import java.util.ArrayList;
import java.util.HashMap;

public class KFoldIter implements ValidationStrategy {


    private final int testSetSize;


    public KFoldIter(int testSetSize)
    {
        this.testSetSize = testSetSize;

    }

    @Override
    public int getTotalIterations(int datasetSize)
    {
        return datasetSize / testSetSize;
    }


    @Override
    public HashMap<Integer,Case> getTestSet(ArrayList<Case> dataset, int iteration)
    {
        //init
        HashMap<Integer,Case> TestSet = new HashMap<>();


        //set lower bount
        int startIdx = iteration * testSetSize;
        //check if upper bound is valid
        int endIdx = Math.min(startIdx + testSetSize, dataset.size());

        for (int i = startIdx; i < endIdx; i++)
        {
            TestSet.put(i,dataset.remove(i));
        }

        return TestSet;
    }

}
