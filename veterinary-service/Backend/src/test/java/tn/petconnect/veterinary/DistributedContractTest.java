package tn.petconnect.veterinary;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtException;
import tn.petconnect.veterinary.security.SecurityConfig;
import tn.petconnect.veterinary.integration.*;
import org.springframework.web.server.ResponseStatusException;
import com.nimbusds.jwt.*;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

class DistributedContractTest {
    static final String TEST_KEY="isolated-test-key-32-bytes-minimum-not-real";
    String token(String key,Object id,String role,boolean expired)throws Exception {
        var claims=new JWTClaimsSet.Builder().subject("owner@example.invalid")
            .claim("userId",id).claim("role",role).issueTime(new Date(System.currentTimeMillis()-1000))
            .expirationTime(new Date(System.currentTimeMillis()+(expired?-600000:600000))).build();
        var jwt=new SignedJWT(new JWSHeader(JWSAlgorithm.HS256),claims);
        jwt.sign(new MACSigner(key));return jwt.serialize();
    }
    @Test void actualUserServiceClaimsAndSignature()throws Exception {
        var decoder=new SecurityConfig().userServiceDecoder(TEST_KEY);
        var jwt=decoder.decode(token(TEST_KEY,42,"USER",false));
        assertEquals("42",jwt.getClaimAsString("userId"));
        assertEquals("USER",jwt.getClaimAsString("role"));
        assertThrows(JwtException.class,()->decoder.decode(token(TEST_KEY,-1,"USER",false)));
        assertThrows(JwtException.class,()->decoder.decode(token(TEST_KEY,42,"USER",true)));
        assertThrows(JwtException.class,()->decoder.decode(token("different-isolated-secret-32-bytes-minimum",42,"USER",false)));
    }
    @Test void shortSecretFailsClosed(){
        assertThrows(IllegalStateException.class,()->new SecurityConfig().userServiceDecoder(""));
    }
}
