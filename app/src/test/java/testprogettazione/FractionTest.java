package testprogettazione;

import org.apache.commons.lang3.math.Fraction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FractionTest {

    @Test
    public void testMetadataWithHashMap()
    {
        Fraction tmp = Fraction.getFraction(4,3);

        System.out.println(tmp.doubleValue());


    }



}
