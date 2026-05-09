package com.jobscam;

import java.io.IOException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/getUser")
public class GetUser extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session != null && session.getAttribute("username") != null) {
            response.getWriter().write((String) session.getAttribute("username"));
        } else {
            response.getWriter().write("null");
        }
    }
}
