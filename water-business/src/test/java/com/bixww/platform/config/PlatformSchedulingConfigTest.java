package com.bixww.platform.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class PlatformSchedulingConfigTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(PlatformSchedulingConfig.class);

    @Test
    void shouldNotEnableSchedulingByDefault() {
        contextRunner.run(context -> assertThat(context).doesNotHaveBean(PlatformSchedulingConfig.class));
    }

    @Test
    void shouldEnableSchedulingOnlyWhenGloballyEnabled() {
        contextRunner.withPropertyValues("platform.jobs.enabled=true")
                .run(context -> assertThat(context).hasSingleBean(PlatformSchedulingConfig.class));
    }
}
