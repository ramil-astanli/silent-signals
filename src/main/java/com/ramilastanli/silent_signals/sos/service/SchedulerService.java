package com.ramilastanli.silent_signals.sos.service;

import com.ramilastanli.silent_signals.sos.job.SosFallbackJob;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Date;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchedulerService {

    private final Scheduler scheduler;

    public void scheduleFallback(Long userId, String sosId) {
        try {
            JobDetail jobDetail = JobBuilder.newJob(SosFallbackJob.class)
                    .withIdentity("fallbackJob-" + sosId, "sos-group")
                    .usingJobData("userId", userId)
                    .usingJobData("sosId", sosId)
                    .build();

            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("fallbackTrigger-" + sosId, "sos-group")
                    .startAt(Date.from(Instant.now().plusSeconds(180)))
                    .withSchedule(SimpleScheduleBuilder.simpleSchedule().withRepeatCount(0))
                    .build();

            scheduler.scheduleJob(jobDetail, trigger);
        }catch (SchedulerException exception) {
            log.error("Quartz tapşırığı planlanarkən xəta baş verdi: {}", exception.getMessage());
        }
    }
}
