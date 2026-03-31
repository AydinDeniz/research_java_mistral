88
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Path("/search")
public class SearchEndpoint {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/yourdatabase";
    private static final String DB_USER = "yourusername";
    private static final String DB_PASSWORD = "yourpassword";

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response search(@QueryParam("query") String query,
                           @QueryParam("sort") String sort,
                           @QueryParam("filter") String filter,
                           @QueryParam("page") @DefaultValue("1") int page,
                           @QueryParam("size") @DefaultValue("10") int size) {

        List<Item> results = new ArrayList<>();
        String sql = buildQuery(query, sort, filter, page, size);

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Item item = new Item(rs.getInt("id"), rs.getString("name"), rs.getString("description"));
                results.add(item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).build();
        }

        return Response.ok(results).build();
    }

    private String buildQuery(String query, String sort, String filter, int page, int size) {
        StringBuilder sql = new StringBuilder("SELECT * FROM items WHERE 1=1");

        if (query != null && !query.isEmpty()) {
            sql.append(" AND (name LIKE ? OR description LIKE ?)");
        }

        if (filter != null && !filter.isEmpty()) {
            sql.append(" AND ").append(filter);
        }

        if (sort != null && !sort.isEmpty()) {
            sql.append(" ORDER BY ").append(sort);
        }

        sql.append(" LIMIT ? OFFSET ?");

        return sql.toString();
    }
}

class Item {
    private int id;
    private String name;
    private String description;

    public Item(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    // Getters and setters
}