package com.ramilastanli.silent_signals.sos.listener;

import com.ramilastanli.silent_signals.user.repository.UserRepository;
import com.ramilastanli.silent_signals.sos.service.SosService;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

@Component
public class RedisInactivityListener extends KeyExpirationEventMessageListener {

    private final SosService sosService;
    private final UserRepository userRepository;

    public RedisInactivityListener(RedisMessageListenerContainer listenerContainer,
                                   SosService sosService, UserRepository userRepository) {
        super(listenerContainer);
        this.sosService = sosService;
        this.userRepository = userRepository;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String expiredKey = message.toString();

        if (expiredKey.startsWith("inactivity:user:")) {
            Long userId = Long.parseLong(expiredKey.replace("inactivity:user:", ""));

            userRepository.findById(userId).ifPresent(user -> {
                // Avtomatik SOS-u tetikləyirik
                sosService.triggerSos(user.getId(), user.getEmail(),
                        user.getLastLat(), user.getLastLon(),
                        "Avtomatik SOS: 15 dəqiqə hərəkətsizlik!");
            });
        }
    }
}