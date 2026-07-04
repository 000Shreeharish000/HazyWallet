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
public class EmailNotificationObserver implements NotificationObserver {

    private static final Logger logger = LoggerFactory.getLogger(EmailNotificationObserver.class);
    private final NotificationRepository notificationRepository;

    public EmailNotificationObserver(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void onTransactionCompleted(Transaction transaction) {
        // Send email to sender (if any)
        if (transaction.getSenderWallet() != null) {
            User sender = transaction.getSenderWallet().getUser();
            String title = "Transaction Debited";
            String msg = String.format("Hello %s, your wallet has been debited by %s %s. Transaction ID: %s. Status: %s.",
                    sender.getName(), transaction.getAmount(), transaction.getSenderWallet().getCurrency(),
                    transaction.getTransactionId(), transaction.getStatus());
            
            sendEmail(sender.getEmail(), title, msg);
            saveNotification(sender, title, msg);
        }

        // Send email to receiver (if any)
        if (transaction.getReceiverWallet() != null) {
            User receiver = transaction.getReceiverWallet().getUser();
            String title = "Transaction Credited";
            String msg = String.format("Hello %s, your wallet has been credited with %s %s. Transaction ID: %s. Status: %s.",
                    receiver.getName(), transaction.getAmount(), transaction.getReceiverWallet().getCurrency(),
                    transaction.getTransactionId(), transaction.getStatus());

            sendEmail(receiver.getEmail(), title, msg);
            saveNotification(receiver, title, msg);
        }
    }

    private void sendEmail(String toEmail, String subject, String body) {
        logger.info("[MOCK EMAIL] Sending email to: {} | Subject: {} | Content: {}", toEmail, subject, body);
    }

    private void saveNotification(User user, String title, String message) {
        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .status(NotificationStatus.UNREAD)
                .type("EMAIL")
                .build();
        notificationRepository.save(notification);
    }
}
