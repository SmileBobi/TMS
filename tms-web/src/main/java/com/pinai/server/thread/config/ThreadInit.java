package com.pinai.server.thread.config;

import cn.hutool.core.thread.ThreadFactoryBuilder;
import com.pinai.server.thread.runnable.BlowingHeatShrinkableMoldOneProduceRunnable;
import com.pinai.server.thread.runnable.BlowingHeatShrinkableMoldTwoProduceRunnable;
import com.pinai.server.thread.runnable.TestProduceRunnable;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Component
public class ThreadInit {

    private final ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(4, 16,
            1, TimeUnit.HOURS,
            new LinkedBlockingQueue<>(1000),
            ThreadFactoryBuilder.create()
                    .setUncaughtExceptionHandler(new LogUncaughtExceptionHandler())
                    .setNamePrefix("system-thread-")
                    .build());

    @Resource
    private TestProduceRunnable testProduceRunnable;
    @Resource
    private BlowingHeatShrinkableMoldOneProduceRunnable blowingHeatShrinkableMoldOneProduceRunnable;
    @Resource
    private  BlowingHeatShrinkableMoldTwoProduceRunnable blowingHeatShrinkableMoldTwoProduceRunnable;

    @PostConstruct
    public void threadInit() {
        // 测试触发工位呼叫器
//        threadStart(testProduceRunnable);
        // 吹热缩膜1
//        threadStart(blowingHeatShrinkableMoldOneProduceRunnable);
        // 吹热缩膜2
//        threadStart(blowingHeatShrinkableMoldTwoProduceRunnable);
        // 老化
        // 包装
    }

    public void threadStart(Runnable runnable) {
        // 先实现
        threadPoolExecutor.execute(runnable);
    }


}
