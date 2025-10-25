package cbrlib.plugin_components.strategyvalidation;

import cbrlib.caso.Case;
import cbrlib.packagedata.validationstrategy.ValidationStrategy;

import java.util.ArrayList;
import java.util.Random;

public class KFoldRandom implements ValidationStrategy {


    private final int testSetSize;
    ArrayList<Integer> TestSetIndex;

    public KFoldRandom(int testSetSize)
    {
        this.testSetSize = testSetSize;
        this.TestSetIndex = null;
    }

    @Override
    public int getTotalIterations(int datasetSize)
    {
        return 1;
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

        Random random = new Random();
        for (int i = 0; i < this.testSetSize; i++)
        {
            int index = random.nextInt(0,dataset.size());
            this.TestSetIndex.add(index);
            TestSet.add(dataset.remove(index));
        }


        return TestSet;
    }

}
