package com.dat_viet_group.notification_service.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.dat_viet_group.notification_service.entity.UserNotification;

@Repository
public interface UserNotificationRepository extends JpaRepository<UserNotification, Long> {

    String VISIBLE = " un.userId = :userId and un.isDeleted = false and t.isActive = true and n.isActive = true ";

    @Query(value = "select un from UserNotification un join fetch un.notification n join fetch n.notificationType t "
            + "where" + VISIBLE + "order by n.createdAt desc, un.id desc",
            countQuery = "select count(un) from UserNotification un join un.notification n join n.notificationType t "
                    + "where" + VISIBLE)
    Page<UserNotification> findMine(@Param("userId") Long userId, Pageable pageable);

    @Query(value = "select un from UserNotification un join fetch un.notification n join fetch n.notificationType t "
            + "where" + VISIBLE + "and t.id = :typeId order by n.createdAt desc, un.id desc",
            countQuery = "select count(un) from UserNotification un join un.notification n join n.notificationType t "
                    + "where" + VISIBLE + "and t.id = :typeId")
    Page<UserNotification> findMineByType(@Param("userId") Long userId, @Param("typeId") Long typeId,
            Pageable pageable);

    @Query("select un from UserNotification un join un.notification n join n.notificationType t "
            + "where un.id = :id and" + VISIBLE)
    Optional<UserNotification> findMineById(@Param("id") Long id, @Param("userId") Long userId);

    @Query("select count(un) from UserNotification un join un.notification n join n.notificationType t "
            + "where" + VISIBLE + "and un.isRead = false")
    long countUnread(@Param("userId") Long userId);

    @Query("select t.id, count(un) from UserNotification un join un.notification n join n.notificationType t "
            + "where" + VISIBLE + "and un.isRead = false group by t.id")
    List<Object[]> countUnreadGroupByType(@Param("userId") Long userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update UserNotification un set un.isRead = true, un.readAt = :now "
            + "where un.userId = :userId and un.isRead = false and un.isDeleted = false "
            + "and un.notification.id in (select n.id from Notification n where n.notificationType.isActive = true and n.isActive = true)")
    int markAllRead(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update UserNotification un set un.isDeleted = true where un.notification.id = :notificationId")
    void markDeletedByNotificationId(@Param("notificationId") Long notificationId);

    @Query("select un.notification.id, count(un), sum(case when un.isRead = true then 1 else 0 end) "
            + "from UserNotification un where un.notification.id in :ids group by un.notification.id")
    List<Object[]> countStatsByNotificationIds(@Param("ids") List<Long> ids);
}
