package art.merls.sessiontoolmaven;

import art.merls.sessiontoolmaven.util.SceneSetupUtil;
import org.apache.commons.lang3.SystemUtils;

public class SaveUtil {
    private static String saveLocatioen = SystemUtils.getUserHomePath() + "/" + SceneSetupUtil.getDefaultTitle() + "/campaign";
    private static String saveFileLocatioen = SystemUtils.getUserHomePath() + "/" + SceneSetupUtil.getDefaultTitle() + "/campaign/data.json";
    
    private static String saveLocatioenDev = "campaign";
    private static String saveFileLocatioenDev = "campaign/data.json";
    static boolean isInDevelopmentEnvironment = false;
    
    
    public static String getSaveLocatioen() {
        if (isInDevelopmentEnvironment) {
            return saveLocatioenDev;
        }
        return saveLocatioen;
    }
    
    
    public static String getSaveFileLocatioen() {
        if (isInDevelopmentEnvironment) {
            return saveFileLocatioenDev;
        }
        return saveFileLocatioen;
    }
    
}
