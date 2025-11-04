package art.merls.sessiontoolmaven.data;


import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;


public class Tag {
    private String name;
    
    public Tag(String name) {
        this.name = name;
    }
    
    public Tag(@NotNull JSONObject jsonObject) {
        this.name = jsonObject.getString("name");
    }
    
    public @NotNull JSONObject toJson(){
        JSONObject obj = new JSONObject();
        obj.put("name", name);
        return obj;
    }
    
    public String getName() {
        return this.name;
    }
    
    public  void setName(String name) {
        this.name = name;
    }
    
}