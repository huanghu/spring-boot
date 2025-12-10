package org.springframework.boot.autoconfigure.context;

import org.springframework.context.ApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.core.env.PropertySource;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ConfigSnapshotService {

    private final ConfigSnapshotProperties properties;
    private final ApplicationContext applicationContext;
    private final ObjectMapper objectMapper;

    public ConfigSnapshotService(ConfigSnapshotProperties properties, 
                                  ApplicationContext applicationContext, 
                                  ObjectMapper objectMapper) {
        this.properties = properties;
        this.applicationContext = applicationContext;
        this.objectMapper = objectMapper;
    }

    public void takeSnapshot() {
        if (!properties.isEnabled()) {
            return;
        }

        Snapshot snapshot = new Snapshot();

        // 收集active profiles
        Environment environment = applicationContext.getEnvironment();
        String[] activeProfiles = environment.getActiveProfiles();
        snapshot.setActiveProfiles(activeProfiles);

        // 收集指定的属性
        if (properties.getInclude() != null && !properties.getInclude().isEmpty()) {
            ConfigurableEnvironment configurableEnvironment = (ConfigurableEnvironment) environment;
            Map<String, String> propertyMap = new HashMap<>();

            for (String propertyName : properties.getInclude()) {
                if (configurableEnvironment.containsProperty(propertyName)) {
                    propertyMap.put(propertyName, configurableEnvironment.getProperty(propertyName));
                }
            }

            snapshot.setProperties(propertyMap);
        }

        // 输出快照
        try {
            String json = objectMapper.enable(SerializationFeature.INDENT_OUTPUT)
                                         .writeValueAsString(snapshot);

            if ("console".equalsIgnoreCase(properties.getLogTo())) {
                System.out.println("=== 配置快照 ===");
                System.out.println(json);
                System.out.println("=== 配置快照结束 ===");
            } else if ("file".equalsIgnoreCase(properties.getLogTo())) {
                writeToFile(json);
            }
        } catch (IOException e) {
            throw new RuntimeException("生成配置快照失败", e);
        }
    }

    private void writeToFile(String json) throws IOException {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String fileName = String.format("config-snapshot-%s.json", timestamp);
        File file = new File(fileName);

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(json);
        }

        System.out.println("配置快照已保存到: " + file.getAbsolutePath());
    }

    // 内部类，用于生成JSON结构
    private static class Snapshot {
        private String[] activeProfiles;
        private Map<String, String> properties;

        public String[] getActiveProfiles() {
            return activeProfiles;
        }

        public void setActiveProfiles(String[] activeProfiles) {
            this.activeProfiles = activeProfiles;
        }

        public Map<String, String> getProperties() {
            return properties;
        }

        public void setProperties(Map<String, String> properties) {
            this.properties = properties;
        }
    }
}
