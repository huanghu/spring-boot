package org.springframework.boot.autoconfigure.context;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.ContextRefreshedEvent;

import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ConfigSnapshotProperties.class)
@ConditionalOnClass({ ObjectMapper.class, ApplicationContext.class })
@ConditionalOnProperty(prefix = "spring.config-snapshot", name = "enabled", havingValue = "true", matchIfMissing = false)
public class ConfigSnapshotAutoConfiguration {

    @Bean
    public ConfigSnapshotService configSnapshotService(
            ConfigSnapshotProperties properties, 
            ApplicationContext applicationContext, 
            ObjectMapper objectMapper) {
        return new ConfigSnapshotService(properties, applicationContext, objectMapper);
    }

    @Bean
    public ApplicationListener<ContextRefreshedEvent> configSnapshotTrigger(
            ConfigSnapshotService configSnapshotService) {
        return event -> {
            // 只在根上下文刷新完成后触发
            if (event.getApplicationContext().getParent() == null) {
                configSnapshotService.takeSnapshot();
            }
        };
    }
}
