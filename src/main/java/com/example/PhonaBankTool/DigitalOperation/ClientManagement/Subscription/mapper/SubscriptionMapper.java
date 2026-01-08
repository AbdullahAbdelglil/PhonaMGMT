package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.mapper;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Service.mapper.PhServiceMapper;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.dto.SubscriptionDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.model.Subscription;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = PhServiceMapper.class)
public interface SubscriptionMapper {
    SubscriptionDTO toDto(Subscription entity);

    Subscription toEntity(SubscriptionDTO dto);
}
