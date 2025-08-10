package kmh.test.chatproject.controller;

import kmh.test.chatproject.dtos.ChatMessage;
import kmh.test.chatproject.dtos.ChatRoomDto;
import kmh.test.chatproject.entities.ChatRoom;
import kmh.test.chatproject.entities.Message;
import kmh.test.chatproject.services.ChatService;
import kmh.test.chatproject.vos.CustomOAuth2User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@RequestMapping("/chats")
@RestController
class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ChatRoomDto createChatRoom(@AuthenticationPrincipal CustomOAuth2User user, @RequestParam String title) {
        ChatRoom chatroom = chatService.createChatroom(user.getMember(), title);

        return ChatRoomDto.from(chatroom);
    }

    @PostMapping("/{chatroomId}")
    public Boolean joinChatRoom(@AuthenticationPrincipal CustomOAuth2User user, @PathVariable Long chatroomId, @RequestParam(required = false) Long currentChatroomId) {
        return chatService.joinChatRoom(user.getMember(), chatroomId, currentChatroomId);
    }

    @DeleteMapping("/{chatroomId}")
    public Boolean leaveChatRoom(@AuthenticationPrincipal CustomOAuth2User user, @PathVariable Long chatroomId) {
        return chatService.leaveChatRoom(user.getMember(), chatroomId);
    }

    @GetMapping
    public List<ChatRoomDto> getChatRoomList(@AuthenticationPrincipal CustomOAuth2User user) {

        List<ChatRoom> chatRoomList = chatService.getChatRoomList(user.getMember());

        return chatRoomList.stream()
                .map(ChatRoomDto::from)
                .toList();
    }

    @GetMapping("/{chatroomId}/messages")
    public List<ChatMessage> getMessageList(@PathVariable Long chatroomId) {
        List<Message> messageList = chatService.getMessageList(chatroomId);
        return messageList.stream()
                .map(message -> new ChatMessage(message.getMember().getNickName(), message.getText()))
                .toList();
    }
}