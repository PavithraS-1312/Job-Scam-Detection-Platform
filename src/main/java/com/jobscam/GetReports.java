package com.jobscam;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.mongodb.client.*;
import org.bson.Document;

@WebServlet("/getReports")
public class GetReports extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");

        MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase database = mongoClient.getDatabase("JobScamDB");
        MongoCollection<Document> collection = database.getCollection("scamReports");

        FindIterable<Document> reports = collection.find()
                .sort(new Document("dateReported", -1));

        StringBuilder json = new StringBuilder("[");
        boolean first = true;

        for (Document doc : reports) {

            if (!first) json.append(",");

            String id = doc.getObjectId("_id").toString();
            String company = doc.getString("companyName");
            String job = doc.getString("jobTitle");
            String description = doc.getString("description");
            int scamVotes = doc.getInteger("scamVotes", 0);
            int legitVotes = doc.getInteger("legitVotes", 0);
            String reportedBy = doc.getString("reportedBy") != null ? doc.getString("reportedBy"): "Anonymous";

            Object dateObj = doc.get("dateReported");

            String dateReported = "";

            if (dateObj != null) {
                if (dateObj instanceof java.util.Date) {
                    dateReported = ((java.util.Date) dateObj).toInstant().toString();
                } 
                else {
                    dateReported = "";
                }
            }

            json.append("{")
                .append("\"id\":\"").append(id).append("\",")
                .append("\"company\":\"").append(company).append("\",")
                .append("\"job\":\"").append(job).append("\",")
                .append("\"description\":\"").append(description).append("\",")
                .append("\"scamVotes\":").append(scamVotes).append(",")
                .append("\"legitVotes\":").append(legitVotes).append(",")
                .append("\"reportedBy\":\"").append(reportedBy).append("\",")
                .append("\"dateReported\":\"").append(dateReported).append("\"")
                .append("}");

            first = false;
        }

        json.append("]");
        response.getWriter().print(json.toString());
        mongoClient.close();
    }
}