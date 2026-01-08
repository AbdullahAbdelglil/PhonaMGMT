package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.mapper;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.dto.BeneficiaryDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Beneficiary.model.Beneficiary;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.model.Client;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface BeneficiaryMapper {

    BeneficiaryDTO toDto(Beneficiary entity);


    Beneficiary toEntity(BeneficiaryDTO dto);

    default Client clientFromId(Long id) {
        if (id == null) return null;
        Client c = new Client();
        c.setId(id);
        return c;
    }
}
