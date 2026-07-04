package com.hazywallet.api.service;

import com.hazywallet.api.entity.Transaction;

public interface NotificationObserver {
    void onTransactionCompleted(Transaction transaction);
}
