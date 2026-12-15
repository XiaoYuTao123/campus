package com.compus.compusplatform.module5_lostfound.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("claim_request")
public class ClaimRequest {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long lostItemId;
    private Long foundItemId;
    private Long requesterId;
    private Long ownerId;
    private String status;
    private LocalDateTime createTime;
}
