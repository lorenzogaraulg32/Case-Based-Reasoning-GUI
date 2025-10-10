package cbrlib.metadata.default_type;

import cbrlib.feature.Feature;
import cbrlib.plugin_components.type_feature.metadata_feature.MetadataDouble;
import cbrlib.plugincomponentssystem.annotation.CommonName;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import cbrlib.metadata.MetadataProprieta;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Hashtable;


public class MetadataStringTest {
    
    @Test void testCreationAndValue()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.tipo = MetadataString.class.getAnnotation(CommonName.class).name();
        metaD.range = "s1"+ MetadataBase.SEPARATOREMETADATI +"s2"+ MetadataBase.SEPARATOREMETADATI +"s3"; //SEPARATORE: ";"

        metaD.opzionale = true;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";

        MetadataString elm = new MetadataString(metaD);
        

        assertEquals("provanome", elm.getName());
        assertEquals(MetadataString.class.getAnnotation(CommonName.class).name(), elm.getTipo());
        assertEquals("s1"+ MetadataBase.SEPARATOREMETADATI +"s2"+ MetadataBase.SEPARATOREMETADATI +"s3", elm.getRangeToString());
        

        //System.out.println(StringUtils.getLevenshteinDistance( metaD.toString(), elm.toStringJson() ));
        //assertEquals(metaD.toString(), elm.toJsonObject().toString());

        
        ArrayList<String> rng = new ArrayList<String>(); rng.add("s1"); rng.add("s2"); rng.add("s3");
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

        metaD.tipo = MetadataDouble.class.getAnnotation(CommonName.class).name();
        MetadataString elm1 = new MetadataString(metaD);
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

        MetadataString elm1 = new MetadataString(metaD);
        assertNotNull(elm1);

        assertTrue(elm1.getRange().isEmpty());

        assertTrue(elm1.setRange("ciao"));
        assertFalse(elm1.setRange("ciao"));
        assertTrue(elm1.setRange("poppo"));

        assertEquals("ciao"+ MetadataBase.SEPARATOREMETADATI +"poppo", elm1.getRangeToString());

    }

    @Test void testjRangeBlankCALLsetRange()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = ""; //range vuoto

        metaD.opzionale = true;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";


        MetadataString elm = new MetadataString(metaD);
        assertNotNull(elm);

        assertTrue(elm.getRange().isEmpty());

        assertTrue(elm.setRange("ciao"));
        assertFalse(elm.setRange("ciao"));
        assertTrue(elm.setRange("poppo"));

        assertEquals("ciao"+ MetadataBase.SEPARATOREMETADATI +"poppo", elm.getRangeToString());

    }



    @Test void testjsiRangeStrongRangeCALLsetRange()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = "ciao"+ MetadataBase.SEPARATOREMETADATI +"poppo";

        metaD.opzionale = true;
        metaD.strongRange = true; //strongrange true
        metaD.funzionedistanza = "default";


        MetadataString elm1 = new MetadataString(metaD);
        assertNotNull(elm1);

        assertFalse(elm1.getRange().isEmpty());

        //a range settato non è possibile aggiungere altri campi
        assertFalse(elm1.setRange("ciao"));
        assertFalse(elm1.setRange("ciao"));
        assertFalse(elm1.setRange("poppo"));

        assertEquals("ciao"+ MetadataBase.SEPARATOREMETADATI +"poppo", elm1.getRangeToString());


    }

    @Test void testjsiRangeFalseStrongRangeCALLsetRange()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = "ciao"+ MetadataBase.SEPARATOREMETADATI +"poppo";

        metaD.opzionale = true;
        metaD.strongRange = false; //strongrange true
        metaD.funzionedistanza = "default";

        /* todo
        * se lo strong range è settato a fosse
        * permetto di aggiungere nuovi campi al range?
        *
        */
        MetadataString elm1 = new MetadataString(metaD);
        assertNotNull(elm1);

        assertFalse(elm1.getRange().isEmpty());

        //a range settato non è possibile aggiungere altri campi
        //assertFalse(elm1.setRange("ciao"));
        //assertFalse(elm1.setRange("ciao"));
        //assertFalse(elm1.setRange("poppo"));

        //assertEquals("ciao-poppo", elm1.getRangeToString());


    }

    /* ***********************************************************************/

    @Test void testToJsonObject()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = "ciao"+ MetadataBase.SEPARATOREMETADATI +"poppo";

        metaD.opzionale = true;
        metaD.strongRange = false; //strongrange true
        metaD.funzionedistanza = "default";
        metaD.customProprieta = new Hashtable<>();


        MetadataString elm1 = new MetadataString(metaD);
        assertNotNull(elm1);

        JsonObject jsnobj = elm1.toJsonObject();

        JsonObject expected = new JsonObject();
        expected.addProperty("nome","provanome");
        expected.addProperty("tipo", MetadataString.class.getAnnotation(CommonName.class).name());
        expected.addProperty("range","ciao;poppo");
        expected.addProperty("opzionale",true);
        expected.addProperty("strongRange",false);
        expected.addProperty("funzionedistanza","default");

        Hashtable<String,String> tmpExpected = new Hashtable<>();
        Gson gson = new Gson();
        JsonObject JsonObj = gson.toJsonTree(tmpExpected).getAsJsonObject();
        expected.add("customProprieta",gson.toJsonTree(JsonObj).getAsJsonObject());

        assertEquals(expected ,jsnobj );


    }




    /* **********************************************************************/

    @Test void testToCBRfeaturePiuStretto()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = "ciao"+ MetadataBase.SEPARATOREMETADATI +"poppo";

        metaD.opzionale = false;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";
        /*
         * se lo strong range è settato a fosse
         * permetto di aggiungere nuovi campi al range?
         *
         */
        MetadataString elm1 = new MetadataString(metaD);
        assertNotNull(elm1);

        assertFalse(elm1.getRange().isEmpty());


        Feature dato = elm1.newCBRfeature("ciao");
        assertNotNull(dato);

        //dato non opzionale non può essere nullo
        assertThrows(IllegalArgumentException.class, ()->{

            Feature datoerr = elm1.newCBRfeature(null);
            assertNull(datoerr);
        });


        //strongRagne il valore non può essere fuori dal range
        assertThrows(IllegalArgumentException.class, ()->{

            Feature datoerr = elm1.newCBRfeature("paletta");
            assertNull(datoerr);
        });

    }


    @Test void testToCBRfeatureOpzionale()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = "ciao"+ MetadataBase.SEPARATOREMETADATI +"poppo";

        metaD.opzionale = true;
        metaD.strongRange = true;
        metaD.funzionedistanza = "default";
        /*
         * se lo strong range è settato a fosse
         * permetto di aggiungere nuovi campi al range?
         *
         */
        MetadataString elm1 = new MetadataString(metaD);
        assertNotNull(elm1);

        assertFalse(elm1.getRange().isEmpty());


        Feature dato = elm1.newCBRfeature("ciao");
        assertNotNull(dato);

        //dato opzionale, può essere nullo
        Feature dato1 = elm1.newCBRfeature(null);
        assertNotNull(dato1);


        //strongRagne il valore non può essere fuori dal range
        assertThrows(IllegalArgumentException.class, ()->{

            Feature datoerr = elm1.newCBRfeature("paletta");
            assertNull(datoerr);
        });

    }


    @Test void testToCBRfeatureNoStrongRange()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = "ciao"+ MetadataBase.SEPARATOREMETADATI +"poppo";

        metaD.opzionale = false;
        metaD.strongRange = false;
        metaD.funzionedistanza = "default";
        /*
         * se lo strong range è settato a fosse
         * permetto di aggiungere nuovi campi al range?
         *
         */
        MetadataString elm1 = new MetadataString(metaD);
        assertNotNull(elm1);

        assertFalse(elm1.getRange().isEmpty());


        Feature dato = elm1.newCBRfeature("ciao");
        assertNotNull(dato);

        //dato non opzionale non può essere nullo
        assertThrows(IllegalArgumentException.class, ()->{

            Feature datoerr = elm1.newCBRfeature(null);
            assertNull(datoerr);
        });


        //strongRagne false il valore può essere fuori dal range
        Feature dato1 = elm1.newCBRfeature("paletta");
        assertNotNull(dato1);

    }


    @Test void testToCBRfeatureNoStrongRangeOpzionale()
    {
        MetadataProprieta metaD = new MetadataProprieta();
        metaD.nome = "provanome";
        metaD.range = "ciao"+ MetadataBase.SEPARATOREMETADATI +"poppo";

        metaD.opzionale = true;
        metaD.strongRange = false;
        metaD.funzionedistanza = "default";
        /*
         * se lo strong range è settato a fosse
         * permetto di aggiungere nuovi campi al range?
         *
         */
        MetadataString elm1 = new MetadataString(metaD);
        assertNotNull(elm1);

        assertFalse(elm1.getRange().isEmpty());


        Feature dato = elm1.newCBRfeature("ciao");
        assertNotNull(dato);

        //dato opzionale può essere nullo
        Feature dato1 = elm1.newCBRfeature(null);
        assertNotNull(dato1);


        //strongRagne false il valore può essere fuori dal range
        Feature dato2 = elm1.newCBRfeature("paletta");
        assertNotNull(dato2);

    }

}
