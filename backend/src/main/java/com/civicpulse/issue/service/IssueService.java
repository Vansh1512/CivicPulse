package com.civicpulse.issue.service;

import com.civicpulse.issue.dto.*;
import com.civicpulse.issue.entity.*;
import com.civicpulse.issue.repository.IssueRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@Service
public class IssueService {
    private static final Set<String> ALLOWED_TYPES=Set.of("image/jpeg","image/png","image/webp");
    private static final long MAX_FILE_SIZE=5L*1024*1024;
    private final IssueRepository repository;
    private final Path uploadPath;
    public IssueService(IssueRepository repository,@Value("${app.storage.upload-dir}") String uploadDir){this.repository=repository;this.uploadPath=Path.of(uploadDir).toAbsolutePath().normalize();}

    @Transactional
    public IssueResponse create(IssueCreateRequest request,List<MultipartFile> photos) {
        if(photos==null || photos.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"At least one photo is required.");
        if(photos.size()>5) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Maximum 5 photos are allowed.");
        for(MultipartFile photo:photos) validatePhoto(photo);
        try { Files.createDirectories(uploadPath); } catch(IOException e){throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Could not prepare photo storage.");}
        long sequence=repository.count()+1; // prototype-friendly reference; replace with a DB sequence allocator for concurrent production traffic
        String issueNumber=String.format("CIV-%d-%06d",java.time.Year.now().getValue(),sequence);
        Issue issue=new Issue(issueNumber,request.category(),request.title().trim(),request.description().trim(),request.address().trim(),request.latitude(),request.longitude());
        List<Path> saved=new ArrayList<>();
        try {
            for(MultipartFile photo:photos){
                String stored=UUID.randomUUID()+extensionFor(photo.getContentType());
                Path destination=uploadPath.resolve(stored).normalize();
                if(!destination.startsWith(uploadPath)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid file path.");
                Files.copy(photo.getInputStream(),destination,StandardCopyOption.REPLACE_EXISTING); saved.add(destination);
                issue.addAttachment(new IssueAttachment(Optional.ofNullable(photo.getOriginalFilename()).orElse("evidence"),stored,photo.getContentType(),photo.getSize()));
            }
            return IssueResponse.from(repository.save(issue));
        }
        catch (IOException ex) {

            // Delete uploaded files if report creation fails
            for (Path path : saved) {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                    // Ignore cleanup failure
                }
            }

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to store issue photo",
                    ex
            );

        } catch (RuntimeException ex) {

            // Cleanup uploaded files
            for (Path path : saved) {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                    // Ignore cleanup failure
                }
            }

            throw ex;
        }


    }
    @Transactional(readOnly=true) public IssueResponse get(Long id){return IssueResponse.from(repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Issue not found.")));}
    @Transactional(readOnly=true) public IssueResponse getByNumber(String number){return IssueResponse.from(repository.findByIssueNumber(number).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Issue not found.")));}
    @Transactional(readOnly=true) public List<IssueResponse> list(){return repository.findAllByOrderByReportedAtDesc().stream().map(IssueResponse::from).toList();}
    @Transactional(readOnly=true) public List<IssueResponse> byCategory(IssueCategory category){return repository.findByCategoryOrderByReportedAtDesc(category).stream().map(IssueResponse::from).toList();}
    private void validatePhoto(MultipartFile file){
        if(file==null||file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Empty photo is not allowed.");
        if(file.getSize()>MAX_FILE_SIZE) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Each photo must be 5 MB or smaller.");
        if(!ALLOWED_TYPES.contains(file.getContentType())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Only JPEG, PNG and WebP images are allowed.");
    }
    private String extensionFor(String type){return switch(type){case "image/jpeg"->".jpg";case "image/png"->".png";case "image/webp"->".webp";default->"";};}
}
