package kmh.test.chatproject.dtos;

import kmh.test.chatproject.entities.ChatRoom;

import java.time.LocalDateTime;

public record ChatRoomDto(
        Long id,
        String title,
        Integer memberCount,
        LocalDateTime createdAt
) {
    public static ChatRoomDto from(ChatRoom chatRoom) {
        return new ChatRoomDto(chatRoom.getId(), chatRoom.getTitle(), chatRoom.getMemberChatroomMappings().size(), chatRoom.getCreatedAt());
    }

}
