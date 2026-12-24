package no.entur.nuska;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import no.entur.nuska.config.WebMvcConfig;
import no.entur.nuska.security.NuskaAuthorizationService;
import no.entur.nuska.service.NisabaBlobStoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.handler.MappedInterceptor;

class UnknownQueryParameterInterceptorTest {

  private static final String DECLARED_PARAMETER_PATH =
    "/timetable-data/declared-parameter";

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    NisabaBlobStoreService blobStoreService = mock(
      NisabaBlobStoreService.class
    );
    when(blobStoreService.getLatestBlob("rut"))
      .thenReturn(
        new ByteArrayResource(new byte[0]) {
          @Override
          public String getFilename() {
            return "rut.zip";
          }
        }
      );
    NuskaController controller = new NuskaController(
      mock(NuskaAuthorizationService.class),
      blobStoreService
    );
    mockMvc =
      MockMvcBuilders
        .standaloneSetup(controller, new DeclaredParameterController())
        .addInterceptors(
          new MappedInterceptor(
            WebMvcConfig.QUERY_PARAMETER_CHECK_INCLUDED_PATHS,
            WebMvcConfig.QUERY_PARAMETER_CHECK_EXCLUDED_PATHS,
            new UnknownQueryParameterInterceptor()
          )
        )
        .build();
  }

  @Test
  void testDeclaredParameterIsAccepted() throws Exception {
    mockMvc
      .perform(get(DECLARED_PARAMETER_PATH).param("filter", "abc"))
      .andExpect(status().isOk());
  }

  @Test
  void testNoParameterIsAccepted() throws Exception {
    mockMvc
      .perform(get("/timetable-data/datasets/rut/latest"))
      .andExpect(status().isOk());
  }

  @Test
  void testParameterWithWrongCaseIsRejected() throws Exception {
    mockMvc
      .perform(get(DECLARED_PARAMETER_PATH).param("Filter", "abc"))
      .andExpect(status().isBadRequest())
      .andExpect(result ->
        assertEquals(
          "Unknown query parameter: 'Filter'",
          result.getResolvedException().getMessage()
        )
      );
  }

  @Test
  void testUnknownParameterIsRejected() throws Exception {
    mockMvc
      .perform(get("/timetable-data/datasets/rut/versions").param("limit", "5"))
      .andExpect(status().isBadRequest());
  }

  @Test
  void testOpenApiSpecAcceptsAnyParameter() throws Exception {
    mockMvc
      .perform(get("/timetable-data/openapi.yaml").param("v", "123"))
      .andExpect(status().isOk());
  }

  /**
   * No endpoint of the timetable API declares a query parameter: this endpoint stands in for one
   * that does.
   */
  @RestController
  static class DeclaredParameterController {

    @GetMapping(DECLARED_PARAMETER_PATH)
    ResponseEntity<Void> get(
      @RequestParam(name = "filter", required = false) String filter
    ) {
      return ResponseEntity.ok().build();
    }
  }
}
