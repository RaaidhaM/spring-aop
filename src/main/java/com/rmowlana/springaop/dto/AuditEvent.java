package com.rmowlana.springaop.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class AuditEvent {
    private String action;
    private String methodName;
    private String arguments;
    private String returnValue;
    private String executedBy;
    private Instant timestamp;
    private boolean success;
    private String errorMessage;
}
