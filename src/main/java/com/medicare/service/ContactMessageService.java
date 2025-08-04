package com.medicare.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.medicare.entity.ContactMessage;
import com.medicare.repository.ContactMessageRepository;

@Service
public class ContactMessageService {
    @Autowired
    private ContactMessageRepository repository;

    public void saveMessage(ContactMessage message) {
        repository.save(message);
    }

    public List<ContactMessage> getAllMessages() {
        return repository.findAllByOrderByTimestampDesc();
    }

    public void markAsRead(Long id) {
        ContactMessage msg = repository.findById(id).orElseThrow();
        msg.setRead(true);
        repository.save(msg);
    }

    public void deleteMessage(Long id) {
        repository.deleteById(id);
    }

	
}
