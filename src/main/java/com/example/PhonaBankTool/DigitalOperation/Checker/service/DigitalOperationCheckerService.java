package com.example.PhonaBankTool.DigitalOperation.Checker.service;

import com.example.PhonaBankTool.Common.dto.MakerRequestDTO;
import com.example.PhonaBankTool.DigitalOperation.Maker.model.DigitalOperationMakerRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DigitalOperationCheckerService {
    Page<MakerRequestDTO> getAllRequests(Pageable pageable);
    MakerRequestDTO getRequestById(Long id);
    MakerRequestDTO approveRequest(Long requestId);
    MakerRequestDTO rejectRequest(Long requestId, String comment);
}
