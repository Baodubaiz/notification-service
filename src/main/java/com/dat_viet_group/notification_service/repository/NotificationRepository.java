package com.dat_viet_group.notification_service.repository;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import com.dat_viet_group.notification_service.entity.Notification;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long>, JpaSpecificationExecutor<Notification> {

    boolean existsByNotificationTypeId(Long notificationTypeId);

    boolean existsByEventId(String eventId);

    static Specification<Notification> filter(Long typeId, String keyword) {
        return (root, query, cb) -> {
            var predicate = cb.conjunction();
            if (typeId != null) {
                predicate = cb.and(predicate, cb.equal(root.get("notificationType").get("id"), typeId));
            }
            if (StringUtils.hasText(keyword)) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicate = cb.and(predicate, cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("content")), pattern)));
            }
            return predicate;
        };
    }
}
