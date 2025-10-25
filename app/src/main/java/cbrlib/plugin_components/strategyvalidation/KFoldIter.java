package cbrlib.plugin_components.strategyvalidation;

import cbrlib.caso.Case;
import cbrlib.packagedata.validationstrategy.ValidationStrategy;

import java.util.ArrayList;

public class KFoldIter implements ValidationStrategy {


    private final int testSetSize;
    ArrayList<Integer> TestSetIndex;

    public KFoldIter(int testSetSize)
    {
        this.testSetSize = testSetSize;
        this.TestSetIndex = null;
    }

    @Override
    public int getTotalIterations(int datasetSize)
    {
        return datasetSize / testSetSize;
    }

    public ArrayList<Integer> getTestSetIndex()
    {
        return this.TestSetIndex;
    }


    @Override
    public ArrayList<Case> getTestSet(ArrayList<Case> dataset, int iteration)
    {
        //init
        ArrayList<Case> TestSet = new ArrayList<>();
        this.TestSetIndex = new ArrayList<>();

        //set lower bount
        int startIdx = iteration * testSetSize;
        //check if upper bound is valid
        int endIdx = Math.min(startIdx + testSetSize, dataset.size());

        for (int i = startIdx; i < endIdx; i++)
        {
            TestSetIndex.add(i);
            TestSet.add(dataset.get(i));
        }

        // Salva gli indici del test set per riferimento futuro
        TestSetIndex = new ArrayList<>();
        for (int i = startIdx; i < endIdx; i++)
        {
            TestSetIndex.add(i);
        }

        return TestSet;
    }

}
