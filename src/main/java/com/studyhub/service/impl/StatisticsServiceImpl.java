
package com.studyhub.service.impl;

import com.studyhub.mapper.StatisticsMapper;
import com.studyhub.service.StatisticsService;
import com.studyhub.vo.StatisticsOverviewVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;

@Service
@Slf4j
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private StatisticsMapper statisticsMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public StatisticsOverviewVO getStatistics(Integer userId) {

        // 1. 构造当前用户专属的 Redis Key
        String key = "studyhub:statistics:overview:" + userId;

        String cacheJson = null;

        try {
            cacheJson = stringRedisTemplate
                    .opsForValue().get(key);

        } catch (Exception e) {
            log.warn("Redis 查询失败，降级查询 MySQL，userId={}",
                    userId, e);
        }

        // 3. 如果缓存存在，直接反序列化并返回
        if (cacheJson != null && !cacheJson.isBlank()) {
            try {
                log.info("统计缓存命中，userId={}", userId);

                return objectMapper.readValue(
                        cacheJson,
                        StatisticsOverviewVO.class
                );

            } catch (Exception e) {
                // 缓存内容异常，删除后重新查询数据库
                log.warn("统计缓存反序列化失败，准备查询数据库", e);
                try {
                    // 尝试删除损坏的缓存
                    stringRedisTemplate.delete(key);

                } catch (Exception redisException) {

                    // 删除失败也不要中断业务
                    log.warn("删除缓存失败，继续查询数据库", redisException);
                }
            }
        }

        // 4. 缓存不存在，查询 MySQL
        log.info("统计缓存未命中，查询数据库，userId={}", userId);

        StatisticsOverviewVO sov =
                statisticsMapper.getStatisticsOverview(userId);

        // 5. 数据库没有返回结果，不写入缓存
        if (sov == null) {
            return null;
        }

        // 6. 将 Java 对象转换成 JSON，写入 Redis
        try {
            String json = objectMapper.writeValueAsString(sov);

            stringRedisTemplate.opsForValue().set(
                    key,
                    json,
                    Duration.ofMinutes(5)
            );

        } catch (Exception e) {
            // 缓存写入失败不影响数据库查询结果返回
            log.warn("统计缓存写入失败，userId={}", userId, e);
        }

        // 7. 返回数据库查询结果
        return sov;
    }
}
