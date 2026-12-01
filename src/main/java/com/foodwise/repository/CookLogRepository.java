package com.foodwise.repository;

import com.foodwise.entity.CookLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CookLogRepository extends JpaRepository<CookLog, Long> {
}
