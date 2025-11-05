package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.data.Campaign;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;


public class JsonHandler {
    private static final String PATH = "campaign/";
    
    public static boolean createJson(@NotNull Campaign campaign) {
        var file = new File(PATH + campaign.getName() + ".json");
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
    
    public static @Nullable Campaign readJson(String fileName) {
        var file = new File(PATH + fileName + ".json");
        try {
            var reader = new FileReader(file);
            var json = new JSONObject(reader.readAllAsString());
            return new Campaign(json);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    @Contract(" -> new")
    public static @NotNull List<Campaign> readAllCampaigns() {
        var campaigns = new ArrayList<Campaign>();
        try {
            var campaignFiles = getCampaignFiles();
            for (var file : campaignFiles){
                var campaign = readJson(file.getFileName().toString().replace(".json", ""));
                if (campaign != null) campaigns.add(campaign);
            }
            return campaigns;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }
    
    
    public static @NotNull List<Path> getCampaignFiles() throws IOException {
        try {
            var campaignFiles = Files.list(Path.of(PATH)).filter(path -> path.toString().endsWith(".json")).toList();
            System.out.println();
            return campaignFiles;
        }catch (IOException e){
            e.printStackTrace();
            return new ArrayList<>();
        }
        
    }
    
    
    @Contract(" -> new")
    public static @NotNull List<String> getCampaignNames() throws IOException {
        var campaignFiles = getCampaignFiles();
        
        if (campaignFiles.isEmpty()) return new ArrayList<>();
        
        var campaignNames = new ArrayList<String>();
        
        for (var file : campaignFiles){
            campaignNames.add(file.getFileName().toString().replace(".json", ""));
        }
        return campaignNames;
    }
    
    
}
