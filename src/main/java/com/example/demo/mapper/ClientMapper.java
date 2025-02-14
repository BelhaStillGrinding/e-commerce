package com.example.demo.mapper;

import com.example.demo.dto.ClientDTO;
import com.example.demo.model.Client;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface ClientMapper {
    ClientMapper INSTANCE = Mappers.getMapper(ClientMapper.class);

    ClientDTO toClientDTO(Client client);
    Client fromClientDTO(ClientDTO clientDTO);


}
