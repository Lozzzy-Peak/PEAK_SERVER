package com.peak.redis.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.core.RedisTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = RedisConfigTest.TestApp.class,
        properties = {
                "spring.data.redis.host=localhost",
                "spring.data.redis.port=6379"
        })
class RedisConfigTest {

    @EnableAutoConfiguration
    @Import(RedisConfig.class)
    static class TestApp {}

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    record TestDto(String name, int age) {}

    @Test
    void 객체를_저장하고_원래_타입으로_꺼낸다() {
        redisTemplate.opsForValue().set("test:dto", new TestDto("철수", 20));

        Object result = redisTemplate.opsForValue().get("test:dto");

        assertThat(result).isInstanceOf(TestDto.class);
        assertThat((TestDto) result).isEqualTo(new TestDto("철수", 20));

        redisTemplate.delete("test:dto");
    }
}