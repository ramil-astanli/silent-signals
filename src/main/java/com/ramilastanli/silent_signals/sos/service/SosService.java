package com.ramilastanli.silent_signals.sos.service;

import com.ramilastanli.silent_signals.contact.entity.Contact;
import com.ramilastanli.silent_signals.contact.repository.ContactRepository;
import com.ramilastanli.silent_signals.sos.model.SosSession;
import com.ramilastanli.silent_signals.sos.model.SosStatus;
import com.ramilastanli.silent_signals.sos.model.dto.SOSAlert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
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

    private static final String SOS_KEY_PREFIX = "sos:session:";

    public void triggerFallbackIfActive(Long userId, String sosId) {
        String redisKey = SOS_KEY_PREFIX + userId;
        SosSession session = (SosSession) redisTemplate.opsForValue().get(redisKey);

        if (session != null && session.getSosId().equals(sosId)) {

            if (session.getStatus() == SosStatus.ACKNOWLEDGED) {
                log.info("İstifadəçi {} üçün kömək artıq yoldadır (Helper ID: {}). Fallback emailləri ləğv edildi.",
                        userId, session.getAcknowledgedBy());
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
        } else {
            log.info("SOS sessiyası artıq sonlandırılıb, fallback tələb olunmur.");
        }
    }

    public void triggerSos(Long userId, String email, double lat, double lon, String msg) {
        String sosId = UUID.randomUUID().toString();

        SosSession session = SosSession.builder()
                .sosId(sosId)
                .userId(userId)
                .userEmail(email)
                .latitude(lat)
                .longitude(lon)
                .message(msg != null ? msg : "Təcili kömək lazımdır!")
                .createdAt(Instant.now())
                .build();

        String key = SOS_KEY_PREFIX + userId;
        redisTemplate.opsForValue().set(key, session, 60, TimeUnit.MINUTES);
        log.info("SOS siqnalı Redis-ə yazıldı: {}", key);

        sendAlertToContacts(userId, email, lat, lon, session.getMessage());

        schedulerService.scheduleFallback(userId, sosId);

        log.info("Fallback taymeri (3 dəqiqə) istifadəçi {} üçün başladıldı.", userId);
    }

    private void sendAlertToContacts(Long userId, String senderName, double lat, double lon, String message) {
        var contacts = contactRepository.findAllByUserId(userId);
        SOSAlert alertPayload = new SOSAlert(senderName, lat, lon, message, Instant.now());

        for (Contact contact : contacts) {
            if (contact.getContactUser() != null) {
                // Tətbiqi olanlara ANCAQ WebSocket göndəririk
                alertService.broadcastSOS(alertPayload, contact.getContactUser().getId());
                log.info("WebSocket göndərildi: {}", contact.getName());
            } else {
                // Tətbiqi OLMAYANLARA (qeydiyyatsızlara) dərhal mail göndəririk
                emailService.sendSosFallbackEmail(contact.getEmail(), senderName, message, lat, lon);
                log.info("Qeydiyyatsız kontakta ilk mail göndərildi: {}", contact.getEmail());
            }
        }
    }

    public void acknowledgeSos(Long victimId, Long helperId) {
        String key = SOS_KEY_PREFIX + victimId;
        SosSession session = (SosSession) redisTemplate.opsForValue().get(key);

        if (session != null) {
            // 1. Statusu və kömək edəni qeyd edirik
            session.setStatus(SosStatus.ACKNOWLEDGED);
            session.setAcknowledgedBy(helperId);

            // 2. Redis-də yeniləyirik (Scheduler-in mail göndərməməsi üçün status artıq ACKNOWLEDGED-dir)
            // TTL-i 5-10 dəqiqə edə bilərsən ki, məlumat dərhal silinməsin
            redisTemplate.opsForValue().set(key, session, 10, TimeUnit.MINUTES);

            // 3. Zərərçəkənə müjdəni veririk
            alertService.sendToUser(victimId, "Kömək yoldadır! Dostun artıq çıxdı.");

            // 4. (Opsional) Digər kontaktlara WebSocket ilə bildiriş göndər ki, daha təşvişə düşməsinlər

            log.info("SOS təsdiqləndi: {} köməyə gedir {}", helperId, victimId);
        }
    }
}