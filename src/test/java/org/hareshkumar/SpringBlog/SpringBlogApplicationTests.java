package org.hareshkumar.SpringBlog;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
    "spring.mail.username=test@example.com",
    "spring.mail.password=test-password",
    "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1"
})
class SpringBlogApplicationTests {

    @Test
    void contextLoads() {
    }
}
