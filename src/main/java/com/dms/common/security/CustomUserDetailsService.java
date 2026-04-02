package com.dms.common.security;

import com.dms.domain.permission.repository.UserProjectEnvironmentPermissionRepository;
import com.dms.domain.user.entity.RoleCode;
import com.dms.domain.user.entity.User;
import com.dms.domain.user.entity.UserStatus;
import com.dms.domain.user.repository.UserRepository;
import java.util.HashSet;
import java.util.Set;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@Profile("!dev")
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final UserProjectEnvironmentPermissionRepository permissionRepository;

    public CustomUserDetailsService(UserRepository userRepository,
                                    UserProjectEnvironmentPermissionRepository permissionRepository) {
        this.userRepository = userRepository;
        this.permissionRepository = permissionRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));

        Set<SimpleGrantedAuthority> authorities = new HashSet<>();
        permissionRepository.findByUserIdAndActiveTrue(user.getId()).forEach(permission -> {
            RoleCode code = permission.getRole().getCode();
            authorities.add(new SimpleGrantedAuthority("ROLE_" + code.name()));
        });
        if ("admin".equalsIgnoreCase(user.getUsername()) || "admin1".equalsIgnoreCase(user.getUsername())) {
            authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }

        return new AuthUserPrincipal(
                user.getId(),
                user.getUsername(),
                user.getPasswordHash(),
                user.getStatus() == UserStatus.ACTIVE,
                authorities
        );
    }
}
