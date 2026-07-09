package com.sfb.oblong.repository;

import com.sfb.oblong.model.transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface transactionRepo extends JpaRepository<transaction, Long>, JpaSpecificationExecutor<transaction> {
}
