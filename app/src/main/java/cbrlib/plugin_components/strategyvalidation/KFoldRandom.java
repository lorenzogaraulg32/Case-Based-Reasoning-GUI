package cbrlib.plugin_components.strategyvalidation;

import cbrlib.caso.Case;
import cbrlib.packagedata.validationstrategy.ValidationStrategy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class KFoldRandom implements ValidationStrategy {


    private final int testSetSize;

    public KFoldRandom(int testSetSize)
    {
        this.testSetSize = testSetSize;

    }

    @Override
    public int getTotalIterations(int datasetSize)
    {
        return 1;
    }

    @Override
    public HashMap<Integer,Case> getTestSet(ArrayList<Case> dataset, int iteration)
    {
        //init
        HashMap<Integer,Case> TestSet = new HashMap<>();

        Random random = new Random();
        for (int i = 0; i < this.testSetSize; i++)
        {
            int index = random.nextInt(0,dataset.size());
            TestSet.put(index,dataset.remove(index));
        }


        return TestSet;
    }

}
