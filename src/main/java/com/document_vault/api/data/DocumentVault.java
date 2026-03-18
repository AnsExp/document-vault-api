package com.document_vault.api.data;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "documents")
public class DocumentVault {
	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private String id;
	@Column(nullable = false)
	private String filename;
	@Column(nullable = false)
	private String filepath;
	@Column(nullable = false)
	private Long filesize;
	@Column(nullable = false)
	private String contentType;
	@Lob
	@Column(nullable = false, columnDefinition = "LONGBLOB")
	private byte[] content;
	@Column(nullable = false)
	private LocalDateTime createdAt;
}
