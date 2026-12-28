package com.fleetkeeper.controller;

import com.fleetkeeper.service.DeadlineService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/deadlines")
public class DeadlineController {

    private final DeadlineService deadlineService;

    public DeadlineController(DeadlineService deadlineService) {
        this.deadlineService = deadlineService;
    }

    @GetMapping
    public List<DeadlineResponse> findExpiring(@RequestHeader(CurrentUser.HEADER) Long currentUserId) {
        return deadlineService.findExpiring(currentUserId).stream()
                .map(DeadlineResponse::from)
                .toList();
    }
}
