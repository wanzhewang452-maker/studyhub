package com.studyhub.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.studyhub.common.PageBean;
import com.studyhub.dto.GoalCreateDTO;
import com.studyhub.dto.GoalPageQueryDTO;
import com.studyhub.dto.GoalUpdateDTO;
import com.studyhub.service.StatisticsCacheService;
import com.studyhub.vo.GoalVO;
import com.studyhub.entity.Goal;
import com.studyhub.exception.BusinessException;
import com.studyhub.mapper.GoalMapper;
import com.studyhub.service.GoalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
public class GoalServiceImpl implements GoalService {
    @Autowired
    private GoalMapper goalMapper;
    @Autowired
    private StatisticsCacheService statisticsCacheService;      // StatisticsCacheService

    @Override
    public PageBean<GoalVO> getGoalPage(Integer userId,GoalPageQueryDTO goalPageQueryDTO) {
        if (userId == null) {
            throw new BusinessException(401, "用户未登录");
        }
        PageHelper.startPage(goalPageQueryDTO.getPage(), goalPageQueryDTO.getPageSize());
        Page<Goal> goalPage = goalMapper.getGoalPage(userId, goalPageQueryDTO);
        var records = goalPage.getResult().stream()
                .map(goal -> new GoalVO(goal.getId(), goal.getTitle(), goal.getTargetMinutes(),
                        goal.getCompletedMinutes(), goal.getCreatedAt(), goal.getUpdatedAt()))
                .toList();
        return new PageBean<>(records, goalPage.getTotal());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateGoal(Integer goalId, GoalUpdateDTO goalUpdateDTO, Integer userId) {
        if (userId == null){
            throw new BusinessException(401,"用户未登录");
        }
        if (goalId == null || goalId <= 0) {
            throw new BusinessException(400, "目标ID不能为空");
        }
        if (goalUpdateDTO == null){
            throw new BusinessException(400, "目标更新信息不能为空");
        }
        // 锁定当前用户的目标，避免检查后、更新前完成时长发生变化。
        Goal goal = goalMapper.findOwnedGoalForUpdate(goalId, userId);
        if (goal == null) {
            throw new BusinessException(404, "目标不存在");
        }
        String title = goalUpdateDTO.getTitle().trim();
        Integer targetMinutes = goalUpdateDTO.getTargetMinutes();
        boolean targetChanged = !Objects.equals(goal.getTargetMinutes(), targetMinutes);
        if (targetChanged && targetMinutes < goal.getCompletedMinutes()){
            throw new BusinessException(400, "目标时长不能小于已完成时长");
        }
        if (!targetChanged && title.equals(goal.getTitle())) return;
        int rows = goalMapper.updateGoal(goalId, title, targetMinutes, userId);
        if (rows != 1) {
            throw new BusinessException(500, "更新目标失败");
        }
        if (targetChanged) {
            statisticsCacheService.evictAfterCommit(userId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int createGoal(GoalCreateDTO goalCreateDTO, Integer currentUserId) {
        if (currentUserId == null){
            throw new BusinessException(401,"用户未登录");
        }
        Goal goal = new Goal();
        goal.setTitle(goalCreateDTO.getTitle());
        goal.setTargetMinutes(goalCreateDTO.getTargetMinutes());
        goal.setUserId(currentUserId);
        goal.setCompletedMinutes(0);
        int row = goalMapper.createGoal(goal);
        if (row!=1){
            throw new BusinessException(500,"创建目标失败");
        }
        statisticsCacheService.evictAfterCommit(currentUserId);
        return goal.getId();
    }
}
