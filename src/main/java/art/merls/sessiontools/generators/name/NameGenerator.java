package art.merls.sessiontools.generators.name;

import art.merls.sessiontools.SessionToolsController;
import com.google.gson.Gson;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class NameGenerator {
    private List<NameEntry> names;
    private List<SurnameEntry> surnames;
    private static NameGenerator instance;
    private static final Random RANDOM = new Random();
    
    private NameGenerator(){
        setUpNames();
        setUpSurnames();
    }
    
    
    public NameEntry getRandomName(Gender gender){
        var matchingNames = names.stream().filter(name -> Objects.equals(name.getGender(), gender.toString().toLowerCase())).toList();
        return matchingNames.get(RANDOM.nextInt(matchingNames.size()));
    }
    
    public SurnameEntry getRandomSurname() {
        return surnames.get(RANDOM.nextInt(surnames.size()));
    }
    
    public static synchronized NameGenerator getInstance(){
        if (instance == null){
            instance = new NameGenerator();
        }
        
        return instance;
    }
    
    
    private void setUpNames() {
        var gson = new Gson();
        
        var stream = SessionToolsController.class.getResourceAsStream("/art/merls/sessiontools/data/first_names.json");
        
        if (stream == null) {
            throw new IllegalStateException("first_names.json not found on classpath");
        }
        
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            var data = gson.fromJson(reader, NameData.class);
            
            if (data == null || data.names == null) {
                throw new IllegalStateException("first_names.json contains no names");
            }
            
            this.names = data.names;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load first_names.json", e);
        }
    }
    
    private void setUpSurnames() {
        var gson = new Gson();
        
        var stream = SessionToolsController.class.getResourceAsStream("/art/merls/sessiontools/data/surnames.json");
        
        if (stream == null) {
            throw new IllegalStateException("surnames.json not found on classpath");
        }
        
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            var data = gson.fromJson(reader, SurnameData.class);
            
            if (data == null || data.surnameEntries == null) {
                throw new IllegalStateException("surnames.json contains no names");
            }
            
            this.surnames = data.surnameEntries;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load surnames.json", e);
        }
    }
    
    
   
}

