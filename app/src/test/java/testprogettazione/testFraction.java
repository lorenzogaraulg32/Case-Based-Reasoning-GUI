package testprogettazione;

import cbrlib.metadata.MetadataProprieta;
import com.google.gson.Gson;
import org.apache.commons.lang3.math.Fraction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class testFraction {

    @Test
    public void testMetadataWithHashMap()
    {
        Fraction tmp = Fraction.getFraction(4,3);

        System.out.println(tmp.doubleValue());


    }



}
