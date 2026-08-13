package com.semicolon.restaurant.service;

import com.semicolon.restaurant.dto.BranchDtos.BranchRequest;
import com.semicolon.restaurant.dto.BranchDtos.BranchResponse;
import com.semicolon.restaurant.entity.Branch;
import com.semicolon.restaurant.entity.BranchStatus;
import com.semicolon.restaurant.exception.ResourceNotFoundException;
import com.semicolon.restaurant.repository.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;

    @Transactional
    public BranchResponse create(BranchRequest request) {
        Branch branch = Branch.builder()
                .name(request.getName())
                .address(request.getAddress())
                .phone(request.getPhone())
                .status(request.getStatus() != null ? request.getStatus() : BranchStatus.ACTIVE)
                .build();
        return toResponse(branchRepository.save(branch));
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> findAll() {
        return branchRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BranchResponse findById(Long id) {
        return toResponse(getBranchOrThrow(id));
    }

    @Transactional
    public BranchResponse update(Long id, BranchRequest request) {
        Branch branch = getBranchOrThrow(id);
        branch.setName(request.getName());
        branch.setAddress(request.getAddress());
        branch.setPhone(request.getPhone());
        if (request.getStatus() != null) {
            branch.setStatus(request.getStatus());
        }
        return toResponse(branchRepository.save(branch));
    }

    @Transactional
    public void delete(Long id) {
        Branch branch = getBranchOrThrow(id);
        branchRepository.delete(branch);
    }

    @Transactional
    public BranchResponse setStatus(Long id, BranchStatus status) {
        Branch branch = getBranchOrThrow(id);
        branch.setStatus(status);
        return toResponse(branchRepository.save(branch));
    }

    public Branch getBranchOrThrow(Long id) {
        return branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found with id: " + id));
    }

    private BranchResponse toResponse(Branch branch) {
        return BranchResponse.builder()
                .id(branch.getId())
                .name(branch.getName())
                .address(branch.getAddress())
                .phone(branch.getPhone())
                .status(branch.getStatus())
                .createdAt(branch.getCreatedAt())
                .build();
    }
}
