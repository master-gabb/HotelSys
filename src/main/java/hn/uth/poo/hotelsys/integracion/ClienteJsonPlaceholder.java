package hn.uth.poo.hotelsys.integracion;
import com.fasterxml.jackson.databind.*;import java.net.*;import java.net.http.*;import java.time.Duration;
public class ClienteJsonPlaceholder {
 private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();private final ObjectMapper json=new ObjectMapper();private static final String URL="https://jsonplaceholder.typicode.com/posts";
 public String enviarResumen(int totalHabitaciones,int reservadas)throws Exception{return request("POST",URL,json.writeValueAsString(java.util.Map.of("title","Resumen ocupación Hotel Brisas de Tela","body","Habitaciones: "+totalHabitaciones+"; reservadas: "+reservadas,"userId",1)),201);}
 public String actualizar(int id,String body)throws Exception{return request("PUT",URL+"/"+id,json.writeValueAsString(java.util.Map.of("id",id,"title","Resumen actualizado","body",body,"userId",1)),200);}
 public String eliminar(int id)throws Exception{return request("DELETE",URL+"/"+id,null,200);}
 private String request(String method,String url,String body,int expected)throws Exception{HttpRequest.Builder b=HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(12));if(body!=null)b.header("Content-Type","application/json; charset=UTF-8");b.method(method,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body));HttpResponse<String> r=http.send(b.build(),HttpResponse.BodyHandlers.ofString());if(r.statusCode()!=expected)throw new RuntimeException("Respuesta HTTP inesperada: "+r.statusCode());if(method.equals("POST")){JsonNode n=json.readTree(r.body());if(!n.has("id"))throw new RuntimeException("La respuesta no contiene id");}return r.body();}
 public JsonNode parsear(String jsonTexto)throws Exception{return json.readTree(jsonTexto);}
}
