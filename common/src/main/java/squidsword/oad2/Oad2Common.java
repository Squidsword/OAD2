package squidsword.oad2;

import squidsword.oad2.config.ConfigEvents;
import squidsword.oad2.platform.Services;

public class Oad2Common {

    public static void init() {
        Constants.LOG.info("Loading {} on {}", Constants.MOD_NAME, Services.PLATFORM.getPlatformName());
        ConfigEvents.applyCaps();
    }
}
