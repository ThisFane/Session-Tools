package art.merls.sessiontoolmaven.data;

import art.merls.sessiontoolmaven.SessionToolController;
import com.google.gson.*;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

public class DataComponentSerializer implements JsonSerializer<SessionToolController>, JsonDeserializer<SessionToolController> {
    
    @Override
    public JsonElement serialize(@NotNull SessionToolController src, Type typeOfSrc, @NotNull JsonSerializationContext context) {
        var result = new JsonObject();
        result.add("type",  new JsonPrimitive(src.getClass().getCanonicalName()));
        result.add("properties", context.serialize(src, src.getClass()));
        return result;
    }
    
    @Override
    public SessionToolController deserialize(@NotNull JsonElement json, Type typeOfT, @NotNull JsonDeserializationContext context) throws JsonParseException {
        var jsonObject = json.getAsJsonObject();
        var type = jsonObject.get("type").getAsString();
        var properties = jsonObject.get("properties");
        
        try {
            return context.deserialize(properties, Class.forName(type));
        } catch (ClassNotFoundException exception){
            throw new JsonParseException("Unknown element type: " + type, exception);
        }
        
    }
    
}
