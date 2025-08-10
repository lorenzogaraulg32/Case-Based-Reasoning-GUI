package cbrlib.feature.type;

import cbrlib.feature.Feature;
import cbrlib.plugin_components.type_feature.feature.FeatureComposit;
import cbrlib.feature.default_type.FeatureString;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.metadata.default_type.MetadataBase;
import cbrlib.plugin_components.type_feature.metadata_feature.MetadataComposit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Hashtable;


public class FeatureCompositTest {
    
    // CONSTRUCTOR 1 TEST
    @Test void Constructor1createELM()
    {
        Hashtable<String,Integer> testTmp = new Hashtable<String,Integer>();
        testTmp.put("S1", 1);
        testTmp.put("S2", 0);
        testTmp.put("S3", 1);

        Feature elm = new FeatureComposit("nome1", testTmp);
        assertNotNull(elm);

        Feature elm2 = new FeatureComposit("nome1", testTmp);
        assertNotNull(elm2);

        //CBRelement elm4 = new CBRelmComposit();

    }

    @Test void Constructor1createELMError() 
    {
        Hashtable<String,Integer> testTmp = new Hashtable<String,Integer>();
        testTmp.put("S1", 1);
        testTmp.put("S2", 0);
        testTmp.put("S3", 1);

        
        assertThrows(IllegalArgumentException.class, ()->{

            Feature elm = new FeatureComposit(null, testTmp);
            assertNull(elm);
        });




    }


    //altri test
    @Test void testGetvalore()
    {
        Hashtable<String,Integer> testTmp = new Hashtable<String,Integer>();
        testTmp.put("S1", 1);
        testTmp.put("S2", 0);
        testTmp.put("S3", 1);

        Feature elm = new FeatureComposit("nome1", testTmp);
        assertNotNull(elm);

        assertEquals("S3-S1",elm.getValore());

    }

    @Test void testGetIntegerByKey()
    {
        Hashtable<String,Integer> testTmp = new Hashtable<String,Integer>();
        testTmp.put("S1", 1);
        testTmp.put("S2", 0);
        testTmp.put("S3", 1);

        FeatureComposit elmCMP = new FeatureComposit("nome1", testTmp);
        assertNotNull(elmCMP);

        //CSVftrComposit elmCMP = (CSVftrComposit) elm;

        assertEquals(1,elmCMP.getIntegerValore("S1"));
        assertEquals(1,elmCMP.getIntegerValore("S3"));
        assertEquals(0,elmCMP.getIntegerValore("S2"));

    }



    @Test void testGetDistanceError1()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "nome1";
        metaD.range = "S1"+ MetadataBase.SEPARATOREMETADATI +"S2"+MetadataBase.SEPARATOREMETADATI+"S3";

        metaD.opzionale = true;
        metaD.strongRange = false; //strongrange non contato al momento
        metaD.funzionedistanza = "default";

        MetadataComposit metaDComp = new MetadataComposit(metaD);
        assertNotNull(metaDComp);


        Feature elm = metaDComp.newCBRfeature("S1-S3");
        assertNotNull(elm);

        Feature elm2 = new FeatureString("nome1", "S");
        assertNotNull(elm2);

        //errore se elemento passato è nullo
        assertThrows(IllegalArgumentException.class, ()-> elm.getDistance(null, metaDComp));

        //errore se elemento passato e di tipo divero
        assertThrows(IllegalArgumentException.class, ()-> elm.getDistance(elm2, metaDComp));
        //assertEquals(0.0, elm.getDistance(null, null));
    }


    @Test void testGetDistanceError2()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "nome1";
        metaD.range = "S1"+ MetadataBase.SEPARATOREMETADATI +"S2"+MetadataBase.SEPARATOREMETADATI+"S3";

        metaD.opzionale = true;
        metaD.strongRange = false; //strongrange non contato al momento
        metaD.funzionedistanza = "default";

        MetadataComposit metaDComp = new MetadataComposit(metaD);
        assertNotNull(metaDComp);


        /* *************************************************************** */

        Feature elm = metaDComp.newCBRfeature("S1-S3");
        assertNotNull(elm);

        /* *************************************************************** */
        Hashtable<String,Integer> testTmp = new Hashtable<String,Integer>();
        testTmp.put("S1", 0);
        testTmp.put("S2", 0);
        testTmp.put("S3", 1);

        Feature elm2 = new FeatureComposit("nome2",testTmp);
        assertNotNull(elm2);



        //errore se elemento passato è una feature diversa
        assertThrows(IllegalArgumentException.class, ()->{

            elm.getDistance(elm2,metaDComp);
        });

        //assertEquals(0.0, elm.getDistance(null, null));
    }




    @Test void testGetDistanceDefault()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "nome1";
        metaD.range = "S1"+ MetadataBase.SEPARATOREMETADATI +"S2"+MetadataBase.SEPARATOREMETADATI+"S3";

        metaD.opzionale = true;
        metaD.strongRange = false; //strongrange non contato al momento
        metaD.funzionedistanza = "default";

        MetadataComposit metaDComp = new MetadataComposit(metaD);
        assertNotNull(metaDComp);


        /*   range: S1;S2;S3       */

        Feature elm = metaDComp.newCBRfeature("S1-S3");
        assertNotNull(elm);

        /* *************************************************************** */

        Feature elm2 = metaDComp.newCBRfeature("S2");
        assertNotNull(elm2);


        //TODO add testing
        assertEquals(1.0, elm.getDistance(elm2,metaDComp));

    }


}

