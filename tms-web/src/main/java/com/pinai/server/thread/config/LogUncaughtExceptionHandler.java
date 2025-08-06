package com.pinai.server.thread.config;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LogUncaughtExceptionHandler implements Thread.UncaughtExceptionHandler {
    @Override
    public void uncaughtException(Thread t, Throwable e) {
        log.error(String.format("Unexpected exception occurred, thread name : %s", t.getName()), e);
    }
}
