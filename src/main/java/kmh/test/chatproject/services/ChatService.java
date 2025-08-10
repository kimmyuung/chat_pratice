package kmh.test.chatproject.services;

import kmh.test.chatproject.dtos.ChatRoomDto;
import kmh.test.chatproject.entities.ChatRoom;
import kmh.test.chatproject.entities.Member;
import kmh.test.chatproject.entities.MemberChatroomMapping;
import kmh.test.chatproject.entities.Message;
import kmh.test.chatproject.repository.ChatRoomRepository;
import kmh.test.chatproject.repository.MemberChatroomMappingRepository;
import kmh.test.chatproject.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final MemberChatroomMappingRepository memberChatroomMappingRepository;
    private final MessageRepository messageRepository;

    public ChatRoom createChatroom(Member member, String title) {
        ChatRoom chatRoom = ChatRoom.builder()
                .title(title)
                .createdAt(LocalDateTime.now())
                .build();

        chatRoom = chatRoomRepository.save(chatRoom);

        MemberChatroomMapping memberChatroomMapping = chatRoom.addMember(member);

        memberChatroomMapping = memberChatroomMappingRepository.save(memberChatroomMapping);

        return chatRoom;
    }

    public Boolean joinChatRoom(Member member, Long chatroomId, Long currentChatroomId) {
        if(currentChatroomId != null) {
            updateLastCheckedAt(member, currentChatroomId);
        }

        if(memberChatroomMappingRepository.existsByMemberIdAndChatRoomId(member.getId(), chatroomId)) {
            log.info("이미 참여한 채팅방입니다.");
            return false;
        }

        ChatRoom chatRoom = chatRoomRepository.findById(chatroomId).get();

        MemberChatroomMapping memberChatroomMapping = MemberChatroomMapping.builder()
                .member(member)
                .chatRoom(chatRoom)
                .build();

        memberChatroomMappingRepository.save(memberChatroomMapping);

        return true;
    }

    private void updateLastCheckedAt(Member member, Long currentChatroomId) {
        MemberChatroomMapping memberChatroomMapping = memberChatroomMappingRepository
                .findByMemberIdAndChatroomId(member.getId(), currentChatroomId).get();
        memberChatroomMapping.updateLastCheckedAt();

        memberChatroomMappingRepository.save(memberChatroomMapping);
    }

    @Transactional
    public Boolean leaveChatRoom(Member member, Long chatroomId) {
        if(memberChatroomMappingRepository.existsByMemberIdAndChatRoomId(member.getId(), chatroomId)) {
            log.info("참여하지 않은 방입니다.");
            return false;
        }

        memberChatroomMappingRepository.deleteMemberIdAndChatroomId(member.getId(), chatroomId);

        return true;
    }

    public List<ChatRoom> getChatRoomList(Member member) {
        List<MemberChatroomMapping> memberChatroomMappingList = memberChatroomMappingRepository.findAllByMemberId(member.getId());

        return memberChatroomMappingList.stream()
                .map(memberChatroomMapping -> {
                    ChatRoom chatRoom = memberChatroomMapping.getChatRoom();
                    chatRoom.setHasNewMessage(
                            messageRepository.existsByChatRoomIdAndCreatedAtAfter(chatRoom.getId(), memberChatroomMapping.getLastCheckedAt()));
                    return chatRoom;
                })
                .toList();
    }

    public Message saveMessage(Member member, Long chatroomId, String text) {
        ChatRoom chatRoom = chatRoomRepository.findById(chatroomId).get();

        Message message = Message.builder()
                .text(text)
                .member(member)
                .chatRoom(chatRoom)
                .build();

        return messageRepository.save(message);
    }

    public List<Message> getMessageList(Long chatroomId) { return messageRepository.findAllByChatroomId(chatroomId); }

    @Transactional(readOnly = true)
    public ChatRoomDto getChatRoom(Long chatroomId) {
        ChatRoom chatroom = chatRoomRepository.findById(chatroomId).get();

        return ChatRoomDto.from(chatroom);
    }
}
