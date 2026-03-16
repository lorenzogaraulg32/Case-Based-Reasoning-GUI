package testprogettazione;

import org.junit.jupiter.api.Test;


import java.util.HashMap;



public class testModifyHashTableInsideaClass {

    public class HashInClass {

        public HashMap<String, String> caseResults;
        public HashInClass()
        {
            caseResults = new HashMap<>();
            this.caseResults.put("test", "ciao");
            this.caseResults.put("test2", "ciao2");
            this.caseResults.put("test3", "ciao3");
        }

        public HashMap<String, String> getCaseResults()
        {
            return caseResults;
        }

    }


    @Test
    public void testMetadataWithHashMap()
    {
        HashInClass hashInClass = new HashInClass();

        //modifico l'hashmap
        HashMap<String, String> HashFromClass = hashInClass.getCaseResults();
        HashFromClass.put("inpiu", "mannaggia");

        System.out.println("HashFromClass: " + HashFromClass);


        //provo a richiedere l'hashmap della classe
        HashMap<String, String> HashFromClass2 = hashInClass.getCaseResults();
        System.out.println("HashFromClass2: " + HashFromClass2);

    }



}
