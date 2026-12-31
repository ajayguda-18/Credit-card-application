package com.hackathon.creditcard.audit.repository;

import com.hackathon.creditcard.audit.entity.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {

    List<AuditEvent> findByApplicationIdOrderByOccurredAtAsc(Long applicationId);

    List<AuditEvent> findByEventTypeIgnoreCaseOrderByOccurredAtDesc(String eventType);

    List<AuditEvent> findAllByOrderByOccurredAtDesc();
}
