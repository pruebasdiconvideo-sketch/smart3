package com.smartpoweron.gestion_materiales;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica que los recursos estáticos front-end (Bootstrap, Bootstrap Icons,
 * hoja de estilos propia y bundle JS) se sirven correctamente desde /static y
 * que la página de login los referencia con rutas locales (no webjars).
 *
 * <p>Es la prueba de que el diseño y los estilos sí se muestran al ejecutar la app.</p>
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RecursosEstaticosTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate rest;

    @Test
    void css_bootstrap_se_sirve_ok() {
        ResponseEntity<String> r = rest.getForEntity(url("/css/bootstrap.min.css"), String.class);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(r.getBody()).contains("bootstrap");
    }

    @Test
    void css_bootstrap_icons_se_sirve_ok() {
        ResponseEntity<String> r = rest.getForEntity(url("/css/bootstrap-icons.min.css"), String.class);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(r.getBody()).contains("bootstrap-icons");
    }

    @Test
    void css_app_se_sirve_ok() {
        ResponseEntity<String> r = rest.getForEntity(url("/css/app.css"), String.class);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(r.getBody()).contains("--spo-primary");
    }

    @Test
    void js_bootstrap_bundle_se_sirve_ok() {
        ResponseEntity<String> r = rest.getForEntity(url("/js/bootstrap.bundle.min.js"), String.class);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(r.getBody()).contains("Bootstrap");
    }

    @Test
    void fuentes_bootstrap_icons_se_sirven_ok() {
        ResponseEntity<byte[]> woff2 = rest.getForEntity(url("/fonts/bootstrap-icons.woff2"), byte[].class);
        assertThat(woff2.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(woff2.getBody()).isNotEmpty();
    }

    @Test
    void login_referencia_css_local_y_no_webjars() {
        ResponseEntity<String> r = rest.getForEntity(url("/login"), String.class);
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.OK);
        String html = r.getBody();
        assertThat(html).contains("/css/bootstrap.min.css");
        assertThat(html).contains("/css/bootstrap-icons.min.css");
        assertThat(html).doesNotContain("/webjars/");
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
