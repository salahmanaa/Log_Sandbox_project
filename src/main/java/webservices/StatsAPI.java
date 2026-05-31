package webservices;

import service.AnalysisService;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.Map;

@Path("/")
public class StatsAPI {

    private final AnalysisService analysisService = new AnalysisService();

    @GET
    @Path("/stats")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGlobalStats() {
        Map<String, Object> stats = analysisService.getGlobalStats();
        return Response.ok(stats).build();
    }

    @GET
    @Path("/health")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getHealthStatus() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("database", "CONNECTED");
        return Response.ok(health).build();
    }
}
