package com.rmowlana.springaop.aspect;

import com.rmowlana.springaop.dto.AuditEvent;
import com.rmowlana.springaop.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Arrays;

@Component
@Aspect
@RequiredArgsConstructor
public class AuditAspectWithPointcut {
    private final AuditService auditService;

    // Define pointcut to match all methods in the service package
    @Pointcut("execution(* com.rmowlana.springaop.service.*.*(..))")
    public void serviceLayerMethods() {}

    // Define pointcut to exclude methods in AuditService
    @Pointcut("execution(* com.rmowlana.springaop.service.AuditService.*(..))")
    public void auditServiceMethods() {}

    /**
     * This method intercepts all service layer methods based on the pointcut.
     */
    @Around("serviceLayerMethods() && !auditServiceMethods()")
    public Object auditLogger(ProceedingJoinPoint joinPoint) throws Throwable {
        // Record the start time of the method execution
        Instant start = Instant.now();
        // Get the user executing the method
        String executedBy = getCurrentUser();
        // Get the method name
        String methodName = joinPoint.getSignature().getName();
        // Get the method arguments as a string
        String args = Arrays.toString(joinPoint.getArgs());

        Object result = null;
        boolean success = true;
        String errorMessage = null;

        // Derive action from method name
        String action = deriveActionFromMethodName(methodName);

        try {
            // Run the actual business method
            result = joinPoint.proceed();
            return result;
        } catch (Throwable ex) {
            // Capture failure
            success = false;
            errorMessage = ex.getMessage();
            throw ex; // still throw it so controller sees the exception
        } finally {
            // Build the audit event
            AuditEvent event = AuditEvent.builder()
                    .action(action)
                    .methodName(methodName)
                    .arguments(args)
                    .returnValue(result != null ? result.toString() : "void")
                    .executedBy(executedBy)
                    .timestamp(start)
                    .success(success)
                    .errorMessage(errorMessage)
                    .build();

            // Send to AuditService
            auditService.record(event);
        }
    }

    private String getCurrentUser() {
        return "SYSTEM";
    }

    private String deriveActionFromMethodName(String methodName) {
        // Convert camelCase to SNAKE_CASE (e.g., createUser → CREATE_USER)
        return methodName.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase();
    }
}
