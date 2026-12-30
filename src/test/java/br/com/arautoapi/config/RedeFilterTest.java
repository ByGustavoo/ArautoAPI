package br.com.arautoapi.config;

import br.com.arautoapi.exceptions.handler.GlobalExceptionHandler;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.List;

@SpringBootTest
class RedeFilterTest extends AbstractTest {

    @Autowired
    private GlobalExceptionHandler globalExceptionHandler;

    @Test
    void doFilterTest() throws Exception {
        Assertions.assertEquals(200, abrirDe("192.168.0.20"));
        Assertions.assertEquals(200, abrirDe("127.0.0.1"));
        Assertions.assertEquals(403, abrirDe("192.168.1.20"));
        Assertions.assertEquals(403, abrirDe("0:0:0:0:0:0:0:1"));
    }

    private int abrirDe(String endereco) throws Exception {
        var request = new MockHttpServletRequest("GET", "/v1/sessao");
        var response = new MockHttpServletResponse();

        request.setRemoteAddr(endereco);
        new RedeFilter(List.of("127.0.0.1", " 192.168.0.0/24"), globalExceptionHandler).doFilter(request, response, new MockFilterChain());

        return response.getStatus();
    }
}