package com.medicare.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.medicare.entity.PrescriptionUpload;
import com.medicare.entity.User;

public interface PrescriptionUploadRepository extends JpaRepository<PrescriptionUpload, Long> {
    Optional<PrescriptionUpload> findTopByUserAndStatus(User user, String status);

   
    List<PrescriptionUpload> findByStatus(String status);  // ✅ This must be here

	List<PrescriptionUpload> findByUserAndStatus(User user, String string);

	List<PrescriptionUpload> findByUser(User user);
	List<PrescriptionUpload> findByUserAndUploadedAt(User user, LocalDateTime uploadedAt);
	

	long countByUserAndStatus(User user, String string);


	Object getByUser(User user);





}
