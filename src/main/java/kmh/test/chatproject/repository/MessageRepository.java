package kmh.test.chatproject.repository;

import kmh.test.chatproject.entities.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findAllByChatroomId(Long chatroomId);

    Boolean existsByChatRoomIdAndCreatedAtAfter(Long chatroomId, LocalDateTime createdAt);
}
