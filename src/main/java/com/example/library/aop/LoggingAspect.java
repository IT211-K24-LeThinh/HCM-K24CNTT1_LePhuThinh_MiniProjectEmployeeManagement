package com.example.library.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class LoggingAspect {

    @Before("execution(* com.example.library.controller..*(..))")
    public void logBeforeController() {
        log.info("@Before: controller method called");
    }

    @AfterReturning(pointcut = "execution(* com.example.library.service..*(..))", returning = "result")
    public void logAfterReturningService(Object result) {
        log.info("@AfterReturning: result = {}", result != null ? result.toString() : "null");
    }

    @Around("execution(* com.example.library.controller..*(..))")
    public Object logAroundController(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        Object result = joinPoint.proceed();
        long duration = System.currentTimeMillis() - start;
        log.info("@Around: {} executed in {} ms", joinPoint.getSignature().getName(), duration);
        return result;
    }
}
