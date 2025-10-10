package cbrlib.metadata.default_type;

import cbrlib.feature.Feature;
import cbrlib.metadata.MetadataProprieta;
import cbrlib.plugincomponentssystem.annotation.CommonName;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import cbrlib.plugin_components.type_feature.metadata_feature.MetadataDouble;

import java.util.ArrayList;
import java.util.Hashtable;

import static org.junit.jupiter.api.Assertions.*;

public class MetadataDoubleTest {

    @Test void testCreationAndValue()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.tipo = MetadataString.class.getAnnotation(CommonName.class).name();
        metaD.range = "2" + MetadataBase.SEPARATOREMETADATI + "124";

        metaD.opzionale = true;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";
        metaD.customProprieta = new Hashtable<>();

        MetadataDouble elm = new MetadataDouble(metaD);


        assertEquals("provanome", elm.getName());
        assertEquals(MetadataDouble.class.getAnnotation(CommonName.class).name(), elm.getTipo());
        assertEquals("2.0" + MetadataBase.SEPARATOREMETADATI + "124.0", elm.getRangeToString());


        ArrayList<String> rng = new ArrayList<>(); rng.add("2.0"); rng.add("124.0");
        assertEquals(rng.toString(), elm.getRange().toString());

    }

    @Test void testCreateObjnoRange()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        //metaD.tipo = TypeMetadata.CBRELMSTRING.label;
        //metaD.range = null;

        metaD.opzionale = true;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";
        metaD.customProprieta = new Hashtable<>();

        metaD.tipo = MetadataDouble.class.getAnnotation(CommonName.class).name();
        MetadataDouble elm1 = new MetadataDouble(metaD);
        assertNotNull(elm1);

        assertTrue(elm1.getRange().isEmpty());


    }


    /* ****************************************************************************************/

    @Test void testjRangeNULLCALLsetRange()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        //metaD.range = null; //range null

        metaD.opzionale = true;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";
        metaD.customProprieta = new Hashtable<>();

        MetadataDouble elm1 = new MetadataDouble(metaD);
        assertNotNull(elm1);

        assertTrue(elm1.getRange().isEmpty());

        assertThrows(IllegalArgumentException.class, ()->{
            elm1.setRange("ciao"); //only numbers
        });

        assertTrue(elm1.setRange("-5"));
        assertTrue(elm1.setRange("250"));

        assertEquals("-5.0" + MetadataBase.SEPARATOREMETADATI + "250.0", elm1.getRangeToString());

    }

    @Test void testjRangeBlankCALLsetRange()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = ""; //range vuoto

        metaD.opzionale = true;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";
        metaD.customProprieta = new Hashtable<>();


        MetadataDouble elm = new MetadataDouble(metaD);
        assertNotNull(elm);

        assertTrue(elm.getRange().isEmpty());

        assertTrue(elm.setRange("26"));
        assertTrue(elm.setRange("12"));
        assertTrue(elm.setRange("250"));
        assertFalse(elm.setRange("84"));

        assertEquals("12.0" + MetadataBase.SEPARATOREMETADATI + "250.0", elm.getRangeToString());

    }

    @Test void testjsiRangeFalseStrongRangeCALLsetRange()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = "12"+ MetadataBase.SEPARATOREMETADATI +"250";

        metaD.opzionale = true;
        metaD.strongRange = false; //strongrange true
        metaD.funzionedistanza = "default";
        metaD.customProprieta = new Hashtable<>();

        /* todo
         * se lo strong range è settato a fosse
         * permetto di aggiungere nuovi campi al range?
         *
         */
        MetadataDouble elm1 = new MetadataDouble(metaD);
        assertNotNull(elm1);

        assertFalse(elm1.getRange().isEmpty());

        //a range settato non è possibile aggiungere altri campi

        //assertFalse(elm1.setRange("ciao"));
        //assertFalse(elm1.setRange("ciao"));
        //assertFalse(elm1.setRange("poppo"));

        //assertEquals("ciao-poppo", elm1.getRangeToString());


    }

    /* *******************************************************/

    @Test void testToJsonObject()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = "12"+ MetadataBase.SEPARATOREMETADATI +"250";

        metaD.opzionale = true;
        metaD.strongRange = false; //strongrange true
        metaD.funzionedistanza = "default";
        metaD.customProprieta = new Hashtable<>();


        MetadataDouble elm1 = new MetadataDouble(metaD);
        assertNotNull(elm1);

        JsonObject jsnobj = elm1.toJsonObject();

        JsonObject expected = new JsonObject();
        expected.addProperty("nome","provanome");
        expected.addProperty("tipo","numero");
        expected.addProperty("range","12.0"+ MetadataBase.SEPARATOREMETADATI +"250.0");
        expected.addProperty("opzionale",true);
        expected.addProperty("strongRange",false);
        expected.addProperty("funzionedistanza","default");

        Hashtable<String,String> tmpExpected = new Hashtable<>();
        Gson gson = new Gson();
        JsonObject JsonObj = gson.toJsonTree(tmpExpected).getAsJsonObject();
        expected.add("customProprieta",gson.toJsonTree(JsonObj).getAsJsonObject());


        assertEquals(expected,jsnobj );


    }

    /* **********************************************************************************/

    @Test void testToCBRfeaturePiuStretto()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = "12"+ MetadataBase.SEPARATOREMETADATI +"250";

        metaD.opzionale = false;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";
        metaD.customProprieta = new Hashtable<>();

        /*
         * se lo strong range è settato a fosse
         * permetto di aggiungere nuovi campi al range?
         *
         */
        MetadataDouble elm1 = new MetadataDouble(metaD);
        assertNotNull(elm1);

        assertFalse(elm1.getRange().isEmpty());


        Feature dato = elm1.newCBRfeature("13");
        assertNotNull(dato);

        //non accetto non numeri
        assertThrows(IllegalArgumentException.class, ()->{

            Feature datoerr = elm1.newCBRfeature("paletta");
            assertNull(datoerr);
        });

        //dato non opzionale non può essere nullo
        assertThrows(IllegalArgumentException.class, ()->{

            Feature datoerr = elm1.newCBRfeature(null);
            assertNull(datoerr);
        });


        //strongRagne il valore non può essere fuori dal range
        assertThrows(IllegalArgumentException.class, ()->{

            Feature datoerr = elm1.newCBRfeature("260"); //upper bound
            assertNull(datoerr);
        });
        assertThrows(IllegalArgumentException.class, ()->{

            Feature datoerr = elm1.newCBRfeature("10"); //lower bound
            assertNull(datoerr);
        });

    }

    @Test void testToCBRfeatureOpzionale()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = "12"+ MetadataBase.SEPARATOREMETADATI +"250";

        metaD.opzionale = true;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";
        metaD.customProprieta = new Hashtable<>();

        /*
         * se lo strong range è settato a fosse
         * permetto di aggiungere nuovi campi al range?
         *
         */
        MetadataDouble elm1 = new MetadataDouble(metaD);
        assertNotNull(elm1);

        assertFalse(elm1.getRange().isEmpty());


        Feature dato = elm1.newCBRfeature("42");
        assertNotNull(dato);

        //dato opzionale, può essere nullo
        Feature dato1 = elm1.newCBRfeature(null);
        assertNotNull(dato1);


        //strongRagne il valore non può essere fuori dal range
        assertThrows(IllegalArgumentException.class, ()->{

            Feature datoerr = elm1.newCBRfeature("284");
            assertNull(datoerr);
        });

    }


    @Test void testToCBRfeatureNoStrongRange()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = "12"+ MetadataBase.SEPARATOREMETADATI +"250";

        metaD.opzionale = false;
        metaD.strongRange = false;
        metaD.funzionedistanza = "default";
        metaD.customProprieta = new Hashtable<>();

        /*
         * se lo strong range è settato a fosse
         * permetto di aggiungere nuovi campi al range?
         *
         */
        MetadataDouble elm1 = new MetadataDouble(metaD);
        assertNotNull(elm1);

        assertFalse(elm1.getRange().isEmpty());


        Feature dato = elm1.newCBRfeature("42");
        assertNotNull(dato);

        //dato non opzionale non può essere nullo
        assertThrows(IllegalArgumentException.class, ()->{

            Feature datoerr = elm1.newCBRfeature(null);
            assertNull(datoerr);
        });


        //strongRagne false il valore può essere fuori dal range
        Feature dato1 = elm1.newCBRfeature("284");
        assertNotNull(dato1);

    }


    @Test void testToCBRfeatureNoStrongRangeOpzionale()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = "12"+ MetadataBase.SEPARATOREMETADATI +"250";

        metaD.opzionale = true;
        metaD.strongRange = false;
        metaD.funzionedistanza = "default";
        metaD.customProprieta = new Hashtable<>();

        /*
         * se lo strong range è settato a fosse
         * permetto di aggiungere nuovi campi al range?
         *
         */
        MetadataDouble elm1 = new MetadataDouble(metaD);
        assertNotNull(elm1);

        assertFalse(elm1.getRange().isEmpty());


        Feature dato = elm1.newCBRfeature("42");
        assertNotNull(dato);

        //dato opzionale può essere nullo
        Feature dato1 = elm1.newCBRfeature(null);
        assertNotNull(dato1);


        //strongRagne false il valore può essere fuori dal range
        Feature dato2 = elm1.newCBRfeature("287");
        assertNotNull(dato2);



    }


}
