package com.rmowlana.springaop.service;

import com.rmowlana.springaop.dto.AuditEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AuditService {

    public void record (AuditEvent event) {
        // In a real app: save to DB or send to Kafka
        log.info("Audit Event: {} ", event);
    }
}
