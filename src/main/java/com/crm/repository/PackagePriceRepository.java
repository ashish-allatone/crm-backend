package com.crm.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.crm.entity.PackagePrice;

public interface PackagePriceRepository extends JpaRepository<PackagePrice, Long> {

    List<PackagePrice> findByPatientId(Long patientId);
}