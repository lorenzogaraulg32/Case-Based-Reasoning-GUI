package testprogettazione;


import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.function.ToDoubleFunction;


public class InterfaceFunctionTest {

    public class TestClass
    {
        private final Double classScore;

        public TestClass(Double classScore)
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

    private double getAverageClassScore(ArrayList<TestClass> arrayValue , ToDoubleFunction<TestClass> extractor)
    {
        double sum = 0.0;
        for (TestClass matrix : arrayValue)
        {
            sum += extractor.applyAsDouble(matrix);
        }
        return sum / arrayValue.size();
    }



    @Test
    public void interfaceFunctionTest1()
    {
        ArrayList<TestClass> arrayValue = new ArrayList<>();
        arrayValue.add(new TestClass(1.0));
        arrayValue.add(new TestClass(1.0));
        arrayValue.add(new TestClass(2.0));
        arrayValue.add(new TestClass(3.0));
        arrayValue.add(new TestClass(4.0));

        Double valore1 = getAverageClassScore(arrayValue, TestClass::getClassScore);
        System.out.println(valore1);

        Double valore2 = getAverageClassScore(arrayValue, m->m.getClassScoreWithArgument(0.0));
        System.out.println(valore2);
    }


}
