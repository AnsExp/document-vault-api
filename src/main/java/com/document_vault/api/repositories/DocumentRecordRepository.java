package com.document_vault.api.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.document_vault.api.data.DocumentVault;

public interface DocumentRecordRepository extends JpaRepository<DocumentVault, String> {
}
