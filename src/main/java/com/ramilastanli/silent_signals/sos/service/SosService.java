package com.ramilastanli.silent_signals.sos.service;

import com.ramilastanli.silent_signals.contact.entity.Contact;
import com.ramilastanli.silent_signals.contact.repository.ContactRepository;
import com.ramilastanli.silent_signals.user.repository.UserRepository;
import com.ramilastanli.silent_signals.sos.repository.SosLogRepository;
import com.ramilastanli.silent_signals.sos.model.entity.SosLog;
import com.ramilastanli.silent_signals.sos.model.entity.SosSession;
import com.ramilastanli.silent_signals.sos.model.SosStatus;
import com.ramilastanli.silent_signals.sos.model.dto.LocationUpdate;
import com.ramilastanli.silent_signals.sos.model.dto.SOSAlert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class SosService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final AlertService alertService;
    private final ContactRepository contactRepository;
    private final SchedulerService schedulerService;
    private final EmailService emailService;
    private final SosLogRepository sosLogRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserRepository userRepository;

    private static final String SOS_KEY_PREFIX = "sos:session:";

    public void triggerFallbackIfActive(Long userId, String sosId) {
        String redisKey = SOS_KEY_PREFIX + userId;
        SosSession session = (SosSession) redisTemplate.opsForValue().get(redisKey);

        if (session != null && session.getSosId().equals(sosId)) {

            if (session.getStatus() == SosStatus.ACKNOWLEDGED) {
                log.info("İstifadəçi {} üçün kömək artıq yoldadır (Helper ID: {}). Fallback emailləri ləğv edildi.",
                        userId, session.getAcknowledgedBy());
                updateStatus(Long.parseLong(sosId), SosStatus.ACKNOWLEDGED, null);
                return;
            }

            log.warn("3 dəqiqə keçdi və HEÇ KİM cavab vermədi! Təkidli emaillər göndərilir...");

            List<Contact> contacts = contactRepository.findAllByUserId(userId);

            for (Contact contact : contacts) {
                emailService.sendSosFallbackEmail(
                        contact.getEmail(),
                        "TƏKİD: " + session.getUserEmail(),
                        "DİQQƏT! Heç bir kontakt hələ köməyə gəlməyib! " + session.getMessage(),
                        session.getLatitude(),
                        session.getLongitude()
                );
            }

            updateStatus(Long.parseLong(sosId),SosStatus.RESOLVED, "Email");

            redisTemplate.delete(redisKey);

        } else {
            log.info("SOS sessiyası artıq sonlandırılıb, fallback tələb olunmur.");
        }
    }

    public void triggerSos(Long userId, String email, double lat, double lon, String msg) {
        SosLog savedLog = createLog(userId, lat, lon);
        Long dbLogId = savedLog.getId();

        SosSession session = SosSession.builder()
                .sosId(dbLogId.toString())
                .userId(userId)
                .userEmail(email)
                .latitude(lat)
                .longitude(lon)
                .message(msg != null ? msg : "Təcili kömək lazımdır!")
                .createdAt(Instant.now())
                .build();

        String key = SOS_KEY_PREFIX + userId;
        redisTemplate.opsForValue().set(key, session, 60, TimeUnit.MINUTES);
        log.info("SOS siqnalı bazaya (ID: {}) və Redis-ə yazıldı: {}", dbLogId, key);

        sendAlertToContacts(userId, email, lat, lon, session.getMessage());

        schedulerService.scheduleFallback(userId, dbLogId.toString());

        log.info("Fallback taymeri (3 dəqiqə) log ID: {} üçün başladıldı.", dbLogId);
    }

    private void sendAlertToContacts(Long userId, String senderName, double lat, double lon, String message) {
        var contacts = contactRepository.findAllByUserId(userId);
        SOSAlert alertPayload = new SOSAlert(senderName, lat, lon, message, Instant.now());

        for (Contact contact : contacts) {
            if (contact.getContactUser() != null) {
                alertService.broadcastSOS(alertPayload, contact.getContactUser().getId());
                log.info("WebSocket göndərildi: {}", contact.getName());
            } else {
                emailService.sendSosFallbackEmail(contact.getEmail(), senderName, message, lat, lon);
                log.info("Qeydiyyatsız kontakta ilk mail göndərildi: {}", contact.getEmail());
            }
        }
    }

    public void acknowledgeSos(Long victimId, Long helperId) {
        String key = SOS_KEY_PREFIX + victimId;
        SosSession session = (SosSession) redisTemplate.opsForValue().get(key);

        if (session != null) {
            session.setStatus(SosStatus.ACKNOWLEDGED);
            session.setAcknowledgedBy(helperId);
            // Redis-də statusu yeniləyirik
            redisTemplate.opsForValue().set(key, session, 10, TimeUnit.MINUTES);

            // Bazada (PostgreSQL) statusu yeniləyirik
            updateStatus(Long.parseLong(session.getSosId()), SosStatus.ACKNOWLEDGED, "Response Received");

            // 1. Victime (zərərçəkənə) birbaşa bildiriş göndəririk
            alertService.sendToUser(victimId, "Kömək yoldadır! Dostun artıq çıxdı.");

            // 2. DİGƏR KONTAKTLARA XƏBƏR VERİRİK
            notifyOtherContacts(victimId, helperId, session.getUserEmail());

            log.info("SOS təsdiqləndi: {} köməyə gedir {}. Digər kontaktlara məlumat verildi.", helperId, victimId);
        }
    }

    @Transactional
    public SosLog createLog(Long userId, Double lat,Double lng) {
        SosLog log = SosLog.builder()
                .userId(userId)
                .startTime(Instant.now())
                .status(SosStatus.ACTIVE)
                .latitude(lat)
                .longitude(lng)
                .notificationChannels("WebSocket")
                .build();

        return sosLogRepository.save(log);
    }

    @Transactional
    public void updateStatus(Long logId, SosStatus newStatus, String additionalChannel) {
        sosLogRepository.findById(logId).ifPresent(log -> {
            log.setStatus(newStatus);
            if(additionalChannel != null) {
                log.setNotificationChannels(log.getNotificationChannels() + ", " + additionalChannel);
            }
            log.setUpdatedAt(Instant.now());
            sosLogRepository.save(log);
        });
    }

    public List<SosLog> getUserHistory(Long userId) {
        return sosLogRepository.findAllByUserIdOrderByStartTimeDesc(userId);
    }


    public void updateLiveLocation(Long victimId, Double lat,Double lng) {
        String key = SOS_KEY_PREFIX + victimId;

        SosSession session = (SosSession) redisTemplate.opsForValue().get(key);

        if(session != null) {
            session.setLatitude(lat);
            session.setLongitude(lng);

            redisTemplate.opsForValue().set(key,session,60,TimeUnit.MINUTES);

            LocationUpdate locationUpdate = new LocationUpdate(victimId, lat, lng);
            broadcastLocationToContacts(locationUpdate);
        }
    }

    public void broadcastLocationToContacts(LocationUpdate update) {
        List<Contact> allContacts = contactRepository.findAllByUserId(update.getVictimId());

        for (Contact contact : allContacts) {
            if(contact.getContactUser() != null) {
                messagingTemplate.convertAndSendToUser(
                        contact.getContactUser().getId().toString(),
                        "/queue/sos-tracker",
                        update
                );
            }
        }
    }

    @Transactional
    public void markAsSafe(Long userId, String senderName) {
        String key = SOS_KEY_PREFIX + userId;
        redisTemplate.delete(key);

        SosLog sosLog = sosLogRepository.findTopByUserIdAndStatusInOrderByCreatedAtDesc(
                userId,
                List.of(SosStatus.ACTIVE, SosStatus.ACKNOWLEDGED)
        ).orElseThrow(() -> new RuntimeException("Aktiv və ya təsdiqlənmiş SOS tapılmadı!"));

        sosLog.setStatus(SosStatus.RESOLVED);
        sosLog.setUpdatedAt(Instant.now());
        sosLogRepository.save(sosLog);

        List<Contact> contacts = contactRepository.findAllByUserId(userId);

        for (Contact contact : contacts) {
            if (contact.getContactUser() != null) {
                alertService.sendPersonalAlert(
                        contact.getContactUser().getId(),
                        "/queue/safe",
                        senderName + " təhlükəsizdir."
                );
                log.info("Safe WebSocket bildirimi göndərildi: {}", contact.getName());
            } else {
                emailService.sendSafeFallbackEmail(contact.getEmail(), senderName);
                log.info("Safe Mail göndərildi: {}", contact.getEmail());
            }
        }
    }

    @Transactional
    public void updateLastKnownLocation(Long userId, double lat, double lon) {
        String key = "user:last_location:" + userId;
        String value = lat + "," + lon;
        redisTemplate.opsForValue().set(key, value, 24, TimeUnit.HOURS);

        userRepository.findById(userId).ifPresent(user -> {
            user.setLastLat(lat);
            user.setLastLon(lon);
            userRepository.save(user);
        });
    }

    public void resetInactivityTimer(Long userId) {
        String key = "inactivity:user:" + userId;
        redisTemplate.opsForValue().set(key, "ACTIVE", 15, TimeUnit.MINUTES);
    }

    public void stopInactivityTimer(Long userId) {
        String key = "inactivity:user:" + userId;
        redisTemplate.delete(key);
    }

    private void notifyOtherContacts(Long victimId, Long helperId, String victimEmail) {
        List<Contact> contacts = contactRepository.findAllByUserId(victimId);

        // Köməyə gedən Helper-in adını bazadan çəkirik
        String helperName = userRepository.findById(helperId)
                .map(u -> u.getUsername())
                .orElse("Bir yaxını");

        for (Contact contact : contacts) {
            if (contact.getContactUser() != null && contact.getContactUser().getId().equals(helperId)) {
                continue;
            }

            String subject = "Kömək yoldadır: " + victimEmail;
            String messageBody = helperName + " artıq " + victimEmail + " üçün köməyə çıxdı. Vəziyyət nəzarət altındadır.";

            if (contact.getContactUser() != null) {
                alertService.sendPersonalAlert(
                        contact.getContactUser().getId(),
                        "/queue/sos-update",
                        messageBody
                );
                log.info("Helper tapıldı bildirişi WebSocket ilə göndərildi: {}", contact.getName());
            }

            emailService.sendSimpleEmail(contact.getEmail(), subject, messageBody);
        }
    }
}