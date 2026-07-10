package cl.duoc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "eureka.client.register-with-eureka=false",
    "eureka.client.fetch-registry=false"
})
class EurekaApplicationTest {

    @Autowired
    private ApplicationContext context;

    @Test
    void contextLoads() {
        assertNotNull(context, "Application context should load");
    }

    @Test
    void eurekaServerAnnotationIsPresent() {
        assertTrue(
            EurekaApplication.class.isAnnotationPresent(EnableEurekaServer.class),
            "EurekaApplication should be annotated with @EnableEurekaServer"
        );
    }

    @Test
    void eurekaServerBeanIsRegistered() {
        assertTrue(
            context.containsBean("eurekaController"),
            "Eureka server should have eurekaController bean registered"
        );
    }
}
