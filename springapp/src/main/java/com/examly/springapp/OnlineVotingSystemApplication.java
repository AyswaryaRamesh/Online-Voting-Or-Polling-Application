// package com.examly.springapp;

// import org.springframework.boot.SpringApplication;
// import org.springframework.boot.autoconfigure.SpringBootApplication;
// @SpringBootApplication(exclude = { 
//     org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class 
// })
// public class OnlineVotingSystemApplication {
//     public static void main(String[] args) {
//         SpringApplication.run(OnlineVotingSystemApplication.class, args);
//     }
// }
package com.examly.springapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class OnlineVotingSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(OnlineVotingSystemApplication.class, args);
    }
}
