package com.example.PhonaBankTool.DigitalOperation.Checker.mapper;

import com.example.PhonaBankTool.Common.dto.MakerRequestDTO;
import com.example.PhonaBankTool.DigitalOperation.Maker.model.DigitalOperationMakerRequest;
import com.example.PhonaBankTool.UserAccess.Maker.model.MakerAdminRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class MakerRequestDTOMapper {
    private final ObjectMapper mapper;

    public MakerRequestDTOMapper(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public MakerRequestDTO mapMakerRequestToCheckerResponse(DigitalOperationMakerRequest request) throws JsonProcessingException {
        MakerRequestDTO responseDTO = new MakerRequestDTO();
        String requestData = "";
        String oldData = "";
        responseDTO.setId(request.getId());
        responseDTO.setMakerId(request.getMakerId());
        responseDTO.setCheckerId(request.getCheckerId());
        responseDTO.setAction(request.getAction());
        responseDTO.setEntityType(request.getEntityType());
        responseDTO.setEntityId(request.getEntityId());
        responseDTO.setStatus(request.getStatus());
        responseDTO.setCreatedAt(request.getCreatedAt());
        responseDTO.setCheckedAt(request.getCheckedAt());
        requestData = request.getRequestData();
        oldData = request.getOldData();
        JsonNode requestDataNode = null;
        JsonNode oldDataNode = null;
        if (requestData != null) requestDataNode = mapper.readTree(requestData);
        if (oldData != null) oldDataNode = mapper.readTree(oldData);
        responseDTO.setRequestData(requestDataNode);
        responseDTO.setOldData(oldDataNode);
        return responseDTO;
    }

    public MakerRequestDTO mapMakerRequestToCheckerResponse(MakerAdminRequest request) throws JsonProcessingException {
        MakerRequestDTO responseDTO = new MakerRequestDTO();
        String requestData = "";
        String oldData = "";
        responseDTO.setId(request.getId());
        responseDTO.setMakerId(request.getMakerId());
        responseDTO.setCheckerId(request.getCheckerId());
        responseDTO.setAction(request.getAction());
        responseDTO.setEntityType(request.getEntityType());
        responseDTO.setEntityId(request.getEntityId());
        responseDTO.setStatus(request.getStatus());
        responseDTO.setCreatedAt(request.getCreatedAt());
        responseDTO.setCheckedAt(request.getCheckedAt());
        requestData = request.getRequestData();
        oldData = request.getOldData();
        JsonNode requestDataNode = null;
        JsonNode oldDataNode = null;
        if (requestData != null) requestDataNode = mapper.readTree(requestData);
        if (oldData != null) oldDataNode = mapper.readTree(oldData);
        responseDTO.setRequestData(requestDataNode);
        responseDTO.setOldData(oldDataNode);
        return responseDTO;
    }
}
