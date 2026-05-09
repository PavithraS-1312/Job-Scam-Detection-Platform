package com.jobscam;

import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;

import org.bson.Document;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/addReport")
public class AddReport extends HttpServlet {

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
	        throws ServletException, IOException {

		String company = request.getParameter("companyName").trim();
		String job = request.getParameter("jobTitle").trim();
		String description = request.getParameter("description").trim();
		String location = request.getParameter("location").trim();
		String email = request.getParameter("contactEmail").trim();
		
		if (company == null || company.trim().isEmpty()) {
			response.sendRedirect("report.html?error=Company name is required");
			return;
		}

		if (job == null || job.trim().isEmpty()) {
			response.sendRedirect("report.html?error=Job title is required");
		    return;
		}

		if (description == null || description.trim().length() < 10) {
			response.sendRedirect("report.html?error=Description must be at least 10 characters");
		    return;
		}

		if (email != null && !email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
			response.sendRedirect("report.html?error=Invalid email format");
		    return;
		}
		
		HttpSession session = request.getSession(false);
		
		if (session == null || session.getAttribute("username") == null) {
		    response.getWriter().println("User not logged in");
		    return;
		}

		String username = (String) session.getAttribute("username");

		if (username == null) {
		    response.getWriter().println("User not logged in");
		    return;
		}
		
		MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
	    MongoDatabase database = mongoClient.getDatabase("JobScamDB");
	    MongoCollection<Document> collection = database.getCollection("scamReports");
	        
	    Document report = new Document("companyName", company)
	                .append("jobTitle", job)
	                .append("description", description)
	                .append("location", location)
	                .append("contactEmail", email)
	                .append("reportedBy", username)              
	                .append("dateReported", new java.util.Date()) 
	                .append("legitVotes", 0)                      
	                .append("scamVotes", 0);                      
	     
	    collection.insertOne(report);
        mongoClient.close();
        response.sendRedirect("reports.html");    
	}
}