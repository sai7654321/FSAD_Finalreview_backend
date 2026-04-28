package mits.Student_Portal_Backend;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectMemberRepo extends JpaRepository<ProjectMember, Long> {
}