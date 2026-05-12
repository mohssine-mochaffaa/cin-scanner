package com.scanner.backend.controllers;


import com.scanner.backend.dtos.CinData;
import com.scanner.backend.services.UploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/upload-file")
@CrossOrigin(origins = "http://localhost:4200")
public class MyMainController {

    @Autowired
    UploadService uploadService;


    @PostMapping("/saveData")
    public ResponseEntity<?> saveData(@RequestBody CinData cinData){
        uploadService.saveData(cinData);

        return ResponseEntity.ok().build();
    }


    @PostMapping
    public ResponseEntity<CinData> uploadFile(@RequestParam("recto") MultipartFile recto, @RequestParam("verso") MultipartFile verso) {

        try {

            String resultRecto = uploadService.ocr_image(recto);

            String resultVerso = uploadService.ocr_image(verso);

            String mergedCleanText = uploadService.cleanText(resultRecto) + "\n" + uploadService.cleanText(resultVerso);

            CinData parsed = uploadService.parseCne(mergedCleanText);



                return ResponseEntity.ok(parsed);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(null);
        }
    }
}
