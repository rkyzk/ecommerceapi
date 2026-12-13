package com.restapi.ecommerce.product.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.restapi.ecommerce.product.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, ProductRepositoryCustom {

	/** Get all products */
	Page<Product> findByDeletedAtIsNull(Pageable pageDetails);

	/** Get products filtered and sorted by given parameters. */
	List<Product> getProducts(Integer pageNumber, Integer pageSize, String sortBy,
			String sortOrder, String categoryId, List<String> keywordList, String colorStr);

	/**
	 * Get products filtered by given parameters
	 * sorted by sales count in the past 30 days.
	 */
	List<Product> getProductsSortBySalesCount(Integer pageNumber, Integer pageSize,
    		String categoryId, List<String> keywords, String colors);

	/** Get the number of products in the result set. */
	Long getTotalElements(String categoryId, List<String> keywordList, String colorStr);

	/** Get products filtered by category only. */
	Page<Product> findByCategoryCategoryIdAndDeletedAtIsNull(Long categoryId, Pageable pageDetails);

	/**
	 * Get product by product name
	 *
	 * @param productName
	 * @return
	 */
	Product findByProductName(String productName);

	/** Get fetured products (not in use) */
	List<Product> findByFeaturedIsTrue();

    /** Update product stock */
	@Modifying
	@Query(value = "UPDATE Products p SET p.stock = :stock WHERE p.id = :id", nativeQuery = true)
	public int updateProductStock(@Param("id") Long id, @Param("stock") Integer stock); 
}