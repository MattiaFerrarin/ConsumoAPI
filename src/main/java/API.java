import com.google.gson.Gson;

import javax.xml.crypto.Data;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class API {
    private final String urlBase = "https://pokeapi.co/api/v2/";
    private HttpClient client;

    public API(){
        client = HttpClient.newHttpClient();
    }

    public Pokemon getPokemonByName(String name) throws IOException, InterruptedException {
        Database db = Database.getInstance();
        Pokemon pk = db.getPokemonByName(name);

        if(pk != null){
            return pk;
        }else{
            HttpRequest req = HttpRequest.newBuilder()
                    .GET()
                    .uri(URI.create(urlBase + "pokemon/" + name))
                    .build();
            HttpResponse<String> response = client.send(req, HttpResponse.BodyHandlers.ofString());

            if(response.statusCode() != 200) {
                throw new IOException("Error " + response.statusCode());
            }
            Gson gson = new Gson();

            pk = gson.fromJson(response.body(), Pokemon.class);
            // Save to database
            db.savePokemon(pk);
            return pk;
        }
    }
}

