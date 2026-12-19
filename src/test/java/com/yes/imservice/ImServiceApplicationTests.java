package com.yes.imservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = ImServiceApplication.class, properties = {
        "spring.datasource.url=jdbc:mysql://127.0.0.1:1/im_service_test",
        "spring.datasource.username=unused",
        "spring.datasource.password=unused",
        "im.jwt.secret=${random.uuid}"
})
class ImServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
