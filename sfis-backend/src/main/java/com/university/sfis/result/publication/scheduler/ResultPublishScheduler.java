package com.university.sfis.result.publication.scheduler;

import com.university.sfis.result.publication.service.ResultPublicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class ResultPublishScheduler {

    private final ResultPublicationService publicationService;

    @Scheduled(fixedDelayString = "${app.results.scheduler-delay-ms:60000}")
    public void publishDueResults() {
        try {
            publicationService.publishDueSchedules();
        } catch (RuntimeException ex) {
            log.error("Could not process due examination result publications", ex);
        }
    }
}
