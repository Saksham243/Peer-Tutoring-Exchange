package edu.sst.peertutoringexchange;

import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import edu.sst.peertutoringexchange.dto.ErrorResponse;
import edu.sst.peertutoringexchange.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import com.jayway.jsonpath.JsonPath;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;

@AutoConfigureMockMvc
@SpringBootTest
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:peer-tutoring-test;DB_CLOSE_DELAY=-1")
class PeerTutoringExchangeApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private TutorProfileRepository tutorProfileRepository;

	@Autowired
	private TutoringOfferRepository tutoringOfferRepository;

	@BeforeEach
	void clearDatabase() {
		tutoringOfferRepository.deleteAll();
		tutorProfileRepository.deleteAll();
	}

	@Test
	void contextLoads() {
	}

	@Test
	void paginatedEndpointsAndPatchValidationWork() throws Exception {
		MvcResult profileResult = mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tutorName":"Asha Rao","contactEmail":"asha@example.test",
								"bio":"Teaches Java to beginners","subjectTags":["java","beginner"]}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.subjectTags").value("java,beginner"))
				.andReturn();
		Number profileIdValue = JsonPath.read(profileResult.getResponse().getContentAsString(), "$.id");
		long profileId = profileIdValue.longValue();

		mockMvc.perform(get("/api/profiles").param("page", "0").param("size", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(1))
				.andExpect(jsonPath("$.totalElements").value(1))
				.andExpect(jsonPath("$.totalPages").value(1));

		mockMvc.perform(get("/api/profiles/search").param("tag", "JAVA"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1));

		mockMvc.perform(get("/api/profiles").param("page", "4"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(0))
				.andExpect(jsonPath("$.totalElements").value(1));
		mockMvc.perform(get("/api/profiles/search").param("tag", "no-match").param("page", "3"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalPages").value(0))
				.andExpect(jsonPath("$.first").value(true))
				.andExpect(jsonPath("$.last").value(true));

		mockMvc.perform(post("/api/listings")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"offerTitle":"Java collections practice",
								"description":"Beginner exercises on lists and maps",
								"topicTags":["collections","java"],"tutorId":%d}
								""".formatted(profileId)))
				.andExpect(status().isCreated());

		mockMvc.perform(get("/api/listings"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1));
		mockMvc.perform(get("/api/listings/search").param("tag", "COLLECTIONS"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1));
		mockMvc.perform(get("/api/listings/by-owner/{id}", profileId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1));
		mockMvc.perform(get("/api/listings/search").param("tag", "missing"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(0))
				.andExpect(jsonPath("$.first").value(true))
				.andExpect(jsonPath("$.last").value(true));
		mockMvc.perform(get("/api/listings").param("size", "101"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.size").exists());
		mockMvc.perform(get("/api/profiles/not-a-number"))
				.andExpect(status().isBadRequest());
		mockMvc.perform(get("/api/profiles/search").param("tag", " "))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.tag").exists());

		mockMvc.perform(patch("/api/profiles/{id}", profileId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"tutorName\":null}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.errors").isEmpty());
		mockMvc.perform(put("/api/profiles/{id}", profileId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tutorName":" ","contactEmail":"asha@example.test",
								"bio":"Teaches Java to beginners","subjectTags":["java"]}
								"""))
				.andExpect(status().isBadRequest());

		mockMvc.perform(patch("/api/profiles/{id}", profileId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.tutorName").value("Asha Rao"));

		mockMvc.perform(patch("/api/profiles/{id}", profileId)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"subjectTags\":[]}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.subjectTags").value(""));
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_XML)
						.content("<profile/>"))
				.andExpect(status().isUnsupportedMediaType());
		mockMvc.perform(put("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{}"))
				.andExpect(status().isMethodNotAllowed());

		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"tutorName\":\"A\",\"contactEmail\":\"bad\",\"bio\":\"x\",\"subjectTags\":[]}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors").isNotEmpty());
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"tutorName":"Asha Again","contactEmail":"ASHA@example.test",
								"bio":"Another tutor profile","subjectTags":[]}
								"""))
				.andExpect(status().isConflict());
		mockMvc.perform(post("/api/profiles")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{invalid"))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/profiles/0"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.id").exists());
		mockMvc.perform(get("/api/profiles/999"))
				.andExpect(status().isNotFound());
		mockMvc.perform(get("/api/listings/999"))
				.andExpect(status().isNotFound());
		mockMvc.perform(get("/api/listings/by-owner/999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.path").value("/api/listings/by-owner/999"));
	}

	@Test
	void unexpectedExceptionsReturnSafeServerError() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setRequestURI("/simulated-error");

		ResponseEntity<ErrorResponse> response = new GlobalExceptionHandler()
				.catchAll(new IllegalStateException("private details"), request);

		assertEquals(500, response.getStatusCode().value());
		assertEquals("Internal server error", response.getBody().message());
		assertEquals("/simulated-error", response.getBody().path());
		assertEquals(java.util.Map.of(), response.getBody().errors());
	}
}
