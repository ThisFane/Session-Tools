package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.data.Campaign;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;


public class JsonHandler {
    
    public static boolean createJson(@NotNull List<Campaign> campaigns) {
        var file = new File("Data.json");
        try {
            file.createNewFile();
            var writer = new FileWriter(file);
            JSONArray jsonArray = new JSONArray();
            for (var campaign : campaigns){
                jsonArray.put(campaign.toJson());
            }
            writer.write(jsonArray.toString(4));
            writer.flush();
            writer.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static List<Campaign> readJson() {
        var file = new File("Data.json");
        try {
            String content = Files.readString(file.toPath());
            List<Campaign> campaigns = new ArrayList<>();
            var jsonArray = new JSONArray(content);
            for (int i = 0; i < jsonArray.length(); i++) {
                campaigns.add(new Campaign(jsonArray.getJSONObject(i)));
            }
            return campaigns;
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
}
