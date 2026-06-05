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
        if (payload == null || payload.entries == null || payload.entries.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"status\":\"error\", \"message\":\"Payload or entries cannot be empty\"}")
                    .build();
        }

        try {
            // 1. Create a LogFile record for API Ingestion
            dao.LogFileDAO logFileDAO = new dao.LogFileDAO();
            model.LogFile logFile = new model.LogFile();
            logFile.setFilename(payload.source != null ? payload.source : "api_ingestion_" + System.currentTimeMillis() + ".log");
            logFile.setSize(payload.entries.stream().mapToLong(String::length).sum());
            logFile.setStatus("PARSING");
            logFile.setUploadedBy(0); // API Ingestion (System)
            logFile.setUploadDate(new java.sql.Timestamp(System.currentTimeMillis()));
            logFile.setSourceId(0);

            boolean fileCreated = logFileDAO.create(logFile);
            if (!fileCreated) {
                throw new Exception("Unable to create log file record.");
            }

            // 2. Detect format based on the first line
            String firstLine = payload.entries.get(0);
            service.LogParserService parserService = new service.LogParserService();
            String format = parserService.detectFormat(firstLine);

            // 3. Parse entries using ByteArrayInputStream
            String content = String.join("\n", payload.entries);
            java.io.ByteArrayInputStream bis = new java.io.ByteArrayInputStream(content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            java.util.List<model.LogEntry> logEntries = parserService.parse(bis, format);

            // 4. Associate and batch insert
            for (model.LogEntry entry : logEntries) {
                entry.setFileId(logFile.getId());
            }

            dao.LogEntryDAO logEntryDAO = new dao.LogEntryDAO();
            boolean success = logEntryDAO.createBatch(logEntries);

            if (success) {
                logFileDAO.updateStatus(logFile.getId(), "DONE");
                return Response.status(Response.Status.CREATED)
                        .entity("{\"status\":\"success\", \"message\":\"Logs ingested successfully\", \"count\":" + logEntries.size() + "}")
                        .build();
            } else {
                logFileDAO.updateStatus(logFile.getId(), "FAILED");
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("{\"status\":\"error\", \"message\":\"Failed to save logs to the database\"}")
                        .build();
            }
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"status\":\"error\", \"message\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }
}
