package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.data.Campaign;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;


public class JsonHandler {
    
    public static boolean createJson(@NotNull Campaign campaign) {
        var file = new File("test.json");
        try {
            file.createNewFile();
            var writer = new FileWriter(file);
            writer.write(campaign.toJson().toString(3));
            writer.flush();
            writer.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public static Campaign readJson() {
        var file = new File("test.json");
        try {
            var reader = new FileReader(file);
            var json = new JSONObject(reader.readAllAsString());
            return new Campaign(json);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
}
