package br.com.arautoapi.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.module.SimpleModule;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Configuration
public class JsonConfig {

    @Bean
    public JsonMapperBuilderCustomizer dataHoraSemSegundos() {
        var formato = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        var modulo = new SimpleModule("dataHoraSemSegundos").addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(formato));

        return builder -> builder.addModule(modulo);
    }
}