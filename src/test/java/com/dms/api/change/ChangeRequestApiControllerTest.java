package com.dms.api.change;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dms.domain.access.service.AccessControlService;
import com.dms.domain.change.mapper.ChangeRequestMapper;
import com.dms.domain.change.service.ChangeRequestCommandService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ChangeRequestApiController.class)
@AutoConfigureMockMvc(addFilters = false)
class ChangeRequestApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ChangeRequestCommandService changeRequestCommandService;

    @MockBean
    private ChangeRequestMapper changeRequestMapper;

    @MockBean
    private AccessControlService accessControlService;

    @Test
    void createShouldReturnFieldValidationErrors() throws Exception {
        mockMvc.perform(post("/api/change-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "projectId": 1,
                                  "environmentId": 2,
                                  "title": "",
                                  "description": "",
                                  "sqlContent": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.error.fieldErrors").isArray())
                .andExpect(jsonPath("$.error.fieldErrors[0].field").exists());
    }
}
