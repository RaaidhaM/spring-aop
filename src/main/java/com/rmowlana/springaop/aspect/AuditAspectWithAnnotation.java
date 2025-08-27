package com.rmowlana.springaop.aspect;

import com.rmowlana.springaop.dto.AuditEvent;
import com.rmowlana.springaop.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Arrays;

@Component
@Aspect
@RequiredArgsConstructor
public class AuditAspectWithAnnotation {
    private final AuditService auditService;

    /**
     * This method intercepts any method annotated with @AuditLog.
     * It retrieves the current user and action from the annotation,
     * then send the audit event to audit service.
     */
    @Around("@annotation(auditLog)") // Intercepts methods annotated with @AuditLog
    public Object auditLogger(ProceedingJoinPoint joinPoint, com.rmowlana.springaop.annotation.AuditLog auditLog) throws Throwable {
        // Record the start time of the method execution
        Instant start = Instant.now();
        // Get the user executing the method
        String executedBy = getCurrentUser();
        // Get the method name from the join point
        String methodName = joinPoint.getSignature().toShortString();
        // Get the method arguments as a string
        String args = Arrays.toString(joinPoint.getArgs());

        Object result = null;
        boolean success = true;
        String errorMessage = null;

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
                    .action(auditLog.action().isEmpty() ? methodName : auditLog.action())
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
}
