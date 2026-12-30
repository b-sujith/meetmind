package com.sujith.meetmind;

import com.sujith.meetmind.common.security.JwtService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class JwtServiceTest {

    @Test
    void validateGeneratedToken(){
        JwtService jwtService = new JwtService("asdaskfbakjfbaksfakshfhk2312bk72191jvcbkjvbc912192g731f1bvfcsabfcaibc219g129g192db9cb19c2198c12",
                3500);
        String token = jwtService.generateToken("testing@gmail.com");
        assertEquals("testing@gmail.com",jwtService.extractEmail(token)) ;
        boolean isValid = jwtService.validateToken(token,"testing@gmail.com");
        assertTrue(isValid);
    }

    @Test
    void validateExpirationOfGeneratedToken(){
        JwtService jwtService = new JwtService("asdaskfbakjfbaksfakshfhk2312bk72191jvcbkjvbc912192g731f1bvfcsabfcaibc219g129g192db9cb19c2198c12",
                -1000);
        String token = jwtService.generateToken("testing@gmail.com");
        boolean isValid = jwtService.validateToken(token,"testing@gmail.com");
        assertFalse(isValid);
    }
}
