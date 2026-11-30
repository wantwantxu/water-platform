package com.bixww.audit;

import com.bixww.ss.controller.SsGridsetController;
import com.bixww.ss.service.SsGridsetService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SsGridsetUploadTraversalTest {
    @Test
    void originalFilenameCannotEscapeUploadDirectory() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("../AUDIT_escape.nc");
        AtomicReference<File> destination = new AtomicReference<>();
        doAnswer(invocation -> {
            destination.set(invocation.getArgument(0));
            return null;
        }).when(file).transferTo(any(File.class));

        SsGridsetService service = mock(SsGridsetService.class);
        when(service.read(any())).thenReturn(false);
        SsGridsetController controller = new SsGridsetController();
        ReflectionTestUtils.setField(controller, "ssGridsetService", service);

        controller.upload(file);

        Path uploadRoot = new File("upload/").getCanonicalFile().toPath();
        Path target = destination.get().getCanonicalFile().toPath();
        assertThat(target.startsWith(uploadRoot)).isTrue();
        assertThat(target.getParent()).isEqualTo(uploadRoot);
        assertThat(target.getFileName().toString()).isEqualTo("AUDIT_escape.nc");
        verify(service).read(destination.get().getAbsolutePath());
    }
}
