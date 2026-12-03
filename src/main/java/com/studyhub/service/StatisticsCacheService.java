package com.studyhub.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@Slf4j
public class StatisticsCacheService {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    public void evictAfterCommit(Integer userId) {
        String key = "studyhub:statistics:overview:" + userId;
        if (TransactionSynchronizationManager.isSynchronizationActive()){
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization(){
                @Override
                public void afterCommit() {
                    deleteCache(key);
                }
            });
        }else {
            deleteCache(key);
        }
    }
    private void deleteCache(String key) {
        try {
            stringRedisTemplate.delete(key);
            log.info("统计缓存已执行删除，key={}", key);
        } catch (Exception e) {
            log.warn("统计缓存删除失败，key={}", key, e);
        }
    }
}
