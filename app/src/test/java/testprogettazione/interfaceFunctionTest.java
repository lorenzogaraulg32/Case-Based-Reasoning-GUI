package testprogettazione;


import cbrlib.packagedata.classificazione.validation.MulticlassConfusionMatrix;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.function.ToDoubleFunction;


public class interfaceFunctionTest {

    public class testClass
    {
        private final Double classScore;

        public  testClass(Double classScore)
        {
            this.classScore = classScore;
        }

        public  Double getClassScore()
        {
            return classScore;
        }

        public Double getClassScoreWithArgument(Double increment)
        {
            return classScore+increment;
        }


    }

    private double getAverageClassScore(ArrayList<testClass> arrayValue , ToDoubleFunction<testClass> extractor)
    {
        double sum = 0.0;
        for (testClass matrix : arrayValue)
        {
            sum += extractor.applyAsDouble(matrix);
        }
        return sum / arrayValue.size();
    }



    @Test
    public void interfaceFunctionTest1()
    {
        ArrayList<testClass> arrayValue = new ArrayList<>();
        arrayValue.add(new testClass(1.0));
        arrayValue.add(new testClass(1.0));
        arrayValue.add(new testClass(2.0));
        arrayValue.add(new testClass(3.0));
        arrayValue.add(new testClass(4.0));

        Double valore1 = getAverageClassScore(arrayValue, testClass::getClassScore);
        System.out.println(valore1);

        Double valore2 = getAverageClassScore(arrayValue, m->m.getClassScoreWithArgument(0.0));
        System.out.println(valore2);
    }


}
