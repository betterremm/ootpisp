package plugin;

/**
 * Metadata attached to a signed plugin JAR (optional 10-point task).
 */
public class PluginSignature {

    private final String pluginId;
    private final long activationTimeMillis;
    private final String hmacHex;

    public PluginSignature(String pluginId, long activationTimeMillis, String hmacHex) {
        this.pluginId = pluginId;
        this.activationTimeMillis = activationTimeMillis;
        this.hmacHex = hmacHex;
    }

    public String getPluginId() {
        return pluginId;
    }

    public long getActivationTimeMillis() {
        return activationTimeMillis;
    }

    public String getHmacHex() {
        return hmacHex;
    }
}
