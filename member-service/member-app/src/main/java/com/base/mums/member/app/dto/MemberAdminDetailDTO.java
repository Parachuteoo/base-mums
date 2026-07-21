package com.base.mums.member.app.dto;
import lombok.*;
import java.util.List;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MemberAdminDetailDTO {
    private MemberProfileDTO profile;
    private List<PointRecordDTO> pointRecords;
    private List<MemberMaintenanceRecordDTO> maintenanceRecords;
}
