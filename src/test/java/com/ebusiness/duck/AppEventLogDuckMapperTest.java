package com.ebusiness.duck;

import com.ebusiness.mp.mysql.payout.entity.AppEventLogEntity;
import com.ebusiness.mp.mysql.payout.mapper.duck.AppEventLogDuckMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.annotation.Resource;
import java.util.concurrent.CountDownLatch;

/**
 * @author zard
 * @since 2025/11/27
 */
@Slf4j
@SpringBootTest
@ActiveProfiles("zard")
public class AppEventLogDuckMapperTest {

    @Resource
    private AppEventLogDuckMapper appEventLogDuckMapper;


    @Test
    public void deltaDataTest() throws InterruptedException {
        int threadCount = 10; // 10个线程
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    for (int j = 0; j < 20; j++) {
                        AppEventLogEntity result = appEventLogDuckMapper.selectByIdCustomize(6979404L);
                        System.out.println("线程" + threadId + "-查询" + j + ": " + result);
                        Thread.sleep(100);
                    }
                } catch (Exception e) {
                    System.err.println("线程" + threadId + "出错: " + e.getMessage());
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        latch.await(); // 等待所有线程完成
        System.out.println("测试完成");
    }
}