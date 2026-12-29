package com.university.sfis.result.revision.service;

import com.university.sfis.result.revision.dto.ReviseRequest;
import com.university.sfis.result.revision.dto.RevisionResponse;
import java.util.List;

public interface ResultRevisionService {

    List<RevisionResponse> historyForSubmission(Long submissionId);

    RevisionResponse revise(Long resultId, ReviseRequest request);
}
