package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Service.mapper;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Service.dto.PhServiceDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Service.model.PhService;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PhServiceMapper {
    PhServiceDTO toDto(PhService entity);

    PhService toEntity(PhServiceDTO dto);
}
