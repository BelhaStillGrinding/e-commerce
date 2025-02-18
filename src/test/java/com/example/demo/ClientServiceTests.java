package com.example.demo;

import com.example.demo.dto.ClientDTO;
import com.example.demo.dto.ClientLoginDTO;
import com.example.demo.error.exception.EntityNotFoundException;
import com.example.demo.mapper.ClientMapper;
import com.example.demo.model.Client;
import com.example.demo.model.Role;
import com.example.demo.repository.jpa.definition.ClientRepositoryJpa;
import com.example.demo.service.ClientAuthenticator;
import com.example.demo.service.ClientValidator;
import com.example.demo.service.implementation.ClientServiceImpl;
import com.example.demo.service.implementation.JWTService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@MockitoSettings(strictness = Strictness.LENIENT)
@ExtendWith(MockitoExtension.class)
public class ClientServiceTests {
    @Mock
    private ClientRepositoryJpa clientRepositoryJpa;

    @Mock
    private ClientMapper clientMapper;

    @Mock
    private JWTService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private ClientAuthenticator clientAuthenticator;

    @Mock
    private ClientValidator clientValidator;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client client;
    private ClientDTO clientDTO;
    private ClientLoginDTO clientLoginDTO;
    private BCryptPasswordEncoder encoder;

    @BeforeEach
    public void setUp() {
        encoder = new BCryptPasswordEncoder(12);
        client = new Client(1L, "John", "Doe", "john.doe@example.com", "+123456789", Role.USER, encoder.encode("password"));
        clientDTO = new ClientDTO(1L, "John", "Doe", "john.doe@example.com", "+123456789", "password", Role.USER);
        clientLoginDTO = new ClientLoginDTO("john.doe@example.com", "password");
    }

    @Test
    public void testRegisterClient() {
        when(clientMapper.fromClientDTO(clientDTO)).thenReturn(client);
        when(clientMapper.toClientDTO(client)).thenReturn(clientDTO);
        when(clientRepositoryJpa.save(client)).thenReturn(client);

        ClientDTO res= clientService.registerClient(clientDTO);

        assertNotNull(res);
        assertEquals(clientDTO.getEmail(), res.getEmail());
        verify(clientRepositoryJpa,times(1)).save(client);
    }

    @Test
    public void testLoginClient() {
        Authentication authentication=mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(clientAuthenticator.authenticate(clientLoginDTO)).thenReturn("token");
        when(authentication.isAuthenticated()).thenReturn(true);
        when(jwtService.generateToken(clientDTO.getEmail())).thenReturn("token");
        String token= clientService.loginClient(clientLoginDTO);

        assertEquals("token",token);
        verify(clientAuthenticator,times(1)).authenticate(clientLoginDTO);
    }

    @Test
    public void testGetClientById() throws Exception{
        when(clientRepositoryJpa.findById(1L)).thenReturn(Optional.of(client));
        when(clientMapper.toClientDTO(client)).thenReturn(clientDTO);

        ClientDTO res= clientService.getClientById(1L);

        assertNotNull(res);
        assertEquals(clientDTO.getEmail(), res.getEmail());
        verify(clientRepositoryJpa,times(1)).findById(1L);
    }

    @Test
    public void testGetClientById_NotFound() throws Exception{
        when(clientRepositoryJpa.findById(1L)).thenReturn(Optional.empty());
        doThrow(new EntityNotFoundException()).when(clientValidator).validateClientExists(1L);
        assertThrows(EntityNotFoundException.class,()->clientService.getClientById(1L));
        verify(clientRepositoryJpa,times(0)).findById(1L);
    }

    @Test
    public void testDeleteClient() throws EntityNotFoundException {
        when(clientRepositoryJpa.findById(1L)).thenReturn(Optional.of(client));
        when(clientMapper.toClientDTO(client)).thenReturn(clientDTO);
        doNothing().when(clientRepositoryJpa).deleteById(1L);

        ClientDTO res = clientService.deleteClient(1L);

        assertNotNull(res);
        assertEquals(clientDTO.getEmail(), res.getEmail());
        verify(clientRepositoryJpa,times(1)).delete(client);
    }

    @Test
    public void testUpdateClient() throws EntityNotFoundException {
        when(clientRepositoryJpa.findById(1L)).thenReturn(Optional.of(client));
        when(clientRepositoryJpa.save(client)).thenReturn(client);
        when(clientMapper.toClientDTO(client)).thenReturn(clientDTO);

        ClientDTO res=clientService.updateClient(clientDTO);

        assertNotNull(res);
        assertEquals(clientDTO.getEmail(), res.getEmail());
        verify(clientRepositoryJpa,times(1)).save(client);
    }

    @Test
    public void testGetAllClients() throws Exception{
        int offset = 0;
        int pageSize = 5;

        Page<Client> clientPage= new PageImpl<>(List.of(client), PageRequest.of(offset,pageSize),1);
        when(clientRepositoryJpa.findAll(PageRequest.of(offset,pageSize))).thenReturn(clientPage);

        when(clientMapper.toClientDTO(client)).thenReturn(clientDTO);

        Page<ClientDTO> res= clientService.getAllClients(offset, pageSize);

        assertNotNull(res);
        assertEquals(1,res.getTotalElements());
        assertEquals(clientDTO.getEmail(),res.getContent().get(0).getEmail());

        verify(clientRepositoryJpa,times(1)).findAll(PageRequest.of(offset,pageSize));
        verify(clientMapper,times(1)).toClientDTO(client);
    }

}
