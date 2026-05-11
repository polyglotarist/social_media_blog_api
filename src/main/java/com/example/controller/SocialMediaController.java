package com.example.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;

import com.example.entity.Account;
import com.example.entity.Message;
import com.example.service.AccountService;
import com.example.service.MessageService;

@Controller
public class SocialMediaController {

    @Autowired
    AccountService accountService;
    @Autowired
    MessageService messageService;

    // 1: Register a new user account
    @PostMapping("/register")
    public ResponseEntity<Account> registerAccount(@RequestBody Account account) {
        if (accountService.existsByUsername(account.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");
        }
        String password = account.getPassword();
        String username = account.getUsername();
        if (password == null || username == null || username.isBlank() || password.length() < 4) {
            return ResponseEntity.status(400).build();
        }
        Account saved = accountService.registerUser(account);
        return ResponseEntity.ok(saved);
    }

    // 2: Login
    @PostMapping("/login")
    public ResponseEntity<Account> loginUser(@RequestBody Account account) {
        Account persisted = accountService.login(account.getUsername(), account.getPassword());
        if (persisted != null) {
            return ResponseEntity.ok(persisted);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    // 3: Create a new message
    @PostMapping("/messages")
    public ResponseEntity<Message> createMessage(@RequestBody Message message) {
        if (accountService.findById(message.getPostedBy()) == null) {
            return ResponseEntity.status(400).build();
        }
        String text = message.getMessageText();
        if (text == null || text.isBlank() || text.length() > 255) {
            return ResponseEntity.status(400).build();
        }
        Message saved = messageService.createMessage(message);
        return ResponseEntity.ok(saved);
    }

    // 4: Get all messages
    @GetMapping("/messages")
    public ResponseEntity<List<Message>> retrieveAllMessages() {
        return ResponseEntity.ok(messageService.retrieveAllMessages());
    }

    // 5: Get message by ID
    @GetMapping("/messages/{messageId}")
    public ResponseEntity<Message> findById(@PathVariable int messageId) {
        Message message = messageService.findById(messageId);
        return ResponseEntity.ok(message); // returns 200 with null body if not found (per spec)
    }

    // 6: Delete message by ID
    @DeleteMapping("/messages/{messageId}")
    public ResponseEntity<Integer> deleteMessageById(@PathVariable int messageId) {
        int rowsAffected = messageService.deleteByMessageId(messageId);
        if (rowsAffected == 1) {
            return ResponseEntity.ok(rowsAffected);
        }
        return ResponseEntity.ok().build(); // 200 with empty body when message not found
    }

    // 7: Update message text by ID
    @PatchMapping("/messages/{messageId}")
    public ResponseEntity<Integer> updateMessageById(@PathVariable int messageId, @RequestBody Message message) {
        String newText = message.getMessageText();
        if (newText == null || newText.isBlank() || newText.length() > 255) {
            return ResponseEntity.status(400).build();
        }
        Optional<Message> existing = Optional.ofNullable(messageService.findById(messageId));
        if (existing.isEmpty()) {
            return ResponseEntity.status(400).build();
        }
        int rowsAffected = messageService.update(messageId, newText);
        return ResponseEntity.ok(rowsAffected);
    }

    // 8: Get all messages by account ID
    @GetMapping("/accounts/{accountId}/messages")
    public ResponseEntity<List<Message>> findAllMessagesByAccountId(@PathVariable int accountId) {
        return ResponseEntity.ok(messageService.findAllMessagesByAccountId(accountId));
    }
}
