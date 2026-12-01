package com.foodwise.service;

import java.util.List;

/**
 * Published when new expiry alerts are saved. The desktop layer listens for it
 * (see {@code TrayNotifier}) and shows a system notification, so this service
 * never depends on any UI class.
 */
public record ExpiryAlertEvent(List<String> messages) {
}
