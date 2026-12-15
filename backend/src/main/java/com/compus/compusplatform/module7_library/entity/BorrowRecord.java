package com.compus.compusplatform.module7_library.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("borrow_record")
public class BorrowRecord {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long bookId;
    private LocalDateTime borrowDate;
    private LocalDateTime dueDate;
    private LocalDateTime returnDate;
    private String status;
    private BigDecimal fineAmount;
    private Integer renewCount;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String bookTitle;
    @TableField(exist = false)
    private String userName;
}

