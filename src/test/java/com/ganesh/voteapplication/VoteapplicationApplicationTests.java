package com.ganesh.voteapplication;

import com.ganesh.voteapplication.auth.JWTAuth;
import com.ganesh.voteapplication.models.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class VoteapplicationApplicationTests {

    @Autowired
    private JWTAuth  jwtAuth;

    @Test
    void contextLoads() {
    }

//    @Test
//    void testJwtToken() {
//        User user = new User(1L, "ganesh@gmail.com", "ganesh123!");
//        String token = jwtAuth.generateToken(user);
//        System.out.println(token);
//        System.out.println(jwtAuth.getIdFromToken(token));
//    }
}
