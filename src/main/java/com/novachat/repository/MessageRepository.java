package com.novachat.repository;

import com.novachat.entity.Message;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByConversationIdOrderByCreatedAtAscIdAsc(Long conversationId);

    /** Newest first; callers reverse it to get the most recent window in chronological order. */
    @Query("select m from Message m where m.conversation.id = :conversationId order by m.createdAt desc, m.id desc")
    List<Message> findRecent(Long conversationId, Pageable pageable);

    long countByConversationId(Long conversationId);
}
