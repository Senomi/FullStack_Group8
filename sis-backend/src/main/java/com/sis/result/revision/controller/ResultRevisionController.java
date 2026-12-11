package com.sis.result.revision.controller;

import com.sis.result.dto.ResultResponse;
import com.sis.result.revision.entity.ResultRevision;
import com.sis.result.service.ResultManagementService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/results")
public class ResultRevisionController {
    private final ResultManagementService service;

    public ResultRevisionController(ResultManagementService service) {
        this.service = service;
    }

    @GetMapping("/{id}/revisions")
    public ResultResponse<List<ResultRevision>> history(@PathVariable String id) {
        return ResultResponse.ok("Revision history", service.revisions(id));
    }

    @PostMapping("/{id}/revise")
    public ResultResponse<ResultRevision> revise(@PathVariable String id,
                                                  @RequestHeader(value = "X-SIS-User-Id", defaultValue = "2") Long adminId,
                                                  @RequestBody Map<String, Object> body) {
        String resultId = body == null ? null : String.valueOf(body.get("resultId"));
        String reason = body == null ? null : (String) body.get("reason");
        BigDecimal marks = body == null || body.get("newMarks") == null
                ? null : new BigDecimal(String.valueOf(body.get("newMarks")));
        return ResultResponse.ok("Published result revised",
                service.revise(id, resultId, marks, reason, adminId));
    }
}
