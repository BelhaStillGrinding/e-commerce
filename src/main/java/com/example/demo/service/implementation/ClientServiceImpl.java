package com.example.demo.service.implementation;

import com.example.demo.dto.ClientDTO;
import com.example.demo.dto.ClientLoginDTO;
import com.example.demo.error.exception.EntityNotFoundException;
import com.example.demo.mapper.ClientMapper;
import com.example.demo.model.Client;
import com.example.demo.model.Role;
import com.example.demo.repository.jpa.definition.ClientRepositoryJpa;
import com.example.demo.service.ClientAuthenticator;
import com.example.demo.service.ClientValidator;
import com.example.demo.service.definition.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClientServiceImpl implements ClientService {

    @Autowired
    private ClientRepositoryJpa clientRepositoryJpa;

    @Autowired
    private ClientMapper clientMapper;

    @Autowired
    private ClientValidator clientValidator;

    @Autowired
    private ClientAuthenticator clientAuthenticator;

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);





    @Override
    public ClientDTO registerClient(ClientDTO dto) {
        dto.setRole(Role.USER);
        dto.setPassword(encoder.encode(dto.getPassword()));
        return clientMapper.toClientDTO(clientRepositoryJpa.save(clientMapper.fromClientDTO(dto)));
    }
    @Override
    public String loginClient(ClientLoginDTO dto) {
        return clientAuthenticator.authenticate(dto);
    }

    @Override
    public ClientDTO getClientById(long id) throws EntityNotFoundException {
        clientValidator.validateClientExists(id);
        return clientMapper.toClientDTO(clientRepositoryJpa.findById(id).get());
    }

    @Override
    public Page<ClientDTO> getAllClients(int offset, int pageSize)  throws EntityNotFoundException {
        Page<Client> clientPage = clientRepositoryJpa.findAll(PageRequest.of(offset,pageSize));
        if(clientPage.isEmpty())
            throw new EntityNotFoundException("The page you requested is empty");
        List<ClientDTO> clients =clientPage.stream().map(clientMapper::toClientDTO).collect(Collectors.toList());
        return  new PageImpl<>(clients,PageRequest.of(offset,pageSize),clientPage.getTotalElements());
    }

    @Override
    public ClientDTO deleteClient(long id) throws EntityNotFoundException{
        clientValidator.validateClientExists(id);
        Client client =clientRepositoryJpa.findById(id).get();
        clientRepositoryJpa.delete(clientRepositoryJpa.findById(id).get());
        return clientMapper.toClientDTO(client);
    }

    @Override
    public ClientDTO updateClient(ClientDTO dto) throws EntityNotFoundException {
        clientValidator.validateClientExists(dto.getId());
        Client updatedClient = clientRepositoryJpa.findById(dto.getId()).get();
        updatedClient.setName(dto.getName());
        updatedClient.setSurname(dto.getSurname());
        updatedClient.setEmail(dto.getEmail());
        updatedClient.setPhone(dto.getPhone());
        return clientMapper.toClientDTO(clientRepositoryJpa.save(updatedClient));
    }
}
