package mits.Student_Portal_Backend;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class Student_Controller {

	private final Student_Service ss;
	
	public Student_Controller(Student_Service ser) {
		this.ss = ser;
	}
	
	@PostMapping("/register")
	public ResponseEntity<?> register(@RequestBody Student user) {
		try {
			// Validate input
			if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
				return ResponseEntity.badRequest().body("Email is required");
			}
			if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
				return ResponseEntity.badRequest().body("Password is required");
			}
			if (user.getName() == null || user.getName().trim().isEmpty()) {
				return ResponseEntity.badRequest().body("Name is required");
			}
			
			// Check if email already exists
			if (ss.emailExists(user.getEmail())) {
				return ResponseEntity.status(HttpStatus.CONFLICT).body("Email already registered");
			}
			
			Student registeredUser = ss.register(user);
			return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Registration failed: " + e.getMessage());
		}
	}
	
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody Student user) {
		try {
			if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
				return ResponseEntity.badRequest().body("Email is required");
			}
			if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
				return ResponseEntity.badRequest().body("Password is required");
			}
			
			Student loggedInUser = ss.login(user.getEmail(), user.getPassword());
			
			if (loggedInUser == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid email or password");
			}
			
			return ResponseEntity.ok(loggedInUser);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Login failed: " + e.getMessage());
		}
	}
	
	//retrieve
	
	@GetMapping("/users")
	public ResponseEntity<List<Student>> getallusers(){
		return ResponseEntity.ok(ss.allusers());
	}
	
	
	//update
	
	@PutMapping("/update/{id}")
	public ResponseEntity<?> updatestu(@PathVariable Long id, @RequestBody Student st) {
		try {
			Student updated = ss.updateStudent(id, st);
			if (updated == null) {
				return ResponseEntity.notFound().build();
			}
			return ResponseEntity.ok(updated);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Update failed: " + e.getMessage());
		}
	}

	//delete
	
	@DeleteMapping("/delete/{id}")
	public ResponseEntity<?> deletestud(@PathVariable Long id) {
		try {
			ss.deletestudent(id);
			return ResponseEntity.ok("Student deleted successfully");
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Delete failed: " + e.getMessage());
		}
	}

}

