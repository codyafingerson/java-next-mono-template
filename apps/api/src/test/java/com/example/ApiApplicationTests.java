package com.example;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class ApiApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest(name = "{0} {1}")
    @CsvSource(delimiter = '|', textBlock = """
        GET    | /api/v1/hello     |                | Hello, World!
        GET    | /api/v1/hello/Ada |                | Hello, Ada!
        POST   | /api/v1/hello     | {"name":"Ada"}  | Created greeting for Ada with POST!
        PUT    | /api/v1/hello/Ada | {"name":"Grace"} | Replaced Ada with Grace using PUT!
        PATCH  | /api/v1/hello/Ada | {"name":"Lin"}  | Updated Ada to Lin using PATCH!
        DELETE | /api/v1/hello/Ada |                | Deleted greeting for Ada with DELETE!
        """)
    void helloRoutesReturnExpectedGreetings(
        String method, String path, String body, String expectedGreeting
    ) throws Exception {
        var requestBuilder = request(HttpMethod.valueOf(method), path);
        if (body != null) {
            requestBuilder.contentType(MediaType.APPLICATION_JSON).content(body);
        }

        mockMvc.perform(requestBuilder)
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
            .andExpect(content().string(expectedGreeting));
    }
}
