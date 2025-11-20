package sn.groupeisi.m2gl.config; // Attention au nom du package si c'est 'congig' ou 'config'

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext; // NOUVEL IMPORT NÉCESSAIRE
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource; // CORRECTION: R majuscule
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.config.annotation.WsConfigurerAdapter; // CLASSE CORRIGÉE (mais voir note 1)
import org.springframework.ws.transport.http.MessageDispatcherServlet; // NOUVEL IMPORT NÉCESSAIRE
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.xml.xsd.XsdSchema; // CORRECTION: Majuscule

@Configuration
@EnableWs
// NOTE 1: WsConfigurerAdapter est déprécié. Pour les projets modernes, vous pouvez l'enlever.
// Si vous l'enlevez, supprimez 'extends WsconfigurerAdapter' de la ligne ci-dessous.
// Pour la simplicité, je le laisse, en corrigeant son nom.
public class WebServiceConfig extends WsConfigurerAdapter {

    // NOTE 2: La MessageDispatcherServlet est l'équivalent du DispatcherServlet pour SOAP.
    // Elle doit être enregistrée pour intercepter les requêtes /ws.
    @Bean
    public MessageDispatcherServlet messageDispatcherServlet(ApplicationContext applicationContext) {
        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(applicationContext);
        servlet.setTransformWsdlLocations(true);
        return servlet;
    }

    // NOTE 3: L'enregistrement du servlet pour le mapping /ws/*
    // Ceci doit être fait dans une classe de configuration séparée ou dans le main si vous n'étendez pas WsConfigurerAdapter.

    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> wsServlet(MessageDispatcherServlet messageDispatcherServlet) {
        return new ServletRegistrationBean<>(messageDispatcherServlet, "/ws/*");
    }


    @Bean(name="schema")
    public XsdSchema banqueSchema(){ // CORRECTION: S majuscule
        return new SimpleXsdSchema(new ClassPathResource("schema.xsd") ); // CORRECTION: R majuscule et 'Ressource'
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // ... autres configurations
            .authorizeHttpRequests(requests -> requests
                .requestMatchers("/ws/**").permitAll() // <-- AJOUTEZ CETTE LIGNE
                .requestMatchers("/api/authenticate").permitAll()
                // ...
                .anyRequest().authenticated()
            );
        // ...
        return http.build();
    }

    @Bean(name = "banque")
    public DefaultWsdl11Definition banqueWsdl(@Qualifier("schema") XsdSchema banqueSchema) {
        DefaultWsdl11Definition wsdl11Definition = new DefaultWsdl11Definition();
        wsdl11Definition.setPortTypeName("BanquePort");
        wsdl11Definition.setLocationUri("/ws");
        wsdl11Definition.setTargetNamespace("http://www.esmt.com/banque");
        wsdl11Definition.setSchema(banqueSchema);
        return wsdl11Definition;
    }
}
