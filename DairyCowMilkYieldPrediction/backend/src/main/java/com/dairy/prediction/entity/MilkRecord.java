package com.dairy.prediction.entity;

import javax.persistence.*;
import java.time.LocalDate;

/**
 * 奶牛产奶记录实体类
 */
@Entity
@Table(name = "milk_records")
public class MilkRecord {

    /**
     * 记录ID，主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 关联的奶牛
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cow_id", nullable = false)
    private Cow cow;

    /**
     * 记录日期
     */
    @Column(name = "record_date", nullable = false)
    private LocalDate date;

    /**
     * 产奶量（公斤/天）
     */
    @Column(name = "amount", nullable = false)
    private Double amount;

    /**
     * 记录备注
     */
    @Column(name = "notes", length = 500)
    private String notes;

    /**
     * 记录来源（手动录入、自动采集等）
     */
    @Column(name = "source", length = 50)
    private String source;

    public MilkRecord() {
    }
    
    // 显式getter和setter方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Cow getCow() {
        return cow;
    }

    public void setCow(Cow cow) {
        this.cow = cow;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
} 
