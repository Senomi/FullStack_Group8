package com.university.sfis.result.publication.service;

import com.university.sfis.result.publication.dto.ScheduleRequest;
import com.university.sfis.result.publication.dto.ScheduleResponse;
import java.util.List;

public interface ResultPublicationService {

    ScheduleResponse schedule(Long submissionId, ScheduleRequest request);

    ScheduleResponse reschedule(Long submissionId, ScheduleRequest request);

    void cancel(Long submissionId);

    ScheduleResponse publishNow(Long submissionId);

    List<ScheduleResponse> schedules();

    void publishDueSchedules();

    void publishScheduled(Long scheduleId);
}
