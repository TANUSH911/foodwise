package com.foodwise.service;

import com.foodwise.entity.FoodItem;
import com.foodwise.entity.ItemStatus;
import com.foodwise.entity.Notification;
import com.foodwise.entity.Urgency;
import com.foodwise.repository.FoodItemRepository;
import com.foodwise.repository.NotificationRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Expiry alerts. At most one alert per food item. New alerts are announced with an {@link ExpiryAlertEvent}. */
@Service
@Transactional
public class NotificationService {

    /** Alert when an item expires within this many days. */
    public static final int ALERT_DAYS = 2;

    private final NotificationRepository notifications;
    private final FoodItemRepository foodItems;
    private final ApplicationEventPublisher events;

    public NotificationService(NotificationRepository notifications, FoodItemRepository foodItems,
                               ApplicationEventPublisher events) {
        this.notifications = notifications;
        this.foodItems = foodItems;
        this.events = events;
    }

    /** Called by the daily scheduler. Returns how many new alerts were created. */
    public int createExpiryAlerts() {
        LocalDate limit = LocalDate.now().plusDays(ALERT_DAYS);
        List<String> created = new ArrayList<>();
        for (FoodItem item : foodItems.findByStatusAndExpiryDateLessThanEqual(ItemStatus.ACTIVE, limit)) {
            createAlert(item).ifPresent(n -> created.add(n.getMessage()));
        }
        if (!created.isEmpty()) {
            events.publishEvent(new ExpiryAlertEvent(created));
        }
        return created.size();
    }

    /** Creates an alert for this item if it is close to expiry and has none yet. */
    public boolean alertIfExpiringSoon(FoodItem item) {
        Optional<Notification> alert = createAlert(item);
        alert.ifPresent(n -> events.publishEvent(new ExpiryAlertEvent(List.of(n.getMessage()))));
        return alert.isPresent();
    }

    private Optional<Notification> createAlert(FoodItem item) {
        long days = item.daysLeft(LocalDate.now());
        if (item.getStatus() != ItemStatus.ACTIVE || days > ALERT_DAYS
                || notifications.existsByFoodItemId(item.getId())) {
            return Optional.empty();
        }
        return Optional.of(notifications.save(new Notification(item, item.getName() + ": " + Urgency.describe(days).toLowerCase())));
    }

    @Transactional(readOnly = true)
    public List<Notification> latest() {
        return notifications.findTop20ByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public long unreadCount() {
        return notifications.countByReadFalse();
    }

    public void markAllRead() {
        notifications.markAllRead();
    }
}
