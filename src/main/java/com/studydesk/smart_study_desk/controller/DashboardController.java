package com.studydesk.smart_study_desk.controller;

import com.studydesk.smart_study_desk.dto.DashboardStatsDTO;
import com.studydesk.smart_study_desk.security.UserDetailsImpl;
import com.studydesk.smart_study_desk.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsDTO> getDashboardStats(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        DashboardStatsDTO stats = dashboardService.getDashboardStats(userDetails.getId());
        return ResponseEntity.ok(stats);
    }
}