package com.sangconnect.repository;

import com.sangconnect.entity.MonthlyCollectionHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MonthlyCollectionHistoryRepository extends JpaRepository<MonthlyCollectionHistory, Long> {
    List<MonthlyCollectionHistory> findAllByOrderByYearAscMonthAsc();
}
