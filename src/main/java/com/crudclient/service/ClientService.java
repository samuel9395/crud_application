package com.crudclient.service;

import com.crudclient.dto.ClientDTO;
import com.crudclient.entities.Client;
import com.crudclient.repositories.ClientRepository;
import com.crudclient.service.exceptions.InvalidDataException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientService {

    @Autowired
    private ClientRepository clientRepository;

    @Transactional(readOnly = true)
    public ClientDTO findById(Long id) {
        Client client = clientRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Cliente não encontrado!"));
        return new ClientDTO(client);
    }

    @Transactional(readOnly = true)
    public Page<ClientDTO> findAll(Pageable pageable) {
        Page<Client> result = clientRepository.findAll(pageable);
        return result.map(x -> new ClientDTO(x));
    }

    @Transactional
    public ClientDTO insert(ClientDTO clientDTO) {

            Client client = new Client();
            CopyDtoToEntity(clientDTO, client);
            client = clientRepository.save(client);
            return new ClientDTO(client);
    }

    @Transactional
    public ClientDTO update(Long id, @Valid ClientDTO clientDTO) {
        if (!clientRepository.existsById(id)) {
            throw new EntityNotFoundException("Id não encontrado!");
        }
        try {
            Client client = clientRepository.getReferenceById(id);
            CopyDtoToEntity(clientDTO, client);
            client = clientRepository.save(client);
            return new ClientDTO(client);
        } catch (EntityNotFoundException e) {
            throw new InvalidDataException("Dados inválidos!");
        }
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    public void delete(Long id) {

        if (!clientRepository.existsById(id)) {
            throw new EntityNotFoundException("Id não encontrado!");
        }
        try {
            clientRepository.deleteById(id);
        }
        catch (InvalidDataException e){
            throw new InvalidDataException("Dados inválidos!");
        }

    }

    private void CopyDtoToEntity(ClientDTO clientDTO, Client entity) {
        entity.setName(clientDTO.getName());
        entity.setCpf(clientDTO.getCpf());
        entity.setIncome(clientDTO.getIncome());
        entity.setBirthDate(clientDTO.getBirthDate());
        entity.setChildren(clientDTO.getChildren());
    }


}
