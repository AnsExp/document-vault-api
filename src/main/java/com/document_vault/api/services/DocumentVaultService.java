package com.document_vault.api.services;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.document_vault.api.data.DocumentVault;
import com.document_vault.api.data.DocumentVaultResponse;
import com.document_vault.api.repositories.DocumentRecordRepository;

@Service
public class DocumentVaultService {
	private final DocumentRecordRepository documentRecordRepository;
	private final Path storagePath;

	public DocumentVaultService(
			DocumentRecordRepository documentRecordRepository,
			@Value("${app.documents.storage-path}") String storagePath) {
		this.documentRecordRepository = documentRecordRepository;
		this.storagePath = Paths.get(storagePath).toAbsolutePath().normalize();
	}

	@Transactional
	public List<DocumentVaultResponse> saveDocuments(List<MultipartFile> documents) {
		try {
			Files.createDirectories(storagePath);
		} catch (IOException e) {
			throw new IllegalStateException("Could not create storage directory", e);
		}

		return documents.stream()
				.map(this::saveOne)
				.toList();
	}

	@Transactional(readOnly = true)
	public DocumentVault findById(String id) {
		return documentRecordRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Document not found: " + id));
	}

	private DocumentVaultResponse saveOne(MultipartFile multipartFile) {
		if (multipartFile.isEmpty()) {
			throw new IllegalArgumentException("One of the uploaded files is empty");
		}

		String originalName = multipartFile.getOriginalFilename();
		String safeName = sanitizeFilename(originalName == null ? "document" : originalName);

		DocumentVault document = DocumentVault.builder()
				.filename(safeName)
				.filepath("")
				.filesize(multipartFile.getSize())
				.contentType(resolveContentType(multipartFile.getContentType()))
				.createdAt(LocalDateTime.now())
				.content(toBytes(multipartFile))
				.build();

		DocumentVault saved = documentRecordRepository.save(document);

		Path targetPath = storagePath.resolve(saved.getId() + "_" + safeName);
		copyToStorage(multipartFile, targetPath);

		saved.setFilepath(targetPath.toString());
		documentRecordRepository.save(saved);

		String url = ServletUriComponentsBuilder.fromCurrentContextPath()
				.path("/documents/{id}")
				.buildAndExpand(saved.getId())
				.toUriString();

		return new DocumentVaultResponse(
				saved.getId(),
				saved.getFilesize(),
				saved.getFilepath(),
				saved.getFilename(),
				url);
	}

	private void copyToStorage(MultipartFile multipartFile, Path targetPath) {
		try (InputStream inputStream = multipartFile.getInputStream()) {
			Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			throw new IllegalStateException("Could not copy file to storage", e);
		}
	}

	private byte[] toBytes(MultipartFile multipartFile) {
		try {
			return multipartFile.getBytes();
		} catch (IOException e) {
			throw new IllegalStateException("Could not read file bytes", e);
		}
	}

	private String sanitizeFilename(String filename) {
		return Paths.get(filename).getFileName().toString();
	}

	private String resolveContentType(String contentType) {
		if (contentType == null || contentType.isBlank()) {
			return "application/octet-stream";
		}
		return contentType;
	}

}
