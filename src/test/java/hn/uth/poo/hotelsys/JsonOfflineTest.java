package hn.uth.poo.hotelsys;
import hn.uth.poo.hotelsys.integracion.ClienteJsonPlaceholder;import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class JsonOfflineTest {@Test void convierteJsonSinInternet()throws Exception{var n=new ClienteJsonPlaceholder().parsear("{\"result\":\"success\",\"rates\":{\"HNL\":24.7}}");assertEquals("success",n.path("result").asText());assertEquals(24.7,n.path("rates").path("HNL").asDouble());}}
