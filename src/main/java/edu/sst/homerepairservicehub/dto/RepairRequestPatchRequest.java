package edu.sst.homerepairservicehub.dto;

import java.util.List;

/**
 * Request DTO for partial update (PATCH) of an existing {@code RepairRequest}.
 * Only supplied (non-null) fields are updated. An explicit {@code null} or omitted
 * field leaves the existing stored value unchanged.
 */
public class RepairRequestPatchRequest {

    private String title;
    private String description;
    private List<String> categoryTags;
    private Long ownerId;

    public RepairRequestPatchRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getCategoryTags() {
        return categoryTags;
    }

    public void setCategoryTags(List<String> categoryTags) {
        this.categoryTags = categoryTags;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }
}
