package com.MessageQueue.mqs.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.MessageQueue.mqs.model.Message;


public interface MessageRepository extends JpaRepository<Message, String> {
    @Query("SELECT COUNT(m) = 0 FROM Message m WHERE m.queueName = :queueName")
    boolean isQueueEmpty(@Param("queueName") String queueName);

    Page<Message> findByQueueName(String queueName, Pageable pageable);
}
