package com.ganesh.voteapplication.utils;

import com.ganesh.voteapplication.models.enums.Authority;
import com.ganesh.voteapplication.models.enums.Role;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class MapRoleToAuthority {

    private static final Map<Role, Set<Authority>> roleToAuthorityMap = Map.of(
            Role.USER, Set.of(Authority.VOTE_VIEW),
            Role.CREATOR, Set.of(Authority.VOTE_CREATED),
            Role.ADMIN, Set.of(Authority.VOTE_DELETE, Authority.VOTE_UPDATE)
    );

    public static Set<SimpleGrantedAuthority> getAuthorityBasedOnRole(Role role) {
        return roleToAuthorityMap.get(role).stream()
                .map(authority -> new SimpleGrantedAuthority(authority.name())).collect(Collectors.toSet());
    }
}
