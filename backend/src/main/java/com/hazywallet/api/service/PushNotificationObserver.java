package com.hazywallet.api.service;

import com.hazywallet.api.entity.Notification;
import com.hazywallet.api.entity.NotificationStatus;
import com.hazywallet.api.entity.Transaction;
import com.hazywallet.api.entity.User;
import com.hazywallet.api.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PushNotificationObserver implements NotificationObserver {

    private static final Logger logger = LoggerFactory.getLogger(PushNotificationObserver.class);
    private final NotificationRepository notificationRepository;

    public PushNotificationObserver(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void onTransactionCompleted(Transaction transaction) {
        // Push alert to sender (if any)
        if (transaction.getSenderWallet() != null) {
            User sender = transaction.getSenderWallet().getUser();
            String title = "Payment Successful";
            String msg = String.format("Debited: %s %s to %s",
                    transaction.getSenderWallet().getCurrency(), transaction.getAmount(),
                    transaction.getReceiverWallet() != null ? transaction.getReceiverWallet().getUser().getName() : 
                    (transaction.getMerchant() != null ? transaction.getMerchant().getBusinessName() : "External Card"));

            sendPush(sender.getId(), title, msg);
            saveNotification(sender, title, msg);
        }

        // Push alert to receiver (if any)
        if (transaction.getReceiverWallet() != null) {
            User receiver = transaction.getReceiverWallet().getUser();
            String title = "Funds Received";
            String msg = String.format("Credited: %s %s from %s",
                    transaction.getReceiverWallet().getCurrency(), transaction.getAmount(),
                    transaction.getSenderWallet() != null ? transaction.getSenderWallet().getUser().getName() : "Card Deposit");

            sendPush(receiver.getId(), title, msg);
            saveNotification(receiver, title, msg);
        }
    }

    private void sendPush(Long userId, String title, String body) {
        logger.info("[MOCK PUSH] Sending push notification to User ID: {} | Title: {} | Content: {}", userId, title, body);
    }

    private void saveNotification(User user, String title, String message) {
        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .status(NotificationStatus.UNREAD)
                .type("PUSH")
                .build();
        notificationRepository.save(notification);
    }
}
