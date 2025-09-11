package com.example.demo;

import com.example.demo.entity.Company;
import com.google.gson.Gson;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class CompanyControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final Gson gson = new Gson();

    @BeforeEach
    void cleanCompanies() throws Exception {
        jdbcTemplate.execute("DELETE FROM employee");
        jdbcTemplate.execute("DELETE FROM company");
        jdbcTemplate.execute("ALTER TABLE company AUTO_INCREMENT = 1");
        jdbcTemplate.execute("ALTER TABLE employee AUTO_INCREMENT = 1");
    }

    private String createCompanyJson(String name) {
        Company company = new Company();
        company.setName(name);
        return gson.toJson(company);
    }

    private void createCompany() throws Exception {
        String company = createCompanyJson("Spring");
        mockMvc.perform(post("/companies").contentType(MediaType.APPLICATION_JSON).content(company));
    }

    @Test
    void should_return_created_company_when_post_companies() throws Exception {
        createCompany();

        mockMvc.perform(get("/companies").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Spring"));
    }

    @Test
    void should_return_all_companies_when_no_param() throws Exception {
        createCompany();

        mockMvc.perform(get("/companies").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void should_return_company_when_get_id_found() throws Exception {
        createCompany();

        MockHttpServletRequestBuilder request = get("/companies/1")
                .contentType(MediaType.APPLICATION_JSON);
        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Spring"));
    }

    @Test
    void should_return_company_when_put_with_id_found() throws Exception {
        createCompany();
        String requestBody = createCompanyJson("Spring2");
        MockHttpServletRequestBuilder request = put("/companies/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Spring2"));
    }

    @Test
    void should_return_no_content_when_delete_id_found() throws Exception {
        createCompany();

        MockHttpServletRequestBuilder request = delete("/companies/1")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isNoContent());
    }

    @Test
    void should_return_truncated_companies_when_page_size_is_limit() throws Exception {
        createCompany();
        createCompany();
        createCompany();
        createCompany();
        createCompany();
        createCompany();
        MockHttpServletRequestBuilder request = get("/companies?page=1&size=5")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5));
    }

    @Test
    void should_status_404_when_get_company_by_id_not_found() throws Exception {
        MockHttpServletRequestBuilder request = get("/companies/999")
                .contentType(MediaType.APPLICATION_JSON);

        mockMvc.perform(request)
                .andExpect(status().isNotFound());
    }

    @Test
    void should_status_404_when_put_company_by_id_not_found() throws Exception {
        String requestBody = createCompanyJson("Spring2");
        MockHttpServletRequestBuilder request = put("/companies/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody);

        mockMvc.perform(request)
                .andExpect(status().isNotFound());
    }

    @Test
    void should_status_404_when_delete_company_by_id_not_found() throws Exception {
        mockMvc.perform(delete("/companies/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void should_create_and_get_company() throws Exception {
        String requestBody = createCompanyJson("TechCorp");
        mockMvc.perform(post("/companies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("TechCorp"));

        mockMvc.perform(get("/companies/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("TechCorp"));
    }

    @Test
    void should_delete_company_and_verify_not_found() throws Exception {
        String requestBody = createCompanyJson("DeleteMe");
        mockMvc.perform(post("/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));
        mockMvc.perform(delete("/companies/1"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/companies/1"))
                .andExpect(status().isNotFound());
    }
}
