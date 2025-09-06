package com.MessageQueue.mqs.service;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.MessageQueue.mqs.model.Message;
import com.MessageQueue.mqs.repository.MessageRepository;

@Service
public class QueueService {
    private final Queue<Message> messageQueue;
    private final MessageRepository messageRepository;
    private final Map<String, Queue<Message>> queues = new HashMap<>();

    @Autowired
    public QueueService(MessageRepository messageRepository) {
        messageQueue = new LinkedList<>();
        this.messageRepository = messageRepository;
    }

    public void enqueueMessage(String queueName, Message message) {
        message.setQueueName(queueName);
        messageRepository.save(message);
    }

    public Message dequeueMessage(String queueName) {
        // Fetch the oldest message from the database
        return messageRepository.findAll().stream()
            .filter(msg -> msg.getQueueName().equals(queueName))
            .sorted(java.util.Comparator.comparingLong(Message::getTimestamp))
            .findFirst()
            .map(msg -> {
                messageRepository.deleteById(msg.getId());
                return msg;
            })
            .orElseThrow(() -> new RuntimeException("Queue is empty"));
    }

    public boolean isEmpty(String queueName) {
        return messageRepository.isQueueEmpty(queueName);
    }

    public Page<Message> getAllMessages(String queueName, Pageable pageable) {
        return messageRepository.findByQueueName(queueName, pageable);
    }
}
