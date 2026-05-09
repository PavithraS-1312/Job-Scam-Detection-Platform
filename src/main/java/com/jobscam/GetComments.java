package com.jobscam;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.mongodb.client.*;
import org.bson.Document;

@WebServlet("/getComments")
public class GetComments extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String reportId = request.getParameter("reportId");

        MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase db = mongoClient.getDatabase("JobScamDB");

        MongoCollection<Document> comments = db.getCollection("comments");

        FindIterable<Document> docs = comments.find(new Document("reportId", reportId));

        StringBuilder json = new StringBuilder("[");
        boolean first = true;

        for (Document doc : docs) {

        	String date = "";

        	Object dateObj = doc.get("date");

        	if (dateObj != null && dateObj instanceof java.util.Date) {
        	    date = ((java.util.Date) dateObj).toInstant().toString();
        	}

        	json.append("{")
        	    .append("\"user\":\"").append(doc.getString("userName")).append("\",")
        	    .append("\"text\":\"").append(doc.getString("commentText")).append("\",")
        	    .append("\"date\":\"").append(date).append("\"")
        	    .append("}");

            first = false;
        }

        json.append("]");

        response.setContentType("application/json");
        response.getWriter().print(json.toString());

        mongoClient.close();
    }
}