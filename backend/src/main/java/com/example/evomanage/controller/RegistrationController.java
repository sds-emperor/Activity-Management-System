package com.example.evomanage.controller;

import com.example.evomanage.domain.Registration;
import com.example.evomanage.service.RegistrationService;
import com.example.evomanage.util.ResponseUtil;
import com.example.evomanage.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * 报名管理接口
 */
@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    @Autowired
    private RegistrationService registrationService;

    /**
     * 普通用户报名
     * POST /api/registrations/apply/{activityId}
     */
    @PostMapping("/apply/{activityId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<String>> apply(@PathVariable Long activityId,
                                                     @AuthenticationPrincipal Principal principal) {
        Long userId = Long.parseLong(principal.getName());
        registrationService.apply(userId, activityId);
        return ResponseUtil.ok("报名成功", null);
    }

    /**
     * 管理员审核报名
     * PUT /api/registrations/review/{regId}?status=1
     */
    @PutMapping("/review/{regId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> review(@PathVariable Long regId,
                                                      @RequestParam Integer status,
                                                      @AuthenticationPrincipal Principal principal) {
        Long adminId = Long.parseLong(principal.getName());
        registrationService.review(regId, status, adminId);
        return ResponseUtil.ok("审核完成", null);
    }

    /**
     * 查询当前用户的报名记录
     * GET /api/registrations/mine
     */
    @GetMapping("/mine")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<Registration>>> getMyRegistrations(@AuthenticationPrincipal Principal principal) {
        Long userId = Long.parseLong(principal.getName());
        List<Registration> list = registrationService.getRegistrationsByUser(userId);
        return ResponseUtil.ok(list);
    }

    /**
     * 管理员查看某活动的报名列表
     * GET /api/registrations/activity/{activityId}
     */
    @GetMapping("/activity/{activityId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<Registration>>> getRegistrationsByActivity(@PathVariable Long activityId) {
        List<Registration> list = registrationService.getRegistrationsByActivity(activityId);
        return ResponseUtil.ok(list);
    }
}
