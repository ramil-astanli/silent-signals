package com.ramilastanli.silent_signals.sos;

import com.ramilastanli.silent_signals.sos.model.SosLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SosLogRepository extends JpaRepository<SosLog,Long> {
    List<SosLog> findAllByUserIdOrderByStartTimeDesc(Long userId);

}
