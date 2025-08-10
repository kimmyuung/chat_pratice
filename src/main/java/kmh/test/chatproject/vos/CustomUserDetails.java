package kmh.test.chatproject.vos;

import kmh.test.chatproject.entities.Member;
import lombok.AllArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;


import java.util.Collection;
import java.util.List;
import java.util.Map;

@AllArgsConstructor
public class CustomUserDetails extends CustomOAuth2User implements UserDetails {

    public CustomUserDetails(Member member, Map<String, Object> stringObjectMap) {
        super(member, stringObjectMap);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(member.getRole()));
    }

    @Override
    public String getUsername() {
        return this.member.getName();
    }

    @Override
    public String getPassword() {
        return this.member.getPassword();
    }


}
