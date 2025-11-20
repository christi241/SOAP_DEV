package sn.groupeisi.m2gl;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.context.SpringBootTest;
import sn.groupeisi.m2gl.config.AsyncSyncConfiguration;
import sn.groupeisi.m2gl.config.EmbeddedKafka;
import sn.groupeisi.m2gl.config.EmbeddedSQL;
import sn.groupeisi.m2gl.config.JacksonConfiguration;
import sn.groupeisi.m2gl.config.TestSecurityConfiguration;

/**
 * Base composite annotation for integration tests.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(classes = { Ms2App.class, JacksonConfiguration.class, AsyncSyncConfiguration.class, TestSecurityConfiguration.class })
@EmbeddedSQL
@EmbeddedKafka
public @interface IntegrationTest {
}
