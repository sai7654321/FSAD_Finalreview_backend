package mits.Student_Portal_Backend;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class ProjectController {

    private final ProjectService projectService;
    private final FileStorageService fileStorageService;

    public ProjectController(ProjectService projectService, FileStorageService fileStorageService) {
        this.projectService = projectService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/projects")
    public ResponseEntity<List<Project>> getAllProjects() {
        try {
            return ResponseEntity.ok(projectService.getAllProjects());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/projects/{id}")
    public ResponseEntity<Optional<Project>> getProjectById(@PathVariable Long id) {
        try {
            Optional<Project> project = projectService.getProjectById(id);
            if (!project.isPresent()) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(project);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/projects")
    public ResponseEntity<?> createProject(@RequestBody Project project, @RequestParam Long adminId) {
        try {
            if (project.getName() == null || project.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Project name is required");
            }
            if (adminId == null) {
                return ResponseEntity.badRequest().body("Admin ID is required");
            }
            
            Project createdProject = projectService.createProject(project, adminId);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdProject);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to create project");
        }
    }

    @PutMapping("/projects/{id}")
    public ResponseEntity<?> updateProject(@PathVariable Long id, @RequestBody Project project) {
        try {
            Project updated = projectService.updateProject(id, project);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to update project");
        }
    }

    @DeleteMapping("/projects/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable Long id) {
        try {
            projectService.deleteProject(id);
            return ResponseEntity.ok("Project deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete project");
        }
    }

    @PostMapping("/projects/{projectId}/join")
    public ResponseEntity<?> joinProject(@PathVariable Long projectId, @RequestParam Long studentId) {
        try {
            projectService.joinProject(projectId, studentId);
            return ResponseEntity.ok("Successfully joined project");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to join project");
        }
    }

    @PostMapping("/projects/{projectId}/documents")
    public ResponseEntity<?> uploadDocument(@PathVariable Long projectId,
                                          @RequestParam("file") MultipartFile file,
                                          @RequestParam("uploader") String uploader) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("File is required");
            }

            // Store the file
            String filePath = fileStorageService.storeFile(file, projectId);

            // Create document record
            Document document = new Document();
            document.setName(file.getOriginalFilename());
            document.setUploader(uploader);
            document.setFilePath(filePath);
            document.setFileSize(file.getSize());
            document.setFileType(file.getContentType());
            document.setUploadDate(java.time.LocalDate.now());

            Document created = projectService.addDocument(projectId, document);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to upload file");
        }
    }

    @DeleteMapping("/projects/{projectId}/documents/{documentId}")
    public ResponseEntity<?> deleteDocument(@PathVariable Long projectId, @PathVariable Long documentId) {
        try {
            projectService.deleteDocument(projectId, documentId);
            return ResponseEntity.ok("Document deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete document");
        }
    }

    @PostMapping("/projects/{projectId}/milestones")
    public ResponseEntity<?> addMilestone(@PathVariable Long projectId, @RequestBody Milestone milestone) {
        try {
            if (milestone.getTitle() == null || milestone.getTitle().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Milestone title is required");
            }
            Milestone created = projectService.addMilestone(projectId, milestone);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to add milestone");
        }
    }

    @PutMapping("/projects/{projectId}/milestones/{milestoneId}")
    public ResponseEntity<?> updateMilestoneStatus(@PathVariable Long projectId, @PathVariable Long milestoneId, 
                                       @RequestParam boolean completed) {
        try {
            projectService.updateMilestoneStatus(projectId, milestoneId, completed);
            return ResponseEntity.ok("Milestone updated successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to update milestone");
        }
    }

    @PostMapping("/projects/{projectId}/messages")
    public ResponseEntity<?> addMessage(@PathVariable Long projectId, @RequestBody Message message) {
        try {
            if (message.getText() == null || message.getText().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Message text is required");
            }
            Message created = projectService.addMessage(projectId, message);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to add message");
        }
    }

    @DeleteMapping("/projects/{projectId}/members")
    public ResponseEntity<?> removeMember(@PathVariable Long projectId, @RequestParam String memberEmail) {
        try {
            projectService.removeMember(projectId, memberEmail);
            return ResponseEntity.ok("Member removed successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to remove member");
        }
    }
}
