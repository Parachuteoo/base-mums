package com.base.mums.verification.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("verify_record")
public class VerifyRecordPO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long ticketId;
    private String ticketNo;
    private String deviceId;
    private Long operatorId;
    private String verifyStatus;
    private String failReason;
    private LocalDateTime createTime;
}
