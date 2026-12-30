package art.merls.sessiontools.generators.powers;

import art.merls.sessiontools.SessionToolsController;
import com.google.gson.Gson;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;

public class SuperPowerGenerator {
    private List<PowerEntry> powerEntries;
    private static SuperPowerGenerator instance;
    private static final Random RANDOM = new Random();
    
    private SuperPowerGenerator(){
        setUpPowers();
        IO.println(powerEntries.size());
    }
    
    
    public PowerEntry getRandomPower(){
        return powerEntries.get(RANDOM.nextInt(powerEntries.size()));
    }
    
    public static synchronized SuperPowerGenerator getInstance(){
        if (instance == null){
            instance = new SuperPowerGenerator();
        }
        
        return instance;
    }
    
    
    private void setUpPowers() {
        var gson = new Gson();
        
        var stream = SessionToolsController.class.getResourceAsStream(
                "/art/merls/sessiontools/data/powers.json"
        );
        
        if (stream == null) {
            throw new IllegalStateException("powers.json not found on classpath");
        }
        
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            var data = gson.fromJson(reader, PowerData.class);
            
            if (data == null || data.powers == null) {
                throw new IllegalStateException("powers.json contains no power entries");
            }
            
            this.powerEntries = data.powers;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load powers.json", e);
        }
    }
    

}

