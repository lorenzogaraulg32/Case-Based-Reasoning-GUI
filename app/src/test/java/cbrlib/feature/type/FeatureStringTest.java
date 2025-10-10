package cbrlib.feature.type;

import cbrlib.feature.Feature;
import cbrlib.plugin_components.type_feature.feature.FeatureDouble;
import cbrlib.feature.default_type.FeatureString;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.metadata.default_type.MetadataBase;
import cbrlib.metadata.default_type.MetadataString;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FeatureStringTest {
    
    // CONSTRUCTOR 1 TEST
    @Test void Constructor1createELM()
    {

        Feature elm = new FeatureString("nome1", "S");
        assertNotNull(elm);

        Feature elm2 = new FeatureString("nome1", "N");
        assertNotNull(elm2);

    }

    @Test void Constructor1createELMError() 
    {
        assertThrows(IllegalArgumentException.class, ()->{

            Feature elm = new FeatureString(null, "P");
            assertNull(elm);
        });

    }


    //altri test
    @Test void testget1()
    {

        Feature elm = new FeatureString("nome1", "S");
        assertNotNull(elm);

        assertEquals("nome1",elm.getname());

        assertEquals("S",elm.getValore());
    }


    @Test void testGetDistanceError1()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "nome1";
        metaD.tipo = MetadataString.class.getAnnotation(CommonName.class).name();
        metaD.range = "S"+ MetadataBase.SEPARATOREMETADATI +"N"; //SEPARATORE: ";"

        metaD.opzionale = true;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";

        MetadataString metaDStr = new MetadataString(metaD);


        Feature elm = new FeatureString("nome1", "S");
        assertNotNull(elm);

        Feature elm2 = new FeatureDouble("nome1", 21.0);
        assertNotNull(elm2);

        //errore se elemento passato è nullo
        assertThrows(IllegalArgumentException.class, ()->{

            elm.getDistance(null, metaDStr);
        });

        //errore se elemento passato e di tipo divero
        assertThrows(IllegalArgumentException.class, ()->{

            elm.getDistance(elm2, metaDStr);
        });
        //assertEquals(0.0, elm.getDistance(null, null));
    }

    

    @Test void testGetDistanceError2()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "nome1";
        metaD.tipo = MetadataString.class.getAnnotation(CommonName.class).name();
        metaD.range = "S"+ MetadataBase.SEPARATOREMETADATI +"N"; //SEPARATORE: ";"

        metaD.opzionale = true;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";

        MetadataString metaDStr = new MetadataString(metaD);


        Feature elm = new FeatureString("nome1", "S");
        assertNotNull(elm);

        Feature elm2 = new FeatureString("nome2", "N");
        assertNotNull(elm2);

        //errore se elemento passato è una feature diversa
        assertThrows(IllegalArgumentException.class, ()->{

            elm.getDistance(elm2, metaDStr);
        });

        //assertEquals(0.0, elm.getDistance(null, null));
    }
    

    @Test void testGetDistanceDefault()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "nome1";
        metaD.tipo = MetadataString.class.getAnnotation(CommonName.class).name();
        metaD.range = "S"+ MetadataBase.SEPARATOREMETADATI +"N"; //SEPARATORE: ";"

        metaD.opzionale = true;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";

        MetadataString metaDStr = new MetadataString(metaD);


        Feature elm = new FeatureString("nome1", "S");
        assertNotNull(elm);

        Feature elm2 = new FeatureString("nome1", "N");
        assertNotNull(elm2);

        assertEquals(1.0, elm.getDistance(elm2,metaDStr));

        Feature elm3 = new FeatureString("nome1", "S");
        assertNotNull(elm3);

        assertEquals(0.0, elm.getDistance(elm3,metaDStr));


    }

    /* test per il selezionare le distanze di default*/
    @Test void testGetDistancenonDefault()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "nome1";
        metaD.tipo = MetadataString.class.getAnnotation(CommonName.class).name();
        metaD.range = "S1"+ MetadataBase.SEPARATOREMETADATI +"N2"; //SEPARATORE: ";"

        metaD.opzionale = true;
        metaD.strongRange = true;
        metaD.funzionedistanza = "Levenshtein";

        MetadataString metaDStr = new MetadataString(metaD);


        Feature elm = new FeatureString("nome1", "S1");
        assertNotNull(elm);

        Feature elm2 = new FeatureString("nome1", "N2");
        assertNotNull(elm2);

        assertEquals(2.0, elm.getDistance(elm2,metaDStr));

        Feature elm3 = new FeatureString("nome1", "S1");
        assertNotNull(elm3);

        assertEquals(0.0, elm.getDistance(elm3,metaDStr));


    }



}

