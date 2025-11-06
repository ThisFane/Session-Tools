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
    
    /**
     * Creates a JSON file for the specified campaign. The file will be created
     * in a predefined directory, and its contents will be written as a
     * formatted JSON string based on the campaign's data.
     *
     * @param campaign the campaign object for which the JSON file will be created
     * @return {@code true} if the JSON file is created and written successfully,
     *         {@code false} if an {@code IOException} occurs during the process
     */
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
    
    /**
     * Reads a JSON file representing a campaign and converts it into a {@link Campaign} object.
     *
     * @param fileName the name of the JSON file to be read (excluding the ".json" extension)
     * @return a {@link Campaign} object if the file is read and parsed successfully,
     *         or {@code null} if an {@link IOException} occurs
     */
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
    
 
    /**
     * Reads all campaign files from a predefined directory, parses their contents,
     * and returns a list of {@link Campaign} objects. Each campaign file is expected
     * to be in JSON format, with a file extension of ".json".
     *
     * The method retrieves the list of available campaign files using {@code getCampaignFiles},
     * reads and parses each file into a {@link Campaign} object using {@code readJson},
     * and collects the successfully parsed campaigns into a list.
     *
     * @return a non-null, potentially empty list of {@link Campaign} objects
     *         representing the campaigns parsed from the available files.
     */
    @Contract(" -> new")
    public static @NotNull List<Campaign> readAllCampaigns() {
        var campaigns = new ArrayList<Campaign>();
        
        var campaignFiles = getCampaignFiles();
        for (var file : campaignFiles){
            var campaign = readJson(file.getFileName().toString().replace(".json", ""));
            if (campaign != null) campaigns.add(campaign);
        }
        return campaigns;
        
    }
    
    
    /**
     * Retrieves a list of campaign files from a predefined directory.
     * The method searches for files with a ".json" extension and returns them as a list of Path objects.
     *
     * @return a non-null list of Path objects representing campaign files in the directory.
     *         In case of an IOException, an empty list will be returned.
     */
    public static @NotNull List<Path> getCampaignFiles() {
        try {
            var campaignFiles = Files.list(Path.of(PATH)).filter(path -> path.toString().endsWith(".json")).toList();
            System.out.println();
            return campaignFiles;
        }catch (IOException e){
            e.printStackTrace();
            return new ArrayList<>();
        }
        
    }
    
    
    /**
     * Retrieves a list of campaign names by processing the files available in a predefined directory.
     * The method gathers all filenames with a ".json" extension from the directory,
     * removes the ".json" file extension, and compiles a list of the resulting names.
     *
     * @return a non-null, possibly empty list of strings representing campaign names derived from filenames.
     */
    @Contract(" -> new")
    public static @NotNull List<String> getCampaignNames() {
        var campaignFiles = getCampaignFiles();
        
        if (campaignFiles.isEmpty()) return new ArrayList<>();
        
        var campaignNames = new ArrayList<String>();
        
        for (var file : campaignFiles){
            campaignNames.add(file.getFileName().toString().replace(".json", ""));
        }
        return campaignNames;
    }
    
    
}
