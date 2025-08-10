package kmh.test.chatproject.services;

import kmh.test.chatproject.dtos.ChatRoomDto;
import kmh.test.chatproject.dtos.MemberDto;
import kmh.test.chatproject.entities.ChatRoom;
import kmh.test.chatproject.entities.Member;
import kmh.test.chatproject.enums.Role;
import kmh.test.chatproject.repository.ChatRoomRepository;
import kmh.test.chatproject.repository.MemberRepository;
import kmh.test.chatproject.vos.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class ConsultantService implements UserDetailsService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final ChatRoomRepository chatRoomRepository;


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Member member = memberRepository.findByName(username).get();

        if(Role.fromCode(member.getRole()) != Role.CONSULTANT) {
            throw new AccessDeniedException("상담사가 아닙니다.");
        }

        return new CustomUserDetails(member, null);
    }

    public MemberDto saveMember(MemberDto memberDto) {
        Member member = MemberDto.to(memberDto);
        member.updatePassword(memberDto.password(), memberDto.confirmedPassword(), passwordEncoder);

        member = memberRepository.save(member);

        return MemberDto.from(member);
    }

    public Page<ChatRoomDto> getAllchatRooms(Pageable pageable) {
        Page<ChatRoom> chatRoomPage = chatRoomRepository.findAll(pageable);

        return chatRoomPage.map(ChatRoomDto::from);
    }
}
