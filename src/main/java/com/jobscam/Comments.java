package com.jobscam;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.mongodb.client.*;
import org.bson.Document;
import org.bson.types.ObjectId;

@WebServlet("/addComment")
public class Comments extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String reportId = request.getParameter("reportId");
        String commentText = request.getParameter("commentText");
        
        HttpSession session = request.getSession(false);
        String userName = (String) session.getAttribute("username");

        if (userName == null) {
            response.getWriter().println("User not logged in");
            return;
        }

        MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase db = mongoClient.getDatabase("JobScamDB");

        MongoCollection<Document> comments = db.getCollection("comments");

        Document comment = new Document("reportId", reportId)
                .append("userName", userName)
                .append("commentText", commentText)
                .append("date", new java.util.Date());

        comments.insertOne(comment);

        mongoClient.close();

        response.getWriter().println("Comment added");
    }
}