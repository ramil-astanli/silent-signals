package com.ramilastanli.silent_signals.sos.job;

import com.ramilastanli.silent_signals.sos.service.SosService;
import lombok.RequiredArgsConstructor;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SosFallbackJob implements Job {

    private final SosService sosService;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        JobDataMap dataMap = context.getMergedJobDataMap();
        Long userId = dataMap.getLong("userId");
        String sosId = dataMap.getString("sosId");

        sosService.triggerFallbackIfActive(userId, sosId);
    }
}
