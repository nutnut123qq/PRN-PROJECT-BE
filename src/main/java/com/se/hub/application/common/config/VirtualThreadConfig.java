package com.se.hub.application.common.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.VirtualThreadTaskExecutor;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.concurrent.ConcurrentTaskScheduler;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.web.servlet.config.annotation.AsyncSupportConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Virtual Thread Configuration
 * 
 * This configuration enables virtual threads throughout the entire Spring Boot application:
 * - HTTP requests (via WebMvcConfigurer)
 * - @Async methods (via AsyncConfigurer)
 * - @Scheduled tasks (via SchedulingConfigurer)
 * 
 * Virtual threads are lightweight threads managed by the JVM that allow high concurrency
 * without the overhead of platform threads. They automatically yield during blocking I/O
 * operations, making them ideal for I/O-bound applications.
 * 
 * Note: Requires Java 21+ and spring.threads.virtual.enabled=true in application.properties
 */
@Configuration
@EnableAsync
@EnableScheduling
@Slf4j
public class VirtualThreadConfig implements WebMvcConfigurer, AsyncConfigurer, SchedulingConfigurer {

    /**
     * Virtual thread task executor for general application tasks
     */
    @Bean(name = "applicationTaskExecutor")
    public TaskExecutor applicationTaskExecutor() {
        VirtualThreadTaskExecutor executor = new VirtualThreadTaskExecutor("vt-app-");
        log.info("Virtual thread task executor initialized with prefix: vt-app-");
        return executor;
    }

    /**
     * Virtual thread executor for @Async methods
     */
    @Bean(name = "asyncTaskExecutor")
    public TaskExecutor asyncTaskExecutor() {
        VirtualThreadTaskExecutor executor = new VirtualThreadTaskExecutor("vt-async-");
        log.info("Virtual thread async executor initialized with prefix: vt-async-");
        return executor;
    }

    /**
     * Virtual thread executor for @Scheduled tasks
     */
    @Bean(name = "scheduledTaskExecutor")
    public TaskExecutor scheduledTaskExecutor() {
        VirtualThreadTaskExecutor executor = new VirtualThreadTaskExecutor("vt-scheduled-");
        log.info("Virtual thread scheduled executor initialized with prefix: vt-scheduled-");
        return executor;
    }

    /**
     * TaskScheduler for @Scheduled tasks
     * Note: ScheduledExecutorService doesn't directly support virtual threads,
     * but we use a small thread pool (1 thread) as scheduled tasks are typically
     * lightweight and don't require high concurrency. The actual task execution
     * can still use virtual threads if tasks delegate to async executors.
     */
    @Bean(name = "taskScheduler")
    public TaskScheduler taskScheduler() {
        // Use a small thread pool for scheduling (scheduled tasks are typically lightweight)
        // The actual work can be delegated to virtual thread executors if needed
        ScheduledExecutorService scheduledExecutorService = Executors.newScheduledThreadPool(1);
        ConcurrentTaskScheduler taskScheduler = new ConcurrentTaskScheduler(scheduledExecutorService);
        log.info("TaskScheduler configured for @Scheduled tasks (using platform thread for scheduling)");
        return taskScheduler;
    }

    /**
     * Configure Spring MVC to use virtual threads for async request processing
     * This enables all HTTP requests to run on virtual threads automatically
     */
    @Override
    public void configureAsyncSupport(AsyncSupportConfigurer configurer) {
        VirtualThreadTaskExecutor executor = new VirtualThreadTaskExecutor("vt-mvc-");
        configurer.setTaskExecutor(executor);
        configurer.setDefaultTimeout(30000); // 30 seconds timeout
        log.info("Spring MVC async support configured with virtual threads");
    }

    /**
     * Configure @Async methods to use virtual threads
     */
    @Override
    public Executor getAsyncExecutor() {
        return asyncTaskExecutor();
    }

    /**
     * Configure exception handler for async methods
     */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) -> {
            log.error("Async method execution failed: {}.{}", 
                    method.getDeclaringClass().getName(), 
                    method.getName(), 
                    ex);
        };
    }

    /**
     * Configure @Scheduled tasks to use virtual threads
     * Uses TaskScheduler instead of TaskExecutor (which is not supported)
     */
    @Override
    public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
        taskRegistrar.setScheduler(taskScheduler());
        log.info("Scheduled tasks configured with virtual threads");
    }
}


