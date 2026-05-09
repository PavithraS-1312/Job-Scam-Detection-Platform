package com.jobscam;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.mongodb.client.*;
import org.bson.Document;
import org.bson.types.ObjectId;

@WebServlet("/vote")
public class Vote extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String reportId = request.getParameter("reportId");
        String voteType = request.getParameter("voteType");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("username") == null) {
            response.getWriter().println("User not logged in");
            return;
        }

        String username = (String) session.getAttribute("username");

        
        MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
        MongoDatabase db = mongoClient.getDatabase("JobScamDB");
        MongoCollection<Document> reports = db.getCollection("scamReports");
        MongoCollection<Document> votes = db.getCollection("votes");

        ObjectId objId = new ObjectId(reportId);
        
        Document existingVote = votes.find(
                new Document("reportId", reportId)
                        .append("username", username)
        ).first();

        if (existingVote != null) {

            String oldVote = existingVote.getString("voteType");

            // if same vote → do nothing
            if (oldVote.equals(voteType)) {
                response.getWriter().println("Vote already same");
                mongoClient.close();
                return;
            }

            // 🔽 decrease old vote
            if ("legit".equals(oldVote)) {
                reports.updateOne(
                    new Document("_id", objId),
                    new Document("$inc", new Document("legitVotes", -1))
                );
            } 
            else if ("scam".equals(oldVote)) {
                reports.updateOne(
                    new Document("_id", objId),
                    new Document("$inc", new Document("scamVotes", -1))
                );
            }

            // 🔼 increase new vote
            if ("legit".equals(voteType)) {
                reports.updateOne(
                    new Document("_id", objId),
                    new Document("$inc", new Document("legitVotes", 1))
                );
            } 
            else if ("scam".equals(voteType)) {
                reports.updateOne(
                    new Document("_id", objId),
                    new Document("$inc", new Document("scamVotes", 1))
                );
            }

            // update vote document
            votes.updateOne(
                new Document("reportId", reportId)
                    .append("username", username),
                new Document("$set", new Document("voteType", voteType))
            );

            mongoClient.close();
            return;
        }

        Document voteDoc = new Document("reportId", reportId)
                    .append("username", username)
                    .append("voteType", voteType)
                    .append("voteDate", new java.util.Date());

        votes.insertOne(voteDoc);

        mongoClient.close();
    }
}