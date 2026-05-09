package com.jobscam;

import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.mongodb.client.*;
import org.bson.Document;

@WebServlet("/profile")
public class Profile extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("username") == null) {
            response.getWriter().println("Not logged in");
            return;
        }

        String username = (String) session.getAttribute("username");

        MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase db = mongoClient.getDatabase("JobScamDB");

        MongoCollection<Document> reports = db.getCollection("scamReports");
        MongoCollection<Document> votes = db.getCollection("votes");

        // 🔹 User reports
        FindIterable<Document> userReports = reports.find(
            new Document("reportedBy", username)
        );

        // 🔹 User votes
        FindIterable<Document> userVotes = votes.find(
            new Document("username", username)
        );

        StringBuilder json = new StringBuilder("{");

        // --- Reports ---
        json.append("\"reports\":[");
        boolean first = true;

        for (Document r : userReports) {
            if (!first) json.append(",");

            json.append("{")
                .append("\"company\":\"").append(r.getString("companyName")).append("\",")
                .append("\"job\":\"").append(r.getString("jobTitle")).append("\"")
                .append("}");

            first = false;
        }

        json.append("],");

        // --- Votes ---
        json.append("\"votes\":[");
        first = true;

        for (Document v : userVotes) {
            if (!first) json.append(",");

            json.append("{")
                .append("\"reportId\":\"").append(v.getString("reportId")).append("\",")
                .append("\"voteType\":\"").append(v.getString("voteType")).append("\"")
                .append("}");

            first = false;
        }

        json.append("]}");

        response.setContentType("application/json");
        response.getWriter().print(json.toString());

        mongoClient.close();
    }
}