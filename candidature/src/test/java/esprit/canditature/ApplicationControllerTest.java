package esprit.canditature;

import com.fasterxml.jackson.databind.ObjectMapper;
import esprit.canditature.dto.*;
import esprit.canditature.entity.Application;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.ApplicationRepository;
import feign.FeignException;
import feign.Request;
import feign.RetryableException;
import feign.codec.DecodeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false"
})
@AutoConfigureMockMvc
class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ApplicationRepository applicationRepository;

    @MockBean
    private CandidatClient candidatClient;

    @MockBean
    private JobClient jobClient;

    private Candidate sampleCandidate;
    private JobDto sampleJob;

    @BeforeEach
    void setUp() {
        applicationRepository.deleteAll();
        sampleCandidate = new Candidate(
                1L, "Badia", "Abouhdid", "badia@example.com",
                new Address(1L, "Avenue Habib Bourguiba", "12B", "1001", 1L)
        );
        sampleJob = new JobDto(
                1L, "Java Spring Boot Developer", "Build microservices", true, LocalDate.of(2026, 9, 1)
        );
    }

    private Request dummyRequest() {
        return Request.create(Request.HttpMethod.GET, "http://CANDIDAT/mic1/candidates/1",
                Map.of(), null, StandardCharsets.UTF_8, null);
    }

    @Test
    void demoGetCandidat_shouldReturnCandidateWithAddress() throws Exception {
        when(candidatClient.findById(1L)).thenReturn(sampleCandidate);

        mockMvc.perform(get("/mic3/candidature/candidat/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstname").value("Badia"))
                .andExpect(jsonPath("$.address.zipCode").value("1001"));
    }

    @Test
    void createApplication_whenValid_shouldReturn201() throws Exception {
        when(candidatClient.findById(1L)).thenReturn(sampleCandidate);
        when(jobClient.findById(1L)).thenReturn(sampleJob);

        ApplicationRequest request = new ApplicationRequest(1L, 1L, "Très motivée par ce poste", null);

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.candidateId").value(1))
                .andExpect(jsonPath("$.jobId").value(1))
                .andExpect(jsonPath("$.applicationDate").value(LocalDate.now().toString()))
                .andExpect(jsonPath("$.candidate.email").value("badia@example.com"))
                .andExpect(jsonPath("$.job.name").value("Java Spring Boot Developer"));
    }

    @Test
    void createApplication_rule1_candidateNotFound_shouldReturn404() throws Exception {
        when(candidatClient.findById(999L))
                .thenThrow(new FeignException.NotFound("Not Found", dummyRequest(), null, Collections.emptyMap()));

        ApplicationRequest request = new ApplicationRequest(999L, 1L, "Motivation", null);

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createApplication_rule2_jobNotFound_shouldReturn404() throws Exception {
        when(candidatClient.findById(1L)).thenReturn(sampleCandidate);
        when(jobClient.findById(999L))
                .thenThrow(new FeignException.NotFound("Not Found", dummyRequest(), null, Collections.emptyMap()));

        ApplicationRequest request = new ApplicationRequest(1L, 999L, "Motivation", null);

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createApplication_rule3_jobUnavailable_shouldReturn409() throws Exception {
        JobDto closedJob = new JobDto(2L, "Data Engineer", "Pipelines", false, LocalDate.of(2026, 7, 15));
        when(candidatClient.findById(1L)).thenReturn(sampleCandidate);
        when(jobClient.findById(2L)).thenReturn(closedJob);

        ApplicationRequest request = new ApplicationRequest(1L, 2L, "Motivation", null);

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message", containsString("disponible")));
    }

    @Test
    void createApplication_rule4_duplicateApplication_shouldReturn409() throws Exception {
        applicationRepository.save(new Application(1L, 1L, "Première candidature", LocalDate.now()));
        when(candidatClient.findById(1L)).thenReturn(sampleCandidate);
        when(jobClient.findById(1L)).thenReturn(sampleJob);

        ApplicationRequest request = new ApplicationRequest(1L, 1L, "Deuxième tentative", null);

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void createApplication_rule5_futureDate_shouldReturn400() throws Exception {
        ApplicationRequest request = new ApplicationRequest(1L, 1L, "Motivation", LocalDate.now().plusDays(3));

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void createApplication_serviceUnavailable_shouldReturn503() throws Exception {
        when(candidatClient.findById(1L))
                .thenThrow(new RetryableException(503, "Connection refused", Request.HttpMethod.GET, (Long) null, dummyRequest()));

        ApplicationRequest request = new ApplicationRequest(1L, 1L, "Motivation", null);

        mockMvc.perform(post("/mic3/candidature/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }

    @Test
    void getCandidate_decodeException_shouldReturn502() throws Exception {
        when(candidatClient.findById(1L))
                .thenThrow(new DecodeException(502, "JSON invalide", dummyRequest()));

        mockMvc.perform(get("/mic3/candidature/candidat/1"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.status").value(502));
    }

    @Test
    void crudEndpoints_getAllFiltered_getByIdEnriched_update_delete() throws Exception {
        Application saved = applicationRepository.save(new Application(1L, 1L, "Initiale", LocalDate.now()));
        when(candidatClient.findById(1L)).thenReturn(sampleCandidate);
        when(jobClient.findById(1L)).thenReturn(sampleJob);

        // GET /applications?candidateId=1
        mockMvc.perform(get("/mic3/candidature/applications").param("candidateId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // GET /applications/{id}
        mockMvc.perform(get("/mic3/candidature/applications/" + saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidate.firstname").value("Badia"))
                .andExpect(jsonPath("$.job.name").value("Java Spring Boot Developer"));

        // PUT /applications/{id}
        ApplicationUpdateRequest update = new ApplicationUpdateRequest("Motivation mise à jour", null);
        mockMvc.perform(put("/mic3/candidature/applications/" + saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.motivation").value("Motivation mise à jour"));

        // DELETE /applications/{id}
        mockMvc.perform(delete("/mic3/candidature/applications/" + saved.getId()))
                .andExpect(status().isNoContent());
    }
}
