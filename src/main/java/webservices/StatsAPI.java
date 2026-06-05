package webservices;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Path("/")
public class StatsAPI {

    @GET
    @Path("/stats")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGlobalStats() {
        service.AnalysisService service = new service.AnalysisService();
        Map<String, Object> stats = service.getGlobalStats();
        return Response.ok(stats).build();
    }

    @GET
    @Path("/health")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getHealthStatus() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        
        try (java.sql.Connection conn = util.DBConnection.getConnection()) {
            if (conn.isValid(2)) {
                health.put("database", "CONNECTED");
            } else {
                health.put("database", "DISCONNECTED");
            }
        } catch (Exception e) {
            health.put("database", "ERROR: " + e.getMessage());
        }
        
        return Response.ok(health).build();
    }
}
