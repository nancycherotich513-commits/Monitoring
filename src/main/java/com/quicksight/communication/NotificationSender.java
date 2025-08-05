package com.quicksight.communication;

import com.quicksight.alerts.entity.Alert;

public interface NotificationSender {
      void send(Alert alert);
}