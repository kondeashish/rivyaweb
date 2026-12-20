package com.rivya.web.web.rest.publicsite;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.rivya.web.IntegrationTest;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** Integration tests for the public website API and pre-rendering. Requires the seed changelog. */
@IntegrationTest
@AutoConfigureMockMvc
@TestPropertySource(properties = { "rivya.form-secret=" + PublicSiteIT.SECRET, "rivya.base-url=https://www.example.com" })
class PublicSiteIT {

    static final String SECRET = "integration-test-secret-0123456789abcdef";

    @Autowired
    private MockMvc mvc;

    @Test
    void siteInfoIsPublicAndHidesPrivateSettings() throws Exception {
        mvc
            .perform(get("/api/public/site"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.settings.company_name").exists())
            .andExpect(jsonPath("$.settings.enquiry_email").doesNotExist());
    }

    @Test
    void servicesAndProductsAreListed() throws Exception {
        mvc.perform(get("/api/public/services")).andExpect(status().isOk()).andExpect(jsonPath("$[0].slug").exists());
        mvc.perform(get("/api/public/products/rivya-e-office")).andExpect(status().isOk()).andExpect(jsonPath("$.images[0].url").exists());
        mvc.perform(get("/api/public/products/does-not-exist")).andExpect(status().isNotFound());
    }

    @Test
    void publicPagesArePreRenderedWithSeoTags() throws Exception {
        mvc
            .perform(get("/__render").requestAttr("jakarta.servlet.forward.request_uri", "/about"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("<title>About Us |")))
            .andExpect(content().string(containsString("rel=\"canonical\" href=\"https://www.example.com/about\"")))
            .andExpect(content().string(containsString("id=\"rivya-initial\"")));
        mvc.perform(get("/__render").requestAttr("jakarta.servlet.forward.request_uri", "/no-such-page")).andExpect(status().isNotFound());
        mvc
            .perform(get("/__render").requestAttr("jakarta.servlet.forward.request_uri", "/admin/user-management"))
            .andExpect(status().isOk())
            .andExpect(content().string(not(containsString("rivya-initial"))));
    }

    @Test
    void sitemapAndRobots() throws Exception {
        mvc.perform(get("/sitemap.xml")).andExpect(status().isOk()).andExpect(content().string(containsString("https://www.example.com/services/")));
        mvc.perform(get("/robots.txt")).andExpect(status().isOk()).andExpect(content().string(containsString("Sitemap:")));
    }

    @Test
    void enquiryValidationAndAcceptance() throws Exception {
        mvc
            .perform(post("/api/public/enquiries").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\",\"email\":\"bad\"}"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.errors.name").exists())
            .andExpect(jsonPath("$.errors.consent").exists());

        String body =
            "{\"name\":\"Asha Patil\",\"company\":\"Test Co\",\"email\":\"asha@example.com\",\"mobile\":\"+91 98765 43210\"," +
            "\"serviceRequired\":\"Cloud\",\"message\":\"Need hosting\",\"consent\":true,\"sourcePage\":\"/contact\",\"token\":\"" + token(10) + "\"}";
        mvc.perform(post("/api/public/enquiries").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andExpect(jsonPath("$.ok").value(true));

        String tooFast = body.replace(token(10), token(0));
        mvc.perform(post("/api/public/enquiries").contentType(MediaType.APPLICATION_JSON).content(tooFast)).andExpect(status().isUnprocessableEntity());
    }

    private static String token(long secondsAgo) throws Exception {
        String ts = Long.toString(Instant.now().getEpochSecond() - secondsAgo);
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return ts + "." + HexFormat.of().formatHex(mac.doFinal(("form|" + ts).getBytes(StandardCharsets.UTF_8)));
    }
}
