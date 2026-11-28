package com.example.demo.service;

import com.example.demo.repository.FeedbackRepository;
import com.example.demo.repository.InstructorRepository;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.example.demo.model.Course;
import com.example.demo.model.Feedback;
import com.example.demo.model.Instructor;
import com.example.demo.repository.CourseRepository;


import io.jsonwebtoken.Jwts;

@Service
public class CourseService {
	private final FeedbackRepository feedbackRepository;

	@Autowired
	JWTService Jwts;
	
	@Autowired
	CourseRepository repo;
<<<<<<< HEAD
	//CourseRepository repo;
	@Autowired
    FeedbackRepository fr;
	@Autowired
	InstructorRepository ir;

	CourseService(FeedbackRepository feedbackRepository) {
		this.feedbackRepository = feedbackRepository;
	}
=======
>>>>>>> 59e64086377b755603dc7c58669024e87aa1075b
	
		/**
	 * Creates a course after validating the JWT and checking that the
	 * authenticated user has the admin role.
	 */
	public Object addCourse(Course course, String token) {
		Map<String, String> response = new HashMap<>();
		try {
			Map<String, String> parsedJWT = Jwts.validateJWT(token);
			String role = parsedJWT.get("role");
			if (!role.equals("2")) {

                response.put("code", "403");
                response.put("message", "Access denied. Admin only.");

                return response;
            }
			repo.save(course);
			//repo.save(course);
			response.put("message", "Course created successfully by MS2.1");
		}

		catch (Exception e) {
			response.put("code", "501");
			response.put("message", e.getMessage());
		}
		return response;
	}
		/**
	 * Validates the supplied token, retrieves the course by ID,
	 * and removes it from the repository.
	 */
	public Object deleteCourse(int id, String token) {
		Map<String, String> response = new HashMap<>();
		try {
			Map<String, String> parsedJWT = Jwts.validateJWT(token);
			Course course =repo.findById(id).get();
			repo.deleteById(id);
			response.put("code", "200");
			response.put("message", "Course deleted successfully");
		}

		catch (Exception e) {
			response.put("code", "501");
			response.put("message", e.getMessage());
		}
		return response;
	}
	/**
	 * Updates the existing course details using the incoming course data.
	 * Only users with the admin role are allowed to perform this operation.
	 */
	public Object updateCourse(int id,Course incourse , String token) {
		Map<String, String> response = new HashMap<>();
		try {
			Map<String, String> parsedJWT = Jwts.validateJWT(token);
			String role = parsedJWT.get("role");

            if (!role.equals("2")) {

                response.put("code", "403");
                response.put("message", "Access denied. Admin only.");

                return response;
            }
			Course course=repo.findById(id).get();
			course.setName(incourse.getName());
			course.setInstructor(incourse.getInstructor());
			course.setInstructorid(incourse.getInstructorid());
			course.setCoursecode(incourse.getCoursecode().toString());
			repo.save(course);
			response.put("message", "Course updated successfully");
		}

		catch (Exception e) {
			response.put("code", "501");
			response.put("message", e.getMessage());
		}
		return response;
	}
	/**
	 * Retrieves a single course by ID after validating the request token.
	 */
	public Object getCourse(int id, String token) {
		Map<String, Object> response = new HashMap<>();
		try {
			Map<String, String> parsedJWT = Jwts.validateJWT(token);
			Course course=repo.findById(id).get();
			if(course==null) {
				response.put("code", "404");
				response.put("message","course not found");
				return response;
			}
			response.put("code",200);
			response.put("task",course);
			return response;
		}

		catch (Exception e) {
			response.put("code", "501");
			response.put("message", e.getMessage());
		}
		return response;
	}
	
	public Object getAllCourses(int page, int size, String token) {
		Map<String, Object> response = new HashMap<>();
		try {
			Map<String, String> parsedJWT = Jwts.validateJWT(token);
			Pageable pageable = PageRequest.of(page - 1, size);
			Page<Course> courses = repo.findAll(pageable);
			response.put("code", 200);
			response.put("page", page);
			response.put("size", size);
			response.put("totalpages", courses.getTotalPages());
			response.put("tasks", courses.getContent());
			return response;
		} catch (Exception e) {
			response.put("code", 500);
			response.put("message", e.getMessage());
			return response;
		}
	}
	
	public Object addFeedback(String feedback, String token) {

	    Map<String, String> response = new HashMap<>();
	    
	    try {

	        Map<String, String> parsedJWT = Jwts.validateJWT(token);

	        String role = parsedJWT.get("role");
	        String studentId = parsedJWT.get("id");

	        if (!role.equals("1")) {

	            response.put("code", "403");
	            response.put("message", "Access denied. Students only.");

	            return response;
	        }

	        Feedback fb = new Feedback();

	        fb.setStudentId(studentId);
	        fb.setFeedback(feedback);
	     
	        fr.save(fb);
	        response.put("code", "200");
	        response.put("message", "Feedback submitted successfully.");
	        return response;

	    }

	    catch (Exception e) {

	        response.put("code", "501");
	        response.put("message", e.getMessage());

	    }

	    return response;
	}
	
	public Object getStudentFeedback(String token) {

	    Map<String, Object> response = new HashMap<>();

	    try {

	        Map<String, String> parsedJWT = Jwts.validateJWT(token);

	        String role = parsedJWT.get("role");
	        String studentId = parsedJWT.get("id");

	        if (!"2".equals(role)) {
	            response.put("code", "403");
	            response.put("message", "unauthorized Access");
	            return response;
	        }

	        return fr.findAll();

	    } catch (Exception e) {

	        response.put("code", "501");
	        response.put("message", e.getMessage());

	    }

	    return response;
	}
	
	public Object addInstructor(Instructor instructor, String token) {

	    Map<String, String> response = new HashMap<>();

	    try {

	        Map<String, String> parsedJWT = Jwts.validateJWT(token);

	        String role = parsedJWT.get("role");

	        if (!"2".equals(role)) {

	            response.put("code", "403");
	            response.put("message", "Access denied. Admins only.");

	            return response;
	        }

	        ir.save(instructor);

	        response.put("code", "200");
	        response.put("message", "Instructor added successfully.");

	        return response;

	    } catch (Exception e) {

	        response.put("code", "501");
	        response.put("message", e.getMessage());

	    }

	    return response;
	}
	
	public Object getAllInstructors(String token) {

	    Map<String, Object> response = new HashMap<>();

	    try {

	        Map<String, String> parsedJWT = Jwts.validateJWT(token);

	        String role = parsedJWT.get("role");

	        if (!"2".equals(role)) {

	            response.put("code", "403");
	            response.put("message", "Access denied. Admins only.");

	            return response;
	        }

	        return ir.findAll();

	    } catch (Exception e) {

	        response.put("code", "501");
	        response.put("message", e.getMessage());

	    }

	    return response;
	}
	
	public Object deleteInstructor(int id, String token) {

	    Map<String, String> response = new HashMap<>();

	    try {

	        Map<String, String> parsedJWT = Jwts.validateJWT(token);

	        String role = parsedJWT.get("role");

	        if (!"2".equals(role)) {

	            response.put("code", "403");
	            response.put("message", "Access denied. Admins only.");

	            return response;
	        }

	        if (!ir.existsById(id)) {

	            response.put("code", "404");
	            response.put("message", "Instructor not found.");

	            return response;
	        }

	        ir.deleteById(id);

	        response.put("code", "200");
	        response.put("message", "Instructor deleted successfully.");

	        return response;

	    } catch (Exception e) {

	        response.put("code", "501");
	        response.put("message", e.getMessage());

	    }

	    return response;
	}
	
	
	

}
