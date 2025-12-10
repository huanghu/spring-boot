package org.springframework.boot.autoconfigure.context;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.test.context.FilteredClassLoader;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import tools.jackson.databind.ObjectMapper;

public class ConfigSnapshotAutoConfigurationTests {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withInitializer((applicationContext) -> {
                // 模拟设置一些配置属性
                applicationContext.getEnvironment().getPropertySources().addFirst(
                        new org.springframework.core.env.MapPropertySource("testProperties", 
                                java.util.Map.of(
                                        "spring.config-snapshot.enabled", "true",
                                        "spring.config-snapshot.log-to", "console",
                                        "spring.config-snapshot.include", "spring.datasource.url,spring.cache.enabled",
                                        "spring.datasource.url", "jdbc:mysql://localhost:3306/test",
                                        "spring.cache.enabled", "true"
                                )
                        )
                );
            })
            .withUserConfiguration(
                    JacksonAutoConfiguration.class,
                    ConfigSnapshotAutoConfiguration.class
            );

    @Test
    public void testAutoConfigurationEnabled() {
        this.contextRunner
                .run(context -> {
                    assertThat(context).hasBean("configSnapshotService");
                    assertThat(context).hasBean("configSnapshotTrigger");
                });
    }

    @Test
    public void testAutoConfigurationDisabled() {
        this.contextRunner
                .withPropertyValues("spring.config-snapshot.enabled=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean("configSnapshotService");
                    assertThat(context).doesNotHaveBean("configSnapshotTrigger");
                });
    }

    @Test
    public void testObjectMapperDependency() {
        this.contextRunner
                .withClassLoader(new FilteredClassLoader(ObjectMapper.class))
                .run(context -> {
                    assertThat(context).doesNotHaveBean("configSnapshotService");
                    assertThat(context).doesNotHaveBean("configSnapshotTrigger");
                });
    }
}
