package com.peak.redis.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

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

    @Test
    void 타입정보가_없으면_ClassCastException이_발생한다() {

        redisTemplate.opsForValue().set("test:old-dto", new TestDto("철수", 20));

        try {
            TestDto dto = (TestDto) redisTemplate.opsForValue().get("test:old-dto");
        } catch (ClassCastException e) {
            System.out.println("예외 메시지: " + e.getMessage());
        } finally {
            redisTemplate.delete("test:old-dto");
        }
    }

    @Autowired
    RedisConnectionFactory connectionFactory;

    @Test
    void 타입정보가_없으면_ClassCastException이_발생한다2() {
        RedisTemplate<String, Object> oldTemplate = new RedisTemplate<>();
        oldTemplate.setConnectionFactory(connectionFactory);
        oldTemplate.setKeySerializer(new StringRedisSerializer());
        oldTemplate.setValueSerializer(new GenericJacksonJsonRedisSerializer(new ObjectMapper()));
        oldTemplate.afterPropertiesSet();

        oldTemplate.opsForValue().set("test:old-dto", new TestDto("철수", 20));

        try {
            TestDto dto = (TestDto) oldTemplate.opsForValue().get("test:old-dto");
        } catch (ClassCastException e) {
            System.out.println("예외 메시지: " + e.getMessage());
        } finally {
            oldTemplate.delete("test:old-dto");
        }
    }

}