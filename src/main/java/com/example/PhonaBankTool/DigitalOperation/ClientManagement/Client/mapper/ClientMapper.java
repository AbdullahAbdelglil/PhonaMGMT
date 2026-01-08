package com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.mapper;

import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.dto.ClientDTO;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Client.model.Client;
import com.example.PhonaBankTool.DigitalOperation.ClientManagement.Subscription.mapper.SubscriptionMapper;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = SubscriptionMapper.class)
public interface ClientMapper {
    ClientDTO toDto(Client entity);

    Client toEntity(ClientDTO dto);
}
