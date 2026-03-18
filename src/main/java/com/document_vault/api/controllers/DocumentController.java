package com.document_vault.api.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.document_vault.api.data.DocumentVault;
import com.document_vault.api.data.DocumentVaultResponse;
import com.document_vault.api.services.DocumentVaultService;

@RestController
public class DocumentController {
	private final DocumentVaultService documentVaultService;

	public DocumentController(DocumentVaultService documentVaultService) {
		this.documentVaultService = documentVaultService;
	}

	@PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> recibirArchivos(
			@RequestParam List<MultipartFile> documents) {

		if (documents == null || documents.isEmpty()) {
			return ResponseEntity.badRequest().body(Map.of("error", "Empty file list"));
		}

		List<DocumentVaultResponse> savedDocuments = documentVaultService.saveDocuments(documents);

		return ResponseEntity.ok(savedDocuments);
	}

	@GetMapping("/documents/{id}")
	public ResponseEntity<byte[]> consultarDocumento(@PathVariable String id) {
		DocumentVault document = documentVaultService.findById(id);

		MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;
		try {
			mediaType = MediaType.parseMediaType(document.getContentType());
		} catch (Exception ignored) {
		}

		ContentDisposition disposition = ContentDisposition.inline()
				.filename(document.getFilename())
				.build();

		return ResponseEntity.ok()
				.contentType(mediaType)
				.header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
				.body(document.getContent());
	}
}
