package com.base.mums.member.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("member_maintenance_record")
public class MemberMaintenanceRecordPO {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;
    private Long memberId;
    private Long operatorId;
    private String actionType;
    private String reason;
    private String beforeSnapshot;
    private String afterSnapshot;
    private LocalDateTime createTime;
}
