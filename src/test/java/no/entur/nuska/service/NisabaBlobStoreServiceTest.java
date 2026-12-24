package no.entur.nuska.service;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import no.entur.nuska.model.DatasetImport;
import no.entur.nuska.repository.NuskaLocalDiskBlobStoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ByteArrayResource;

class NisabaBlobStoreServiceTest {

  private static final String CONTAINER_NAME = "nisaba-exchange";
  private static final String CODESPACE = "abc";
  private static final String IMPORT_KEY = "abc_2024-01-15T10_30_00.000";
  private static final String CONTENT = "dataset";

  @TempDir
  private Path baseFolder;

  private NuskaLocalDiskBlobStoreRepository repository;
  private NisabaBlobStoreService service;

  @BeforeEach
  void setUp() {
    repository = new NuskaLocalDiskBlobStoreRepository(baseFolder.toString());
    service = new NisabaBlobStoreService(CONTAINER_NAME, repository);
  }

  @Test
  void testGetBlob() {
    uploadDataset();

    assertEquals(CONTENT, contentOf(service.getBlob(CODESPACE, IMPORT_KEY)));
  }

  @Test
  void testGetUnknownBlob() {
    assertNull(service.getBlob(CODESPACE, IMPORT_KEY));
  }

  @Test
  void testGetLatestBlob() {
    uploadDataset();

    assertEquals(CONTENT, contentOf(service.getLatestBlob(CODESPACE)));
  }

  @Test
  void testGetUnknownLatestBlob() {
    assertNull(service.getLatestBlob(CODESPACE));
  }

  @Test
  void testGetImportList() {
    uploadDataset();

    List<DatasetImport> imports = service.getImportList(CODESPACE);
    assertEquals(1, imports.size());
    assertEquals(IMPORT_KEY, imports.getFirst().importKey());
  }

  private void uploadDataset() {
    repository.uploadBlob(
      "imported/" + CODESPACE + '/' + IMPORT_KEY + ".zip",
      new ByteArrayInputStream(CONTENT.getBytes(StandardCharsets.UTF_8))
    );
  }

  private static String contentOf(ByteArrayResource resource) {
    assertNotNull(resource);
    return new String(resource.getByteArray(), StandardCharsets.UTF_8);
  }
}
