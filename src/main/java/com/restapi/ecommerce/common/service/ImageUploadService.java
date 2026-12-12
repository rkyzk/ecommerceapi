package com.restapi.ecommerce.common.service;

import org.springframework.web.multipart.MultipartFile;

/** image upload service */
public interface ImageUploadService {
	public void uploadImage(String folder, MultipartFile multipartFile);
}
