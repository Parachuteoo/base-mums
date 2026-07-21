package com.base.mums.verification.app.service;

import com.base.mums.verification.app.dto.*;

public interface VerificationService {
    VerifyResultDTO verifyQrCode(VerifyCommand cmd, Long operatorId);
    VerifyResultDTO forceVerify(ForceVerifyCommand cmd, Long operatorId);
    int registerExit(OccupancyExitCommand cmd, Long operatorId);
}
