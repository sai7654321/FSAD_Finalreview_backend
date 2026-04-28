package mits.Student_Portal_Backend;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class ProjectService {

    private final ProjectRepo projectRepo;
    private final ProjectMemberRepo projectMemberRepo;
    private final DocumentRepo documentRepo;
    private final MilestoneRepo milestoneRepo;
    private final MessageRepo messageRepo;
    private final Student_Repo studentRepo;

    public ProjectService(ProjectRepo projectRepo, ProjectMemberRepo projectMemberRepo,
                          DocumentRepo documentRepo, MilestoneRepo milestoneRepo,
                          MessageRepo messageRepo, Student_Repo studentRepo) {
        this.projectRepo = projectRepo;
        this.projectMemberRepo = projectMemberRepo;
        this.documentRepo = documentRepo;
        this.milestoneRepo = milestoneRepo;
        this.messageRepo = messageRepo;
        this.studentRepo = studentRepo;
    }

    public List<Project> getAllProjects() {
        return projectRepo.findAll();
    }

    public Optional<Project> getProjectById(Long id) {
        return projectRepo.findById(id);
    }

    public Project createProject(Project project, Long adminId) {
        // Validate creator/admin exists
        Student creator = studentRepo.findById(adminId)
            .orElseThrow(() -> new RuntimeException("User with ID " + adminId + " not found"));
        
        // Allow both admins and researchers to create projects
        // The current user becomes the admin of the new project
        if (project.getName() == null || project.getName().trim().isEmpty()) {
            throw new RuntimeException("Project name cannot be empty");
        }
        
        project.setAdmin(creator);
        
        // Set default status if not provided
        if (project.getStatus() == null || project.getStatus().trim().isEmpty()) {
            project.setStatus("Planning");
        }
        
        return projectRepo.save(project);
    }

    public Project updateProject(Long id, Project projectDetails) {
        Project project = projectRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Project with ID " + id + " not found"));
        
        if (projectDetails.getName() != null && !projectDetails.getName().trim().isEmpty()) {
            project.setName(projectDetails.getName());
        }
        if (projectDetails.getDescription() != null && !projectDetails.getDescription().trim().isEmpty()) {
            project.setDescription(projectDetails.getDescription());
        }
        if (projectDetails.getStatus() != null && !projectDetails.getStatus().trim().isEmpty()) {
            project.setStatus(projectDetails.getStatus());
        }
        
        return projectRepo.save(project);
    }

    public void deleteProject(Long id) {
        projectRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Project with ID " + id + " not found"));
        projectRepo.deleteById(id);
    }

    public void joinProject(Long projectId, Long studentId) {
        Project project = projectRepo.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project with ID " + projectId + " not found"));
        Student student = studentRepo.findById(studentId)
            .orElseThrow(() -> new RuntimeException("Student with ID " + studentId + " not found"));
        
        // Check if student is already a member
        boolean alreadyMember = projectMemberRepo.findAll().stream()
            .anyMatch(pm -> pm.getProject().getId().equals(projectId) && pm.getMember().getId().equals(studentId));
        
        if (alreadyMember) {
            throw new RuntimeException("Student is already a member of this project");
        }
        
        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setMember(student);
        projectMemberRepo.save(member);
    }

    public Document addDocument(Long projectId, Document document) {
        Project project = projectRepo.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project with ID " + projectId + " not found"));
        
        document.setProject(project);
        
        // Set upload date if not provided
        if (document.getUploadDate() == null) {
            document.setUploadDate(java.time.LocalDate.now());
        }
        
        return documentRepo.save(document);
    }

    public Milestone addMilestone(Long projectId, Milestone milestone) {
        Project project = projectRepo.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project with ID " + projectId + " not found"));
        
        milestone.setProject(project);
        
        // Set default completion status if not provided
        if (!milestone.isCompleted()) {
            milestone.setCompleted(false);
        }
        
        return milestoneRepo.save(milestone);
    }

    public Message addMessage(Long projectId, Message message) {
        Project project = projectRepo.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project with ID " + projectId + " not found"));
        
        message.setProject(project);
        
        // Set timestamp if not provided
        if (message.getTime() == null) {
            message.setTime(java.time.LocalDateTime.now());
        }
        
        return messageRepo.save(message);
    }

    public void updateMilestoneStatus(Long projectId, Long milestoneId, boolean completed) {
        Milestone milestone = milestoneRepo.findById(milestoneId)
            .orElseThrow(() -> new RuntimeException("Milestone with ID " + milestoneId + " not found"));
        
        // Verify milestone belongs to the project
        if (!milestone.getProject().getId().equals(projectId)) {
            throw new RuntimeException("Milestone does not belong to the specified project");
        }
        
        milestone.setCompleted(completed);
        milestoneRepo.save(milestone);
    }

    public void deleteDocument(Long projectId, Long documentId) {
        Document document = documentRepo.findById(documentId)
            .orElseThrow(() -> new RuntimeException("Document with ID " + documentId + " not found"));
        
        // Verify document belongs to the project
        if (!document.getProject().getId().equals(projectId)) {
            throw new RuntimeException("Document does not belong to the specified project");
        }
        
        documentRepo.deleteById(documentId);
    }

    public Optional<Document> getDocumentById(Long documentId) {
        return documentRepo.findById(documentId);
    }
    public void removeMember(Long projectId, String memberEmail) {
        projectRepo.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Project with ID " + projectId + " not found"));
        
        Student member = studentRepo.findByEmail(memberEmail);
        if (member == null) {
            throw new RuntimeException("User with email " + memberEmail + " not found");
        }
        
        // Find and delete the ProjectMember relationship
        List<ProjectMember> members = projectMemberRepo.findAll();
        members.stream()
            .filter(pm -> pm.getProject().getId().equals(projectId) && pm.getMember().getId().equals(member.getId()))
            .forEach(pm -> projectMemberRepo.deleteById(pm.getId()));
    }
}
