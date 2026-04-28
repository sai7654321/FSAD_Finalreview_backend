package mits.Student_Portal_Backend;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class Student_Service {

	private final Student_Repo sr;
	
	public Student_Service(Student_Repo repo){
		this.sr = repo;
	}
	
	//insert
	//register
	public Student register(Student stu) {
		// Set default role to researcher if not specified
		if (stu.getRole() == null || stu.getRole().trim().isEmpty()) {
			stu.setRole("researcher");
		}
		// Validate role
		if (!stu.getRole().equals("researcher") && !stu.getRole().equals("admin")) {
			stu.setRole("researcher");
		}
		return sr.save(stu);
	}
	
	//login
	public Student login(String email, String password) {
		Student user = sr.findByEmail(email);
		return (user != null && user.getPassword().equals(password)) ? user : null;
	}
	
	// Check if email already exists
	public boolean emailExists(String email) {
		return sr.findByEmail(email) != null;
	}
	
	//retrieve
	public List<Student> allusers(){
		return sr.findAll();
	}
	
	//update
	public Student updateStudent(Long id, Student s) {
		Student existing = sr.findById(id).orElse(null);
		if(existing != null) {
			if (s.getName() != null && !s.getName().trim().isEmpty()) {
				existing.setName(s.getName());
			}
			if (s.getEmail() != null && !s.getEmail().trim().isEmpty()) {
				existing.setEmail(s.getEmail());
			}
			if (s.getPassword() != null && !s.getPassword().trim().isEmpty()) {
				existing.setPassword(s.getPassword());
			}
			if (s.getRole() != null && !s.getRole().trim().isEmpty()) {
				existing.setRole(s.getRole());
			}
			return sr.save(existing);
		}
		return null;
	}
	
	//delete
	public void deletestudent(Long id) {
		sr.deleteById(id);
	}
	
}

