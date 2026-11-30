package com.bixww.platform.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.scheduling.annotation.ScheduledAnnotationBeanPostProcessor;

import static org.assertj.core.api.Assertions.assertThat;

class PlatformSchedulingConfigTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(PlatformSchedulingConfig.class);

    @Test
    void shouldNotEnableSchedulingByDefault() {
        contextRunner.run(context -> {
            assertThat(context).doesNotHaveBean(PlatformSchedulingConfig.class);
            assertThat(context).doesNotHaveBean(ScheduledAnnotationBeanPostProcessor.class);
        });
    }

    @Test
    void shouldEnableSchedulingOnlyWhenGloballyEnabled() {
        contextRunner.withPropertyValues("platform.jobs.enabled=true")
                .run(context -> {
                    assertThat(context).hasSingleBean(PlatformSchedulingConfig.class);
                    assertThat(context).hasSingleBean(ScheduledAnnotationBeanPostProcessor.class);
                });
    }
}
