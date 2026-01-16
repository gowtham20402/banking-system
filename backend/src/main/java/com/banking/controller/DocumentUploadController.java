package com.banking.controller;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.banking.entity.Document;
import com.banking.entity.User;
import com.banking.service.DocumentService;
import com.banking.service.UserService;

@RestController
@RequestMapping("/api/customer")
@CrossOrigin(origins = "http://localhost:4200")
public class DocumentUploadController {

    @Autowired
    private UserService userService;

    @Autowired
    private DocumentService documentService;

    @PostMapping("/upload-document")
    public ResponseEntity<?> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "description", required = false) String description,
            Authentication authentication) throws IOException {

        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("File is empty");
        }

        String username = authentication.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user == null) {
            return ResponseEntity.badRequest().body("User not found");
        }

        Document doc = documentService.uploadDocument(user, file, "LOAN_DOCUMENT", description);

        Map<String, Object> response = new HashMap<>();
        response.put("id", doc.getId());
        response.put("fileName", doc.getFileName());
        response.put("documentType", doc.getDocumentType());
        response.put("fileSize", doc.getFileSize());
        response.put("uploadedAt", String.valueOf(doc.getUploadedAt()));
        response.put("message", "Uploaded successfully");

        return ResponseEntity.ok(response);
    }
}
