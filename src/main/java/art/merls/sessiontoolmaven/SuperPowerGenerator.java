package art.merls.sessiontoolmaven;

import com.google.gson.Gson;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;

public class SuperPowerGenerator {
    private List<Power> powers;
    private static SuperPowerGenerator instance;
    private static Random random;
    
    private SuperPowerGenerator(){
        setUpPowers();
        random = new Random();
    }
    
    
    public Power getRandomPower(){
        return getPowers().get(random.nextInt(getPowers().size()));
    }
    
    public static SuperPowerGenerator getInstance(){
        if (instance == null){
            instance = new SuperPowerGenerator();
        }
        
        return instance;
    }
    
    
    private void setUpPowers(){
        var json = new Gson();
        
        var stream = SuperPowerGenerator.class.getResourceAsStream("/art/merls/sessiontoolmaven/data/powers.json");
        
        if (stream == null) {
            System.err.println("powers.json not found on classpath");
        }
        
        try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            var data = json.fromJson(reader, PowerData.class);
            this.powers = data.powers;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load powers.json", e);
        }
    }
    
    private List<Power> getPowers() {
        return powers;
    }

}

class Power {
    String title;
    String description;

    @com.google.gson.annotations.SerializedName("source_url")
    String url;
}

class PowerData {
    List<Power> powers;
}