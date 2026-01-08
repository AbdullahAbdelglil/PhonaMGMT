package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.service.BeneficiaryService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/beneficiaries")
public class BeneficiaryController {
    private final BeneficiaryService beneficiaryService;

    public BeneficiaryController(BeneficiaryService beneficiaryService) {
        this.beneficiaryService = beneficiaryService;
    }
}
