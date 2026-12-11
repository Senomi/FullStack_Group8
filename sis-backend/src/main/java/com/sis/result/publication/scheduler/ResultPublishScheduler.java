package com.sis.result.publication.scheduler;

import com.sis.result.service.ResultManagementService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ResultPublishScheduler {
    private final ResultManagementService service;

    public ResultPublishScheduler(ResultManagementService service) {
        this.service = service;
    }

    @Scheduled(fixedDelay = 60000)
    public void publishDueResults() {
        service.publishDueSchedules();
    }
}
