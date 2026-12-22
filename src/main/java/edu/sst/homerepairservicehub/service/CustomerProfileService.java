package edu.sst.homerepairservicehub.service;

import edu.sst.homerepairservicehub.dto.CustomerProfileCreateRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfilePatchRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileReplaceRequest;
import edu.sst.homerepairservicehub.dto.CustomerProfileResponse;
import edu.sst.homerepairservicehub.entity.CustomerProfile;
import edu.sst.homerepairservicehub.repository.CustomerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CustomerProfileService {

    private final CustomerProfileRepository customerProfileRepository;

    public CustomerProfileService(CustomerProfileRepository customerProfileRepository) {
        this.customerProfileRepository = customerProfileRepository;
    }

    @Transactional
    public CustomerProfileResponse create(CustomerProfileCreateRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        String name = ServiceSupport.requireNonBlank(request.getName(), "name");
        String email = ServiceSupport.requireValidEmail(request.getEmail());
        String description = ServiceSupport.requireNonBlank(request.getDescription(), "description");
        ensureEmailAvailable(email, null);

        CustomerProfile profile = new CustomerProfile();
        profile.setName(name);
        profile.setEmail(email);
        profile.setDescription(description);
        profile.setAreaTags(ServiceSupport.normalizeTags(request.getAreaTags()));

        CustomerProfile saved = customerProfileRepository.save(profile);
        return toResponse(saved);
    }

    public List<CustomerProfileResponse> findAll() {
        return customerProfileRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public CustomerProfileResponse findById(Long id) {
        return toResponse(getProfileOrThrow(id));
    }

    @Transactional
    public CustomerProfileResponse replace(Long id, CustomerProfileReplaceRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        CustomerProfile existing = getProfileOrThrow(id);

        String name = ServiceSupport.requireNonBlank(request.getName(), "name");
        String email = ServiceSupport.requireValidEmail(request.getEmail());
        String description = ServiceSupport.requireNonBlank(request.getDescription(), "description");
        ensureEmailAvailable(email, id);

        existing.setName(name);
        existing.setEmail(email);
        existing.setDescription(description);
        existing.setAreaTags(ServiceSupport.normalizeTags(request.getAreaTags()));

        CustomerProfile saved = customerProfileRepository.save(existing);
        return toResponse(saved);
    }

    @Transactional
    public CustomerProfileResponse patch(Long id, CustomerProfilePatchRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Request body is required");
        }
        CustomerProfile existing = getProfileOrThrow(id);

        if (request.getName() != null) {
            existing.setName(ServiceSupport.requireNonBlank(request.getName(), "name"));
        }
        if (request.getEmail() != null) {
            String email = ServiceSupport.requireValidEmail(request.getEmail());
            ensureEmailAvailable(email, id);
            existing.setEmail(email);
        }
        if (request.getDescription() != null) {
            existing.setDescription(ServiceSupport.requireNonBlank(request.getDescription(), "description"));
        }
        if (request.getAreaTags() != null) {
            existing.setAreaTags(ServiceSupport.normalizeTags(request.getAreaTags()));
        }

        CustomerProfile saved = customerProfileRepository.save(existing);
        return toResponse(saved);
    }

    public List<CustomerProfileResponse> searchByTag(String tag) {
        String normalizedTag = ServiceSupport.normalizeSearchTag(tag);
        return customerProfileRepository.findDistinctByTag(normalizedTag).stream()
                .map(this::toResponse)
                .toList();
    }

    private CustomerProfile getProfileOrThrow(Long id) {
        return customerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "CustomerProfile not found with id: " + id));
    }

    private void ensureEmailAvailable(String email, Long currentProfileId) {
        customerProfileRepository.findByEmailIgnoreCase(email).ifPresent(found -> {
            if (currentProfileId == null || !found.getId().equals(currentProfileId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT, "Email is already in use: " + email);
            }
        });
    }

    private CustomerProfileResponse toResponse(CustomerProfile profile) {
        return new CustomerProfileResponse(
                profile.getId(),
                profile.getName(),
                profile.getEmail(),
                profile.getDescription(),
                new ArrayList<>(profile.getAreaTags())
        );
    }
}
