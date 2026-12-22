package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.RepairRequestCreateRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestPatchRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestReplaceRequest;
import edu.sst.homerepairservicehub.dto.RepairRequestResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.entity.RepairRequest;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import edu.sst.homerepairservicehub.repository.RepairRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RepairRequestService {

    private final RepairRequestRepository repairRequestRepository;
    private final CustomerProfileRepository customerProfileRepository;

    public RepairRequestService(
            RepairRequestRepository repairRequestRepository,
            CustomerProfileRepository customerProfileRepository) {
        this.repairRequestRepository = repairRequestRepository;
        this.customerProfileRepository = customerProfileRepository;
    }

    @Transactional
    public RepairRequestResponse create(RepairRequestCreateRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String title = ServiceSupport.requireNonBlank(request.getTitle(), "title");
        String description = ServiceSupport.requireNonBlank(request.getDescription(), "description");
        Long ownerId = ServiceSupport.requireNonNullId(request.getOwnerId(), "ownerId");
        CustomerProfile owner = getOwnerOrThrow(ownerId);

        RepairRequest listing = new RepairRequest();
        listing.setTitle(title);
        listing.setDescription(description);
        listing.setCategoryTags(ServiceSupport.normalizeTags(request.getCategoryTags()));
        listing.setOwner(owner);

        RepairRequest saved = repairRequestRepository.save(listing);
        return toResponse(saved);
    }

    public List<RepairRequestResponse> findAll() {
        return repairRequestRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public RepairRequestResponse findById(Long id) {
        return toResponse(getListingOrThrow(id));
    }

    @Transactional
    public RepairRequestResponse replace(Long id, RepairRequestReplaceRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        RepairRequest existing = getListingOrThrow(id);

        String title = ServiceSupport.requireNonBlank(request.getTitle(), "title");
        String description = ServiceSupport.requireNonBlank(request.getDescription(), "description");
        Long ownerId = ServiceSupport.requireNonNullId(request.getOwnerId(), "ownerId");
        CustomerProfile owner = getOwnerOrThrow(ownerId);

        existing.setTitle(title);
        existing.setDescription(description);
        existing.setCategoryTags(ServiceSupport.normalizeTags(request.getCategoryTags()));
        existing.setOwner(owner);

        RepairRequest saved = repairRequestRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional
    public RepairRequestResponse patch(Long id, RepairRequestPatchRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        RepairRequest existing = getListingOrThrow(id);

        if (request.getTitle() != null) {
            existing.setTitle(ServiceSupport.requireNonBlank(request.getTitle(), "title"));
        }
        if (request.getDescription() != null) {
            existing.setDescription(ServiceSupport.requireNonBlank(request.getDescription(), "description"));
        }
        if (request.getCategoryTags() != null) {
            existing.setCategoryTags(ServiceSupport.normalizeTags(request.getCategoryTags()));
        }
        if (request.getOwnerId() != null) {
            existing.setOwner(getOwnerOrThrow(request.getOwnerId()));
        }

        RepairRequest saved = repairRequestRepository.save(existing);
        return toResponse(saved);
    }

    public List<RepairRequestResponse> searchByTag(String tag) {
        String normalizedTag = ServiceSupport.normalizeSearchTag(tag);
        return repairRequestRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<RepairRequestResponse> findByOwnerId(Long ownerId) {
        if (!customerProfileRepository.existsById(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "CustomerProfile owner not found with id: " + ownerId);
        }
        return repairRequestRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private RepairRequest getListingOrThrow(Long id) {
        return repairRequestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "RepairRequest not found with id: " + id));
    }

    private CustomerProfile getOwnerOrThrow(Long ownerId) {
        return customerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "CustomerProfile owner not found with id: " + ownerId));
    }

    private RepairRequestResponse toResponse(RepairRequest listing) {
        return new RepairRequestResponse(
                listing.getId(),
                listing.getTitle(),
                listing.getDescription(),
                new ArrayList<>(listing.getCategoryTags()),
                listing.getOwner().getId()
        );
    }
}
