package com.priyansu.user.common.helper;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;
import com.priyansu.user.model.entity.User;

@Component
public class JwtHelper {

    @Autowired
    private JwtEncoder jwtEncoder;

    @Value("${jwt.expiration}")
    private Duration expiration;

    public String getJwtToken(User user) {
        Instant now = Instant.now();

        JwtClaimsSet claimsSet = JwtClaimsSet.builder()
                                             .issuer("self")
                                             .audience(Collections.singletonList("self"))
                                             .subject(user.getEmail())
                                             .issuedAt(now)
                                             .expiresAt(now.plus(expiration))
                                             .id(UUID.randomUUID().toString())
                                             .claim("oid", user.getId())
                                             .claim("scp", "")  // TODO:: specify space separated scopes
                                             .build();

        return jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claimsSet)).getTokenValue();
    }

}
