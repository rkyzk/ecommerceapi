package com.restapi.ecommerce.review.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.restapi.ecommerce.review.entity.Review;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long>{

	public Page<Review> findByPublicizeFlgIsTrueOrderByCreatedAtDesc(Pageable pageDetails);
}
