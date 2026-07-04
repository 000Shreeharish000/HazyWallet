package com.hazywallet.api.service;

import com.hazywallet.api.entity.Transaction;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
public class NotificationSubject {

    private final List<NotificationObserver> observers;

    // Spring autowires all beans implementing NotificationObserver (Email, Push)
    public NotificationSubject(List<NotificationObserver> observers) {
        this.observers = new ArrayList<>(observers);
    }

    public void registerObserver(NotificationObserver observer) {
        this.observers.add(observer);
    }

    public void removeObserver(NotificationObserver observer) {
        this.observers.remove(observer);
    }

    public void notifyObservers(Transaction transaction) {
        for (NotificationObserver observer : observers) {
            try {
                observer.onTransactionCompleted(transaction);
            } catch (Exception ex) {
                // Ensure failures in one observer don't crash other notifications
                System.err.println("Failed to notify observer " + observer.getClass().getSimpleName() + ": " + ex.getMessage());
            }
        }
    }
}
