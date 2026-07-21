package com.sangconnect.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "monthly_collection_history")
public class MonthlyCollectionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int year;
    private int month; // 1-12
    private int totalCollected;

    public MonthlyCollectionHistory() {}

    public Long getId() { return id; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }
    public int getTotalCollected() { return totalCollected; }
    public void setTotalCollected(int totalCollected) { this.totalCollected = totalCollected; }
}
