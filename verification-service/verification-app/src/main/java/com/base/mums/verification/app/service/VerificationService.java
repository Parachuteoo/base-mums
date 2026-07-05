package com.base.mums.verification.app.service;

import com.base.mums.verification.app.dto.*;

public interface VerificationService {
    VerifyResultDTO verifyQrCode(VerifyCommand cmd);
    VerifyResultDTO forceVerify(ForceVerifyCommand cmd);
}
