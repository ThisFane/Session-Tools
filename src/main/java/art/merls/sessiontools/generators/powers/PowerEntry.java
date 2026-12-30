package art.merls.sessiontools.generators.powers;

public class PowerEntry {
    private String title;
    private String description;
    @com.google.gson.annotations.SerializedName("source_url")
    String url;
    
    
    public String getTitle() {
        return title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getUrl() {
        return url;
    }
    

}
