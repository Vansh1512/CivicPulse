
package com.civicpulse.issue.controller;

import com.civicpulse.issue.dto.*;
import com.civicpulse.issue.entity.*;
import com.civicpulse.issue.service.IssueService;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import jakarta.validation.ConstraintViolation;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/issues")
public class IssueController {

    private final IssueService service;
    private final ObjectMapper objectMapper;
    private final Validator validator;

    public IssueController(
            IssueService service,
            ObjectMapper objectMapper,
            Validator validator) {
        this.service = service;
        this.objectMapper = objectMapper;
        this.validator = validator;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<IssueResponse> create(
            @RequestPart("issue") String issueJson,
            @RequestPart("photos") List<MultipartFile> photos) {

        try {
            IssueCreateRequest request =
                    objectMapper.readValue(issueJson, IssueCreateRequest.class);

            Set<ConstraintViolation<IssueCreateRequest>> errors =
                    validator.validate(request);

            if (!errors.isEmpty()) {
                String message = errors.stream()
                        .map(ConstraintViolation::getMessage)
                        .reduce((a, b) -> a + "; " + b)
                        .orElse("Invalid issue details");

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, message);
            }

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(service.create(request, photos));

        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid issue JSON: " + ex.getMessage());
        }
    }

    @GetMapping
    public List<IssueResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public IssueResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/number/{number}")
    public IssueResponse getByNumber(@PathVariable String number) {
        return service.getByNumber(number);
    }

    @GetMapping("/category/{category}")
    public List<IssueResponse> byCategory(
            @PathVariable IssueCategory category) {
        return service.byCategory(category);
    }
}
