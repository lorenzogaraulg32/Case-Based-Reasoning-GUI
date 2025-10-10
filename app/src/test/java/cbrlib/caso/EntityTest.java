package cbrlib.caso;


import cbrlib.feature.Feature;
import cbrlib.feature.default_type.FeatureString;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.metadata.default_type.MetadataBase;
import cbrlib.metadata.Metadata;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import cbrlib.metadata.default_type.MetadataString;
import org.junit.jupiter.api.Test;

import java.util.Hashtable;

import static org.junit.jupiter.api.Assertions.*;

public class EntityTest {

    // CONSTRUCTOR CBRelmtoStringConf
    @Test void Constructor1record()
    {
        Case record = new Case();
        assertEquals(true, record.isEmpty());

        Feature elm = new FeatureString("nome1", "S");
        assertNotNull(elm);

        Feature elm2 = new FeatureString("nome2", "S3");
        assertNotNull(elm2);

        record.addFeature(elm.getname(),elm);
        record.addFeature(elm2.getname(),elm2);
        assertEquals(2,record.FeatureNumber());

    }

    @Test void add2EqualsFeatureError()
    {
        Case record = new Case();

        Feature elm = new FeatureString("nome1", "S");
        assertNotNull(elm);

        Feature elm2 = new FeatureString("nome1", "S3");
        assertNotNull(elm2);

        record.addFeature(elm.getname(),elm);
        assertThrows(IllegalArgumentException.class, ()->{
            record.addFeature(elm2.getname(),elm2);
        });

        assertEquals(1,record.FeatureNumber());
        assertEquals("S",record.getFeature("nome1").getValore());
    }

    /******************************************************************************************** */

    @Test void removeFeatureFromRecord()
    {
        Case record = new Case();

        Feature elm = new FeatureString("nome1", "S");
        assertNotNull(elm);

        Feature elm2 = new FeatureString("nome1", "S3");
        assertNotNull(elm2);

        record.addFeature(elm.getname(),elm);
        record.removeFeature("nome1");

        record.addFeature(elm2.getname(),elm2);

        assertEquals(1,record.FeatureNumber());
        assertEquals("S3",record.getFeature("nome1").getValore());

    }

    @Test void someEntryAreNULL()
    {
        Case record = new Case();

        Feature elm = new FeatureString("nome1", "S");
        assertNotNull(elm);
        record.addFeature(elm.getname(),elm);


        Feature elm2 = new FeatureString("nome2", null);
        assertNotNull(elm2);
        record.addFeature(elm2.getname(),elm2);


        Feature elm3 = new FeatureString("nome3", "lollo");
        assertNotNull(elm3);
        record.addFeature(elm3.getname(),elm3);

        assertEquals(3,record.FeatureNumber());
        assertEquals(2,record.FeatureNotNULL());

    }

    /******************************************************************************************** */

    @Test void recorddContainsByNome()
    {
        Case record = new Case();

        Feature elm = new FeatureString("nome1", "S");
        assertNotNull(elm);
        record.addFeature(elm.getname(),elm);


        Feature elm2 = new FeatureString("nome2", null);
        assertNotNull(elm2);
        record.addFeature(elm2.getname(),elm2);


        Feature elm3 = new FeatureString("nome3", "lollo");
        assertNotNull(elm3);
        record.addFeature(elm3.getname(),elm3);

        assertEquals(true,record.ContainsByName("nome3"));
        assertEquals(false,record.ContainsByName("poppo"));

    }

    /******************************************************************************************** */

    @Test void calcolateDistanceDistanzaMassima()
    {
        //createMetadata nome1
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "nome1";
        metaD.tipo = MetadataString.class.getAnnotation(CommonName.class).name();
        metaD.range = "S1"+ MetadataBase.SEPARATOREMETADATI + "S2"+ MetadataBase.SEPARATOREMETADATI + "S3";

        metaD.opzionale = false;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";
        MetadataString nome1Feature = new MetadataString(metaD);

        //createMetadata nome2
        MetadataProprieta metaD2 = new MetadataProprieta();
        metaD2.nome = "nome2";
        metaD2.tipo = MetadataString.class.getAnnotation(CommonName.class).name();
        metaD2.range = "pippo"+ MetadataBase.SEPARATOREMETADATI +"porlo";

        metaD2.opzionale = true;
        metaD2.strongRange = true;
        metaD2.funzionedistanza = "default";

        MetadataString nome2Feature = new MetadataString(metaD2);

        //hashtable contenente tutti i metadati
        Hashtable<String, Metadata> conf = new Hashtable<String, Metadata>();
        conf.put(nome1Feature.getName(),nome1Feature);
        conf.put(nome2Feature.getName(),nome2Feature);

        //hashtable contenente come usare le feature durante il calcolo della distanza
        Hashtable<String, Integer> featureUsage = new Hashtable<>();
        featureUsage.put(nome1Feature.getName(),1);
        featureUsage.put(nome2Feature.getName(),1);

        //record 1 -------------------------------
        Case record = new Case();

        Feature elm = nome1Feature.newCBRfeature("S1");
        assertNotNull(elm);
        record.addFeature(elm.getname(),elm);

        Feature elm2 = nome2Feature.newCBRfeature("pippo");
        assertNotNull(elm2);
        record.addFeature(elm2.getname(),elm2);

        //record 2 -------------------------------------
        Case record2 = new Case();

        elm = nome1Feature.newCBRfeature("S2");
        assertNotNull(elm);
        record2.addFeature(elm.getname(),elm);

        elm2 = nome2Feature.newCBRfeature(null);
        assertNotNull(elm2);
        record2.addFeature(elm2.getname(),elm2);


        assertEquals(1.0 , record.getDistance(record2,conf, featureUsage) );


    }







    
}
