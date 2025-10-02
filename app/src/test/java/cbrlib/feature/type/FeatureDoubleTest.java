package cbrlib.feature.type;

import cbrlib.feature.Feature;
import cbrlib.plugin_components.type_feature.feature.FeatureDouble;
import cbrlib.feature.default_type.FeatureString;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.metadata.default_type.MetadataBase;
import cbrlib.plugin_components.type_feature.metadata_feature.MetadataDouble;
import cbrlib.plugincomponentssystem.loaderplugin.LoaderPluginable;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.Hashtable;

import static org.junit.jupiter.api.Assertions.*;


public class FeatureDoubleTest {

    @BeforeAll
    public static void setUp () throws IOException
    {
        //LoaderPluginable.LoadPluginable();
    }


    // CONSTRUCTOR 1 TEST
    @Test void Constructor1createELM() throws Exception 
    {

        Feature elm = new FeatureDouble("nome1", 5.0);
        assertNotNull(elm);

        Feature elm2 = new FeatureDouble("nome1", 8.0);
        assertNotNull(elm2);

    }

    @Test void Constructor1createELMError() 
    {
        assertThrows(IllegalArgumentException.class, ()->{

            Feature elm = new FeatureDouble(null, 7.0);
        });

    }



    @Test void testGetDistanceError1() throws Exception 
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "nome1";
        metaD.range = "2"+ MetadataBase.SEPARATOREMETADATI +"250";

        metaD.opzionale = true;
        metaD.strongRange = false; //strongrange true
        metaD.funzionedistanza = "default";
        metaD.customProprieta = new Hashtable<>();


        MetadataDouble metaDComp = new MetadataDouble(metaD);


        metaDComp.newCBRfeature("21");
        Feature elm = metaDComp.newCBRfeature("21");
        assertNotNull(elm);

        Feature elm2 = new FeatureString("nome1", "S");
        assertNotNull(elm2);

        //errore se elemento passato è nullo
        assertThrows(IllegalArgumentException.class, ()->{

            elm.getDistance(null, metaDComp);
        });

        //errore se elemento passato e di tipo divero
        assertThrows(IllegalArgumentException.class, ()->{

            elm.getDistance(elm2, metaDComp);
        });
        //assertEquals(0.0, elm.getDistance(null, null));
    }


    @Test void testGetDistanceError2() throws Exception 
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "nome1";
        metaD.range = "2"+ MetadataBase.SEPARATOREMETADATI +"250";

        metaD.opzionale = true;
        metaD.strongRange = false; //strongrange true
        metaD.funzionedistanza = "default";
        metaD.customProprieta = new Hashtable<>();

        MetadataDouble metaDComp = new MetadataDouble(metaD);



        Feature elm = metaDComp.newCBRfeature("21");
        assertNotNull(elm);

        Feature elm2 = new FeatureDouble("nome2", 8.0);
        assertNotNull(elm2);

        //errore se elemento passato è una feature diversa
        assertThrows(IllegalArgumentException.class, ()->{

            elm.getDistance(elm2, metaDComp);
        });

        //assertEquals(0.0, elm.getDistance(null, null));
    }


    @Test void testGetDistanceDefault() throws Exception 
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "nome1";
        metaD.range = "2"+ MetadataBase.SEPARATOREMETADATI +"250";

        metaD.opzionale = true;
        metaD.strongRange = false; //strongrange true
        metaD.funzionedistanza = "default";
        metaD.customProprieta = new Hashtable<>();

        MetadataDouble metaDComp = new MetadataDouble(metaD);



        Feature elm = new FeatureDouble("nome1", 8.0);
        assertNotNull(elm);

        Feature elm2 = new FeatureDouble("nome1", 10.0);
        assertNotNull(elm2);

        assertTrue((elm.getDistance(elm2, metaDComp) < 1.0) && (elm.getDistance(elm2, metaDComp) > 0.0) );

    }


}
