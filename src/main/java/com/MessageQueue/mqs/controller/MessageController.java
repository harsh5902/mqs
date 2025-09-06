package com.MessageQueue.mqs.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.MessageQueue.mqs.model.Message;
import com.MessageQueue.mqs.service.QueueService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/messages")
public class MessageController {
    private final QueueService queueService;

    @Autowired
    public MessageController(QueueService queueService) {
        this.queueService = queueService;
    }

    @PostMapping("/{queueName}/send")
    public ResponseEntity<?> sendMessage(
            @PathVariable String queueName,
            @Valid @RequestBody Message message) {
        message.setTimestamp(System.currentTimeMillis());
        queueService.enqueueMessage(queueName, message);
        return ResponseEntity.ok("Message enqueued");
    }

    @GetMapping("/{queueName}/receive")
    public Message receiveMessage(@PathVariable String queueName) {
        return queueService.dequeueMessage(queueName);
    }

    @GetMapping("/{queueName}/isEmpty")
    public boolean isQueueEmpty(@PathVariable String queueName) {
        return queueService.isEmpty(queueName);
    }

    @GetMapping("/{queueName}/all")
    public ResponseEntity<Page<Message>> getAllMessages(
        @PathVariable String queueName, 
        @RequestParam(required = false) String sender,
        @PageableDefault(size = 5) Pageable pageable) {
        return ResponseEntity.ok(queueService.getAllMessages(queueName, pageable));
    }
}
