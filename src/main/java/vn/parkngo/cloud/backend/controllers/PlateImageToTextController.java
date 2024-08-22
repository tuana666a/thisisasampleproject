package vn.parkngo.cloud.backend.controllers;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import vn.parkngo.cloud.backend.exceptions.NoFileUploadException;
import vn.parkngo.cloud.backend.exceptions.SafeException;
import vn.parkngo.cloud.backend.payloads.BaseResponse;

import java.io.IOException;

@RestController
@RequestMapping("/api")
@Profile("fake-plate-image-to-text")
public class PlateImageToTextController {
    @PostMapping("/plate-recognize")
    public ResponseEntity<BaseResponse<String>> recognize(
            @RequestParam("file") MultipartFile file
    ) throws SafeException, IOException {
        if (file == null) {
            throw new NoFileUploadException("file");
        }
        // TODO: need to store file or not?
        return ResponseEntity.ok(BaseResponse.success("11A-11111"));
    }
}
