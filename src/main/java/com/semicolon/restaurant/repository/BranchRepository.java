package com.semicolon.restaurant.repository;

import com.semicolon.restaurant.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BranchRepository extends JpaRepository<Branch, Long> {
}
