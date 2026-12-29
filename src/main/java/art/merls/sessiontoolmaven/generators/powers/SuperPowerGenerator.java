package art.merls.sessiontoolmaven.generators.powers;

import com.google.gson.Gson;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;

public class SuperPowerGenerator {
    private List<Power> powers;
    private static SuperPowerGenerator instance;
    private static final Random RANDOM = new Random();
    
    private SuperPowerGenerator(){
        setUpPowers();
    }
    
    
    public Power getRandomPower(){
        return powers.get(RANDOM.nextInt(powers.size()));
    }
    
    public static synchronized SuperPowerGenerator getInstance(){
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
        
        try {
            assert stream != null;
            try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                var data = json.fromJson(reader, PowerData.class);
                this.powers = data.powers;
            }
        } catch (Exception e) {
            System.err.println("Failed to load powers.json Exception: " + e);
        }
    }
    

}

