package com.example.evomanage.service.impl;

import com.example.evomanage.domain.Registration;
import com.example.evomanage.mapper.RegistrationMapper;
import com.example.evomanage.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    @Autowired
    private RegistrationMapper registrationMapper;

    @Override
    public void apply(Long userId, Long activityId) {
        // 可先检查用户是否已报名、活动是否已截止、人数是否已满等逻辑
        Registration reg = new Registration();
        reg.setUserId(userId);
        reg.setActivityId(activityId);
        reg.setStatus(0); // 待审核
        reg.setAppliedAt(new Date());
        registrationMapper.insert(reg);
    }

    @Override
    public void review(Long registrationId, Integer status, Long adminId) {
        Registration reg = registrationMapper.selectById(registrationId);
        if (reg == null) {
            throw new RuntimeException("报名记录不存在");
        }
        reg.setStatus(status); // 1=通过，2=拒绝
        reg.setReviewedAt(new Date());
        reg.setReviewedBy(adminId);
        registrationMapper.update(reg);
    }

    @Override
    public List<Registration> getRegistrationsByUser(Long userId) {
        return registrationMapper.selectByUserId(userId);
    }

    @Override
    public List<Registration> getRegistrationsByActivity(Long activityId) {
        return registrationMapper.selectByActivityId(activityId);
    }
}
