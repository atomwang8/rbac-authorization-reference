package com.example.rbac.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class PolicyCaseControllerTest {

    @Autowired
    WebApplicationContext context;

    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    void unauthenticatedIs401() throws Exception {
        mvc.perform(get("/api/cases")).andExpect(status().isUnauthorized());
    }

    @Test
    void agentListContainsOnlyOwnCases() throws Exception {
        mvc.perform(get("/api/cases").header("X-Demo-User", "agent1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CASE-1001")))
                .andExpect(content().string(not(containsString("CASE-1002"))));
    }

    @Test
    void auditorSeesAllCasesAndAuditLog() throws Exception {
        mvc.perform(get("/api/cases").header("X-Demo-User", "auditor1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CASE-1002")));
        mvc.perform(get("/api/audit").header("X-Demo-User", "auditor1"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/audit").header("X-Demo-User", "agent1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void fullApprovalFlow() throws Exception {
        String created = mvc.perform(post("/api/cases")
                        .header("X-Demo-User", "agent1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"branch\":\"TPE\",\"amount\":400000}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = created.replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        mvc.perform(post("/api/cases/" + id + "/submit")
                        .header("X-Demo-User", "agent1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBMITTED"));

        // Agent cannot approve; underwriter in the same branch can.
        mvc.perform(post("/api/cases/" + id + "/approve")
                        .header("X-Demo-User", "agent1"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/cases/" + id + "/approve")
                        .header("X-Demo-User", "uw1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void dualRoleUserCannotApproveOwnSubmission() throws Exception {
        String created = mvc.perform(post("/api/cases")
                        .header("X-Demo-User", "dual1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"branch\":\"TPE\",\"amount\":100000}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = created.replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        mvc.perform(post("/api/cases/" + id + "/submit")
                .header("X-Demo-User", "dual1")).andExpect(status().isOk());
        mvc.perform(post("/api/cases/" + id + "/approve")
                        .header("X-Demo-User", "dual1"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/cases/" + id + "/decision")
                        .param("permission", "POLICY_APPROVE")
                        .header("X-Demo-User", "dual1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.allowed").value(false))
                .andExpect(content().string(containsString("separation of duties")));
    }

    @Test
    void claimsAndAdminAreSeparateWorlds() throws Exception {
        mvc.perform(get("/api/claims").header("X-Demo-User", "claims1"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/claims").header("X-Demo-User", "agent1"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/roles").header("X-Demo-User", "admin1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("SENIOR_UNDERWRITER")));
        mvc.perform(get("/api/admin/roles").header("X-Demo-User", "auditor1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void meReflectsMappedRolesAndPermissions() throws Exception {
        mvc.perform(get("/api/me").header("X-Demo-User", "uw1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roles[0]").value("UNDERWRITER"))
                .andExpect(content().string(containsString("POLICY_APPROVE")))
                .andExpect(content().string(not(containsString("POLICY_CREATE"))));
    }
}
