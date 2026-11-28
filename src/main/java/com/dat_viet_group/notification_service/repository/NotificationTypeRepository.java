package com.dat_viet_group.notification_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.dat_viet_group.notification_service.entity.NotificationType;

@Repository
public interface NotificationTypeRepository extends JpaRepository<NotificationType, Long> {

    Optional<NotificationType> findFirstByName(String name);

    @Query("select t from NotificationType t where t.isActive = true order by t.id")
    List<NotificationType> findAllActive();

    @Query("select t from NotificationType t order by t.id")
    List<NotificationType> findAllOrdered();
}
