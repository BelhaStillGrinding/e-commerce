package com.example.demo.controller;

import com.example.demo.dto.ClientDTO;
import com.example.demo.dto.ClientLoginDTO;
import com.example.demo.service.definition.ClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;


import javax.validation.Valid;

@RestController
public class ClientController {

    private final ClientService clientService;
    @Autowired
    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping("/register")
    public ResponseEntity<ClientDTO> addClient(@RequestBody @Valid ClientDTO dto) {
            return ResponseEntity.ok().body(clientService.registerClient(dto));
    }
    @PostMapping("/login")
    public ResponseEntity<String> loginClient(@RequestBody @Valid ClientLoginDTO dto) {
        return ResponseEntity.ok().body(clientService.loginClient(dto));
    }


    @GetMapping("/client/search")
    public ResponseEntity<ClientDTO> getClient(@RequestParam Long id) throws Exception {
        return ResponseEntity.ok().body(clientService.getClientById(id));
    }
    @GetMapping("/client/pagination/{offset}/{pageSize}")
    public ResponseEntity<Page<ClientDTO>> getAllClients(@PathVariable int offset, @PathVariable int pageSize) throws Exception {
        return ResponseEntity.ok(clientService.getAllClients(offset,pageSize));
    }

    @PutMapping("/client/update")
    public ResponseEntity<ClientDTO> updateClient(@RequestBody ClientDTO dto) throws Exception {
        return ResponseEntity.ok().body(clientService.updateClient(dto));

    }
    @DeleteMapping("/client/delete")
    public ResponseEntity<String> deleteClient(@RequestParam Long id) throws Exception {
        ClientDTO client =clientService.deleteClient(id);
        return ResponseEntity.ok().body("Client con id: "+id+" rimosso dal database");

    }

}

