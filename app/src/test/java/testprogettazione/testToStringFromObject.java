package testprogettazione;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;

public class testToStringFromObject {

    @Test
    public void test1ToStringFromObject()
    {
        String n1 = "ciao";
        int n2 = 2;
        Integer n3 = 3;
        double n4 = 4.2;
        Double n5 = 5.5;

        ArrayList<Object> array = new ArrayList<>();
        array.add(n1);
        array.add(n2);
        array.add(n3);
        array.add(n4);
        array.add(n5);

        System.out.println(array.toString());
        System.out.println(array.get(1).toString());


    }


}
