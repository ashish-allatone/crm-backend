package com.crm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.crm.entity.Insurance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InsuranceRepository extends JpaRepository<Insurance, Long> {
	@Query("""
		    SELECT i FROM Insurance i
		    WHERE LOWER(i.insuranceName) LIKE LOWER(CONCAT('%', :search, '%'))
		""")
		Page<Insurance> searchInsurances(@Param("search") String search, Pageable pageable);
}