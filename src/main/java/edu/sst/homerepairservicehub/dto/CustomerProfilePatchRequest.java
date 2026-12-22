package edu.sst.homerepairservicehub.dto;

import java.util.List;

/**
 * Request DTO for partial update (PATCH) of an existing {@code CustomerProfile}.
 * Only supplied (non-null) fields are updated. An explicit {@code null} or omitted
 * field leaves the existing stored value unchanged.
 */
public class CustomerProfilePatchRequest {

    private String name;
    private String email;
    private String description;
    private List<String> areaTags;

    public CustomerProfilePatchRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getAreaTags() {
        return areaTags;
    }

    public void setAreaTags(List<String> areaTags) {
        this.areaTags = areaTags;
    }
}
