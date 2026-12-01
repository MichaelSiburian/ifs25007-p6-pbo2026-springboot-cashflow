package org.delcom.ifs25007springbootcashflow;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.delcom.ifs25007springbootcashflow.domain.repository.IUserRepository;
import org.delcom.ifs25007springbootcashflow.usecase.AuthUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class AppTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private IUserRepository users;

    @Test
    void contextLoadsAndSeedsRootAdmin() {
        assertTrue(context.containsBean("authUseCase"));
        assertTrue(context.getBean(AuthUseCase.class) != null);
        assertTrue(users.findByUsername("admin").orElseThrow().isAdmin());
    }
}
