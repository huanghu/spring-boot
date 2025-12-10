package org.springframework.boot.autoconfigure.context;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "spring.config-snapshot")
public class ConfigSnapshotProperties {

    /**
     * 启用配置快照功能
     */
    private boolean enabled = false;

    /**
     * 配置快照输出位置，可以是console或file
     */
    private String logTo = "console";

    /**
     * 需要包含在配置快照中的属性列表
     */
    private List<String> include;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getLogTo() {
        return logTo;
    }

    public void setLogTo(String logTo) {
        this.logTo = logTo;
    }

    public List<String> getInclude() {
        return include;
    }

    public void setInclude(List<String> include) {
        this.include = include;
    }
}
