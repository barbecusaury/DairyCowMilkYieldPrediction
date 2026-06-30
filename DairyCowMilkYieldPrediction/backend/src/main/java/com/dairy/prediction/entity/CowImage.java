package com.dairy.prediction.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 奶牛图片实体类
 */
@Entity
@Table(name = "cow_images")
public class CowImage {

    /**
     * 图片ID，主键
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
     * 图片存储路径
     */
    @Column(name = "image_path", nullable = false)
    private String imagePath;

    /**
     * 上传时间
     */
    @Column(name = "upload_time", nullable = false)
    private LocalDateTime uploadTime;

    /**
     * 图片宽度（像素）
     */
    @Column(name = "width")
    private Integer width;

    /**
     * 图片高度（像素）
     */
    @Column(name = "height")
    private Integer height;

    /**
     * 文件大小（字节）
     */
    @Column(name = "file_size")
    private Long fileSize;

    /**
     * 图片处理状态
     */
    @Column(name = "status", length = 20)
    private String status;

    public CowImage() {
    }

    /**
     * 预设构造函数
     * @param cow 奶牛对象
     * @param imagePath 图片路径
     */
    public CowImage(Cow cow, String imagePath) {
        this.cow = cow;
        this.imagePath = imagePath;
        this.uploadTime = LocalDateTime.now();
        this.status = "UPLOADED";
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

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public LocalDateTime getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(LocalDateTime uploadTime) {
        this.uploadTime = uploadTime;
    }

    public Integer getWidth() {
        return width;
    }

    public void setWidth(Integer width) {
        this.width = width;
    }

    public Integer getHeight() {
        return height;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
} 
