package testprogettazione;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;
import cbrlib.metadata.MetadataProprieta;
import com.google.gson.Gson;

import java.util.Hashtable;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestMetadataV2 {

    @Test
    public void testMetadataWithHashMap()
    {
        String tmp = "{\"nome\":\"SESSO\",\"tipo\":\"stringa\",\"opzionale\":true,\"strongRange\":false,\"funzionedistanza\":\"default\",\"range\":\"F;M\",\"customProprieta\":{\"pippo\":\"22\",\"pippo2\":\"orto\"}}";

        MetadataProprieta gson = new Gson().fromJson(tmp, MetadataProprieta.class);


        assertEquals("22",gson.customProprieta.get("pippo"));
        assertEquals("orto", gson.customProprieta.get("pippo2"));

    }

    @Test
    public void testJsonObjectInsideJsonObject()
    {
        //caricamento
        JsonObject jsonObj = new JsonObject();
        jsonObj.addProperty("pippo","22");
        jsonObj.addProperty("pippo2","orto");

        JsonObject jsonObj2 = new JsonObject();
        jsonObj2.add("test",jsonObj);

        //estrazione
        JsonElement tmp2 = jsonObj2.get("test");
        JsonObject tmpJsonObject2 = tmp2.getAsJsonObject();
        assertEquals("22",tmpJsonObject2.get("pippo").getAsString());

    }

    @Test
    public void testHashMapToJsonObject()
    {
        Hashtable<String,String> testCon = new Hashtable<>();
        testCon.put("pippo","22");
        testCon.put("pippo2","orto");

        Gson gson = new Gson();
        JsonObject JsonObj = gson.toJsonTree(testCon).getAsJsonObject();

        assertEquals("22",JsonObj.get("pippo").getAsString());
        assertEquals("orto",JsonObj.get("pippo2").getAsString());

    }




}
