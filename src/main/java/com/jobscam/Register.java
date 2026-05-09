package com.jobscam;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.mongodb.client.*;
import org.bson.Document;

@WebServlet("/register")
public class Register extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String hashedPassword = Integer.toString(password.hashCode());
        String email=request.getParameter("email");
        
        MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase db = mongoClient.getDatabase("JobScamDB");

        MongoCollection<Document> users = db.getCollection("users");
        
        Document existingUser = users.find(new Document("username", username)).first();

        if (existingUser != null) {
            response.sendRedirect("register.html?error=Username already exists");
            mongoClient.close();
            return;
        }
        
        Document newUser = new Document("username", username)
                .append("password", hashedPassword)
                .append("email", email)
                .append("joinedDate", new java.util.Date());

        users.insertOne(newUser);

        mongoClient.close();

        response.getWriter().println("Registration successful");
        
        response.sendRedirect("reports.html");
    }
}