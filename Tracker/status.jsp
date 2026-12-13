<%@ page import="java.sql.*, java.util.PriorityQueue, com.tracker.*" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Priority Alert Hub</title>
    <style>
        * { box-sizing: border-box; font-family: 'Segoe UI', Arial, sans-serif; }
        body { margin: 0; padding: 15px; background-color: #f0f2f5; }
        .header-area { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
        h2 { margin: 0; color: #333; font-size: 1.3rem; }
        .btn { padding: 10px 16px; background: #28a745; color: white; text-decoration: none; border-radius: 6px; font-weight: bold; }
        .card { background: white; margin-bottom: 15px; border-radius: 10px; padding: 15px; box-shadow: 0 2px 6px rgba(0,0,0,0.05); border: 1px solid #e0e0e0; }
        .card-row { display: flex; justify-content: space-between; padding: 6px 0; border-bottom: 1px dashed #eee; font-size: 0.95rem; }
        .card-row:last-child { border-bottom: none; }
        .label { font-weight: bold; color: #666; text-transform: uppercase; font-size: 0.8rem; }
        .urgent-alert { border: 2px solid #dc3545; background-color: #fff5f5; }
        .badge-urgent { background: #dc3545; color: white; padding: 2px 6px; border-radius: 4px; font-size: 0.75rem; font-weight: bold; }
    </style>
</head>
<body>
    <div class="header-area">
        <h2>📋 Priority Tracking Screen</h2>
        <a href="index.html" class="btn">+ New Log</a>
    </div>
    
    <% 
    // Synopsis Innovation 1: PriorityQueue data organizing module 
    PriorityQueue<Drive> dashboardQueue = new PriorityQueue<>();

    try {
        Connection con = ConnectionProvider.getConnection();
        Statement stmt = con.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT * FROM applications");
        
        while(rs.next()) {
            Drive item;
            if("Internship".equalsIgnoreCase(rs.getString("drive_type"))) {
                item = new InternshipDrive(rs.getString("student_name"), rs.getString("company_name"), rs.getString("job_role"), rs.getString("deadline_date"));
            } else {
                item = new PlacementDrive(rs.getString("student_name"), rs.getString("company_name"), rs.getString("job_role"), rs.getString("deadline_date"));
            }
            dashboardQueue.add(item); 
        }
        rs.close(); stmt.close(); con.close();
        
        while(!dashboardQueue.isEmpty()) {
            Drive currentDrive = dashboardQueue.poll();
            long daysLeft = currentDrive.getDaysRemaining();
            boolean isUrgent = (daysLeft >= 0 && daysLeft <= 3);
    %>
            <div class="card <%= isUrgent ? "urgent-alert" : "" %>">
                <div class="card-row">
                    <span class="label">Student Name:</span>
                    <span><%= currentDrive.studentName %></span>
                </div>
                <div class="card-row">
                    <span class="label">Drive Category:</span>
                    <span><%= currentDrive.getDriveCategory() %></span>
                </div>
                <div class="card-row">
                    <span class="label">Company / Role:</span>
                    <span><%= currentDrive.company %> - <strong><%= currentDrive.role %></strong></span>
                </div>
                <div class="card-row">
                    <span class="label">Timeline Tracker:</span>
                    <span>
                        <%= daysLeft < 0 ? "Expired Drive" : daysLeft + " Days Remaining" %>
                        <% if(isUrgent) { %> <span class="badge-urgent">URGENT (3 Days left)</span> <% } %>
                    </span>
                </div>
            </div>
    <% 
        }
    } catch(Exception e) { 
        out.println("<p style='color:red;'>Rendering Exception: " + e.getMessage() + "</p>"); 
    } 
    %>
</body>
</html>
