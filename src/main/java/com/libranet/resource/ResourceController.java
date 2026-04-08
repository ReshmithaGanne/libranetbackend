package com.libranet.resource;

import org.springframework.http.ResponseEntity;
import com.libranet.auth.User;
import com.libranet.auth.UserActivity;
import com.libranet.auth.UserActivityRepository;
import com.libranet.exception.ResourceNotFoundException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resources")
public class ResourceController {

    private final ResourceService resourceService;
    private final ResourceRepository resourceRepository;
    private final UserActivityRepository userActivityRepository;

    public ResourceController(ResourceService resourceService, 
                              ResourceRepository resourceRepository,
                              UserActivityRepository userActivityRepository) {
        this.resourceService = resourceService;
        this.resourceRepository = resourceRepository;
        this.userActivityRepository = userActivityRepository;
    }

    @GetMapping
    public ResponseEntity<Page<Resource>> getAllResources(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(resourceService.searchResources(search, categoryId, PageRequest.of(page, size), user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> getResourceById(@PathVariable Long id, @AuthenticationPrincipal User user) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

        // Log VIEW activity
        if (user != null) {
            userActivityRepository.save(new UserActivity(user, resource, UserActivity.ActivityType.VIEW));
        }

        return ResponseEntity.ok(resource);
    }
}
