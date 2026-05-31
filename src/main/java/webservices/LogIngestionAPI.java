package webservices;

import dao.LogEntryDAO;
import entity.LogEntry;
import service.LogParserService;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Path("/logs")
public class LogIngestionAPI {

    private final LogParserService parserService = new LogParserService();
    private final LogEntryDAO logEntryDAO = new LogEntryDAO();

    public static class LogPayload {
        public String source;
        public List<String> entries;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response ingestLogs(LogPayload payload) {
        if (payload == null || payload.entries == null || payload.entries.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"status\":\"error\",\"message\":\"No log entries provided\"}")
                    .build();
        }

        try {
            String content = payload.entries.stream().collect(Collectors.joining("\n"));
            List<LogEntry> entries = parserService.parse(
                    new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)), "log4j");

            String source = payload.source != null ? payload.source : "api";
            for (LogEntry entry : entries) {
                entry.setSource(source);
            }
            logEntryDAO.saveBatch(entries);

            Map<String, Object> result = new HashMap<>();
            result.put("status", "success");
            result.put("ingested", entries.size());
            return Response.status(Response.Status.CREATED).entity(result).build();
        } catch (Exception e) {
            return Response.serverError()
                    .entity("{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }
}
