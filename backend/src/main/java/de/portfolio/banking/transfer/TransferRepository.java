package de.portfolio.banking.transfer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    List<Transfer> findBySourceIbanOrTargetIbanOrderByBookedAtDescIdDesc(String sourceIban, String targetIban);

    List<Transfer> findAllByOrderByBookedAtDescIdDesc();
}
