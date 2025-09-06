package com.MessageQueue.mqs.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Message {
    @Id
    @NotBlank(message = "ID is required")
    private String id;

    @NotBlank(message = "Content is required")
    private String content;
    
    @NotBlank(message = "Sender is required")
    private String sender;

    @Column(nullable = false)
    private String queueName;

    private long timestamp;

    public Message(){}

    public Message(String id, String content, String sender, long timestamp) {
        this.id = id;
        this.content = content;
        this.sender = sender;
        // this.priority = priority;
        this.timestamp = timestamp;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }


    // public int getPriority() {
    //     return priority;
    // }

    // public void setPriority(int priority) {
    //     this.priority = priority;
    // }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getQueueName() { 
        return queueName; 
    }

    public void setQueueName(String queueName) { 
        this.queueName = queueName; 
    }
}
