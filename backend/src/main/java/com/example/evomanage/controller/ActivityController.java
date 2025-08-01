package com.example.evomanage.controller;

import com.example.evomanage.domain.Activity;
import com.example.evomanage.dto.ActivityDTO;
import com.example.evomanage.service.ActivityService;
import com.example.evomanage.util.ResponseUtil;
import com.example.evomanage.util.ApiResponse;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.security.Principal;
import java.util.Date;
import java.util.List;

/**
 * 活动管理接口
 */
@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    /**
     * 查询所有活动（分页/排序可扩展）
     * GET /api/activities
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Activity>>> listActivities() {
        List<Activity> activities = activityService.getAllActivities();
        return ResponseUtil.ok(activities);
    }

    /**
     * 根据关键字搜索活动
     * GET /api/activities/search?keyword=xxx
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Activity>>> searchActivities(@RequestParam String keyword) {
        List<Activity> list = activityService.searchActivities(keyword);
        return ResponseUtil.ok(list);
    }

    /**
     * 查看活动详情
     * GET /api/activities/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Activity>> getActivity(@PathVariable Long id) {
        Activity activity = activityService.getActivityById(id);
        return ResponseUtil.ok(activity);
    }

    /**
     * 管理员发布活动
     * POST /api/activities
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Activity>> createActivity(@RequestBody @Valid ActivityDTO dto,
                                                                @AuthenticationPrincipal Principal principal) {
        Activity activity = new Activity();
        BeanUtils.copyProperties(dto, activity);
        activity.setCreatedBy( Long.parseLong(principal.getName()) ); // 这里假设 principal.name 为 userId
        activity.setCreatedAt(new Date());
        activity.setUpdatedAt(new Date());
        activityService.createActivity(activity);
        return ResponseUtil.ok("发布活动成功", activity);
    }

    /**
     * 管理员修改活动
     * PUT /api/activities/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> updateActivity(@PathVariable Long id,
                                                              @RequestBody @Valid ActivityDTO dto) {
        Activity activity = activityService.getActivityById(id);
        if (activity == null) {
            return ResponseUtil.error("活动不存在");
        }
        BeanUtils.copyProperties(dto, activity);
        activity.setUpdatedAt(new Date());
        activityService.updateActivity(activity);
        return ResponseUtil.ok("修改活动成功", null);
    }

    /**
     * 管理员删除活动
     * DELETE /api/activities/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return ResponseUtil.ok("删除活动成功", null);
    }
}
