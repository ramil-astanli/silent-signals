package com.ramilastanli.silent_signals.sos.repository;

import com.ramilastanli.silent_signals.sos.model.entity.SosLog;
import com.ramilastanli.silent_signals.sos.model.SosStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SosLogRepository extends JpaRepository<SosLog,Long> {
    List<SosLog> findAllByUserIdOrderByStartTimeDesc(Long userId);
    Optional<SosLog> findTopByUserIdAndStatusOrderByCreatedAtDesc(Long userId, SosStatus sosStatus);
    Optional<SosLog> findTopByUserIdAndStatusInOrderByCreatedAtDesc(Long userId, List<SosStatus> statuses);
}
