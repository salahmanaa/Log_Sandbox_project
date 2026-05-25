package webservices;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/logs")
public class LogIngestionAPI {

    public static class LogPayload {
        public String source;
        public java.util.List<String> entries;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response ingestLogs(LogPayload payload) {
        // TODO: Validate Basic Auth (which can also be done via a JAX-RS RequestFilter)
        // TODO: Parse and insert log entries into the database
        
        return Response.status(Response.Status.CREATED)
                .entity("{\"status\":\"success\", \"message\":\"Logs ingested successfully\"}")
                .build();
    }
}
