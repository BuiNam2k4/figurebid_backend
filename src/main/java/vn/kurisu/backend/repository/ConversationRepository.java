package vn.kurisu.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.kurisu.backend.entity.Conversation;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
}
