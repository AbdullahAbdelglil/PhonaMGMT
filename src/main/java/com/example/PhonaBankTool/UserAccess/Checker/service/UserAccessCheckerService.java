package com.example.PhonaBankTool.UserAccess.Checker.service;

import com.example.PhonaBankTool.Common.dto.MakerRequestDTO;
import com.example.PhonaBankTool.UserAccess.Maker.model.MakerAdminRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserAccessCheckerService {
    Page<MakerRequestDTO> getAllRequests(Pageable pageable);
    MakerRequestDTO getRequestById(Long id);
    MakerRequestDTO approveRequest(Long requestId);
    MakerRequestDTO rejectRequest(Long requestId, String comment);
}
