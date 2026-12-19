package com.shoppingcart.demo.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.*;

class ServiceKeyFilterTests {
    @Test
    void enExternoLaClaveEsObligatoriaInclusoParaLecturas() throws Exception {
        var key = "a".repeat(48);
        var filter = new ServiceKeyFilter(key);
        for (String credential : new String[]{null, "otra", key}) {
            var request = new MockHttpServletRequest("GET", "/v1/shopping-cart");
            if (credential != null) request.addHeader("X-Service-Key", credential);
            var response = new MockHttpServletResponse();
            var chain = new MockFilterChain();
            filter.doFilter(request, response, chain);
            assertThat(response.getStatus()).isEqualTo(key.equals(credential) ? 200 : 401);
            assertThat(chain.getRequest() != null).isEqualTo(key.equals(credential));
        }
    }

    @Test
    void unaClaveVaciaImpideArrancar() {
        assertThatIllegalStateException().isThrownBy(() -> new ServiceKeyFilter(" "));
    }
}
