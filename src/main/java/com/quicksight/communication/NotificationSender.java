package com.quicksight.communication;

import com.quicksight.alerts.model.Alert;

public interface NotificationSender {
      void send(Alert alert);
}