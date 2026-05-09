package com.jobscam;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.mongodb.client.*;
import org.bson.Document;

@WebServlet("/login")
public class Login extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username").trim();
        String password = request.getParameter("password").trim();
        String hashedPassword = Integer.toString(password.hashCode());

        MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase db = mongoClient.getDatabase("JobScamDB");
        MongoCollection<Document> users = db.getCollection("users");

        Document user = users.find(new Document("username", username)
                .append("password", hashedPassword)).first();

        if (user != null) {
            HttpSession session = request.getSession();
            session.setAttribute("username", username);

            response.sendRedirect("reports.html");
        } 
        else {
        	response.sendRedirect("login.html?error=Invalid username or password");
        }
        
        System.out.println("Username: " + username);
        System.out.println("Password: " + password);
        System.out.println("User found: " + user);
        mongoClient.close();
    }
}

