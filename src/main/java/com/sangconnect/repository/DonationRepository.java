package com.sangconnect.repository;

import com.sangconnect.entity.Donation;
import com.sangconnect.entity.Donor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DonationRepository extends JpaRepository<Donation, Long> {
    List<Donation> findByDonorOrderByDonationDateDesc(Donor donor);
}
