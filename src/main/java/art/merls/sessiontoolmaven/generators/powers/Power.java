package art.merls.sessiontoolmaven.generators.powers;

public class Power {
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
