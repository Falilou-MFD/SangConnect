package com.sangconnect.repository;

import com.sangconnect.entity.Donor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DonorRepository extends JpaRepository<Donor, Long> {
    Optional<Donor> findByDonorNumber(String donorNumber);
    Optional<Donor> findByDonorNumberAndUnverifiedTrue(String donorNumber);
    boolean existsByEmail(String email);
    List<Donor> findByAlertOptInTrueAndEmailIsNotNull();
    List<Donor> findAllByOrderByNameAsc();
    List<Donor> findAllByOrderByIdAsc();
}
