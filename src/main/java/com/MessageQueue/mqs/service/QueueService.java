package com.MessageQueue.mqs.service;

import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.MessageQueue.mqs.model.Message;
import com.MessageQueue.mqs.repository.MessageRepository;

@Service
public class QueueService {
    private final MessageRepository messageRepository;
    private final KafkaTemplate<String, Message> kafkaTemplate;
    private final String topicName;
    private final Map<String, Queue<Message>> queues = new ConcurrentHashMap<>();

    @Autowired
    public QueueService(
            MessageRepository messageRepository,
            KafkaTemplate<String, Message> kafkaTemplate,
            @Value("${app.kafka.topic}") String topicName) {
        this.messageRepository = messageRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    public void enqueueMessage(String queueName, Message message) {
        message.setQueueName(queueName);
        messageRepository.save(message);
        kafkaTemplate.send(topicName, queueName, message);
    }

    @KafkaListener(topics = "${app.kafka.topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void consumeMessage(Message message) {
        if (message == null || message.getQueueName() == null) {
            return;
        }
        queues.computeIfAbsent(message.getQueueName(), key -> new ConcurrentLinkedQueue<>()).offer(message);
    }

    public Message dequeueMessage(String queueName) {
        Queue<Message> queue = queues.get(queueName);
        if (queue != null) {
            Message buffered = queue.poll();
            if (buffered != null) {
                messageRepository.deleteById(buffered.getId());
                return buffered;
            }
        }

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
