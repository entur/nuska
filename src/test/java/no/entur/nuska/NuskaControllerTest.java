package no.entur.nuska;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import no.entur.nuska.security.NuskaAuthorizationService;
import no.entur.nuska.service.NisabaBlobStoreService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class NuskaControllerTest {

  private static final String CODESPACE = "rut";
  private static final String IMPORT_KEY = "rut_2024-01-15T10_30_00.000";
  private static final String BLOB_NAME =
    "imported/" + CODESPACE + '/' + IMPORT_KEY + ".zip";
  private static final byte[] CONTENT =
    "dataset".getBytes(StandardCharsets.UTF_8);

  @Test
  void testGetDataset() throws Exception {
    NisabaBlobStoreService blobStoreService = mock(
      NisabaBlobStoreService.class
    );
    when(blobStoreService.getBlob(CODESPACE, IMPORT_KEY))
      .thenReturn(new NuskaByteArrayResource(CONTENT, BLOB_NAME));
    MockMvc mockMvc = MockMvcBuilders
      .standaloneSetup(
        new NuskaController(
          mock(NuskaAuthorizationService.class),
          blobStoreService
        )
      )
      .build();

    mockMvc
      .perform(
        get("/timetable-data/datasets/" + CODESPACE + "/version/" + IMPORT_KEY)
      )
      .andExpect(status().isOk())
      .andExpect(
        header()
          .string(
            HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=\"" + BLOB_NAME + "\""
          )
      )
      .andExpect(content().bytes(CONTENT));
  }
}
