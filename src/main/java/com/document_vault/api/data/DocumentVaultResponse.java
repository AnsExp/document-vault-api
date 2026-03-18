package com.document_vault.api.data;

public record DocumentVaultResponse(
	String id,
	long filesize,
	String filepath,
	String filename,
	String url
) {
}
