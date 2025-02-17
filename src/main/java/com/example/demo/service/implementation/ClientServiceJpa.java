package com.example.demo.service.implementation;

import com.example.demo.dto.ClientDTO;
import com.example.demo.dto.ClientLoginDTO;
import com.example.demo.error.exception.EntityNotFoundException;
import com.example.demo.mapper.ClientMapper;
import com.example.demo.model.Client;
import com.example.demo.model.Role;
import com.example.demo.repository.jpa.definition.ClientRepositoryJpa;
import com.example.demo.service.definition.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ClientServiceJpa implements ClientService {

    @Autowired
    private ClientRepositoryJpa clientRepositoryJpa;

    @Autowired
    private ClientMapper clientMapper;

    @Autowired
    private JWTService jwtService;

    @Autowired
    AuthenticationManager authenticationManager;

    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);





    @Override
    public ClientDTO registerClient(ClientDTO dto) {
        dto.setRole(Role.USER);
        dto.setPassword(encoder.encode(dto.getPassword()));
        return clientMapper.toClientDTO(clientRepositoryJpa.save(clientMapper.fromClientDTO(dto)));
    }
    @Override
    public String loginClient(ClientLoginDTO dto) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword()));
        if(authentication.isAuthenticated()) {
            return jwtService.generateToken(dto.getEmail());
        } else {
            return "fail";
        }
    }

    @Override
    public ClientDTO getClientById(long id) throws EntityNotFoundException {
        Optional<Client> client = clientRepositoryJpa.findById(id);
        return client.map(clientMapper::toClientDTO).orElseThrow(EntityNotFoundException::new);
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
        Client client =clientRepositoryJpa.findById(id).orElseThrow(EntityNotFoundException::new);
        clientRepositoryJpa.delete(client);
        return clientMapper.toClientDTO(client);
    }

    @Override
    public ClientDTO updateClient(ClientDTO dto) throws EntityNotFoundException {
        Client updatedClient = clientRepositoryJpa.findById(dto.getId()).orElseThrow(EntityNotFoundException::new);
        updatedClient.setName(dto.getName());
        updatedClient.setSurname(dto.getSurname());
        updatedClient.setEmail(dto.getEmail());
        updatedClient.setPhone(dto.getPhone());
        return clientMapper.toClientDTO(clientRepositoryJpa.save(updatedClient));
    }
}
