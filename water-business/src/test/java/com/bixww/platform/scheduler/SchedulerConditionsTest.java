package com.bixww.platform.scheduler;

import com.bixww.duty.job.WarnJobScheduler;
import com.bixww.duty.service.WarnBaseService;
import com.bixww.forecast.objects.service.SsFcstObjectsService;
import com.bixww.forecast.objects.service.SsFcstPlanResultsService;
import com.bixww.forecast.objects.service.SsFcstPlanService;
import com.bixww.forecast.scheduler.job.FloodForecastScheduler;
import com.bixww.forecast.updown.service.FcstUpdownCalculatorService;
import com.bixww.forecast.updown.service.SsFcstUpdownRelationService;
import com.bixww.forecast.xaj.service.XajModelService;
import com.bixww.geosuite.config.AsyncConfig;
import com.bixww.geosuite.config.NcProperties;
import com.bixww.geosuite.config.QuartzConfig;
import com.bixww.geosuite.service.SsForecastGridsetService;
import com.bixww.geosuite.service.impl.NcDayHourJobServiceImpl;
import com.bixww.geosuite.service.impl.NcMinuteJobServiceImpl;
import com.bixww.notify.api.v1.service.NotifyEscalationService;
import com.bixww.notify.scheduler.NotifyEscalationScheduler;
import com.bixww.sl.dao.StRiverRDao;
import com.bixww.sl.dao.StRsvrRDao;
import com.bixww.sl.mapper.StRiverRMapper;
import com.bixww.sl.mapper.StRsvrRMapper;
import com.bixww.stats.schedule.DailyStatsScheduleService;
import com.bixww.stats.service.SsStatsWaterDayService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class SchedulerConditionsTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withBean(SsStatsWaterDayService.class, () -> mock(SsStatsWaterDayService.class))
            .withBean(StRiverRMapper.class, () -> mock(StRiverRMapper.class))
            .withBean(StRsvrRMapper.class, () -> mock(StRsvrRMapper.class))
            .withBean(StRiverRDao.class, () -> mock(StRiverRDao.class))
            .withBean(StRsvrRDao.class, () -> mock(StRsvrRDao.class))
            .withBean(SsFcstObjectsService.class, () -> mock(SsFcstObjectsService.class))
            .withBean(FcstUpdownCalculatorService.class, () -> mock(FcstUpdownCalculatorService.class))
            .withBean(SsFcstUpdownRelationService.class, () -> mock(SsFcstUpdownRelationService.class))
            .withBean(SsFcstPlanResultsService.class, () -> mock(SsFcstPlanResultsService.class))
            .withBean(XajModelService.class, () -> mock(XajModelService.class))
            .withBean(SsFcstPlanService.class, () -> mock(SsFcstPlanService.class))
            .withBean(NotifyEscalationService.class, () -> mock(NotifyEscalationService.class))
            .withBean(SsForecastGridsetService.class, () -> mock(SsForecastGridsetService.class))
            .withBean(NcProperties.class, NcProperties::new)
            .withBean("warnServices", List.class, () -> Collections.<WarnBaseService>emptyList())
            .withUserConfiguration(DailyStatsScheduleService.class, FloodForecastScheduler.class,
                    NotifyEscalationScheduler.class, WarnJobScheduler.class, AsyncConfig.class,
                    QuartzConfig.class, NcMinuteJobServiceImpl.class, NcDayHourJobServiceImpl.class);

    @Test
    void shouldNotLoadConditionalSchedulersByDefault() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(DailyStatsScheduleService.class);
            assertThat(context).doesNotHaveBean(FloodForecastScheduler.class);
            assertThat(context).doesNotHaveBean(NotifyEscalationScheduler.class);
            assertThat(context).doesNotHaveBean(WarnJobScheduler.class);
            assertNoNcBeans(context);
        });
    }

    @Test
    void shouldRequireBothGlobalAndIndividualSwitches() {
        contextRunner.withPropertyValues(
                        "platform.jobs.daily-stats.enabled=true",
                        "platform.jobs.flood-forecast.enabled=true",
                        "platform.jobs.notify-escalation.enabled=true",
                        "platform.jobs.duty-warning.enabled=true")
                .run(context -> assertNoSchedulers(context));
    }

    @Test
    void shouldLoadOnlyExplicitlyEnabledSchedulers() {
        contextRunner.withPropertyValues(
                        "platform.jobs.enabled=true",
                        "platform.jobs.notify-escalation.enabled=true")
                .run(context -> {
                    assertThat(context).hasSingleBean(NotifyEscalationScheduler.class);
                    assertThat(context).hasSingleBean(DailyStatsScheduleService.class);
                    assertThat(context).doesNotHaveBean(FloodForecastScheduler.class);
                    assertThat(context).doesNotHaveBean(WarnJobScheduler.class);
                });
    }

    @Test
    void shouldRequireLegacyNcSwitchForNcBeans() {
        contextRunner.withPropertyValues(
                        "platform.jobs.enabled=true",
                        "platform.jobs.nc.enabled=true")
                .run(context -> assertNoNcBeans(context));
    }

    @Test
    void shouldLoadNcBeansWhenAllNcSwitchesAreEnabled() {
        contextRunner.withPropertyValues(
                        "platform.jobs.enabled=true",
                        "platform.jobs.nc.enabled=true",
                        "platform.nc.enabled=true")
                .run(context -> {
                    assertThat(context).hasSingleBean(AsyncConfig.class);
                    assertThat(context).hasSingleBean(QuartzConfig.class);
                    assertThat(context).hasSingleBean(NcMinuteJobServiceImpl.class);
                    assertThat(context).hasSingleBean(NcDayHourJobServiceImpl.class);
                });
    }

    private void assertNoNcBeans(org.springframework.context.ApplicationContext context) {
        assertThat(context.getBeanNamesForType(AsyncConfig.class)).isEmpty();
        assertThat(context.getBeanNamesForType(QuartzConfig.class)).isEmpty();
        assertThat(context.getBeanNamesForType(NcMinuteJobServiceImpl.class)).isEmpty();
        assertThat(context.getBeanNamesForType(NcDayHourJobServiceImpl.class)).isEmpty();
    }

    private void assertNoSchedulers(org.springframework.context.ApplicationContext context) {
        assertThat(context.getBeanNamesForType(DailyStatsScheduleService.class)).hasSize(1);
        assertThat(context.getBeanNamesForType(FloodForecastScheduler.class)).isEmpty();
        assertThat(context.getBeanNamesForType(NotifyEscalationScheduler.class)).isEmpty();
        assertThat(context.getBeanNamesForType(WarnJobScheduler.class)).isEmpty();
    }
}
