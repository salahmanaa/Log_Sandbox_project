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
        // TODO: Query and structure stats for JSON response
        Map<String, Object> dummyStats = new HashMap<>();
        dummyStats.put("total_errors_by_level", new HashMap<String, Integer>());
        dummyStats.put("errors_per_hour", new HashMap<String, Integer>());
        dummyStats.put("top_anomalies", new java.util.ArrayList<>());
        
        return Response.ok(dummyStats).build();
    }

    @GET
    @Path("/health")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getHealthStatus() {
        // TODO: Perform database connection test
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("database", "CONNECTED");
        
        return Response.ok(health).build();
    }
}
