package com.example.demo.service.definition;

import com.example.demo.dto.ClientDTO;
import com.example.demo.dto.ClientLoginDTO;
import org.springframework.data.domain.Page;

public interface ClientService {
    ClientDTO registerClient(ClientDTO dto);
    String loginClient(ClientLoginDTO dto);
    ClientDTO getClientById(long id) throws Exception;
    Page<ClientDTO> getAllClients(int offset, int pageSize) throws Exception;
    ClientDTO deleteClient(long id) throws Exception;
    ClientDTO updateClient(ClientDTO dto) throws Exception;
}
