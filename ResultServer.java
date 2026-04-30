import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;

public class ResultServer

{

	static String url="jdbc:mysql://localhost:3306/resultdb";
	static String user="root";
	static String password="root123";

	static Map<String,String> cache = new ConcurrentHashMap<>();
	
	public static void main(String[] args) throws Exception
	{

		HttpServer server = HttpServer.create(new InetSocketAddress(9090),0);
	
		server.createContext("/result", new ResultHandler());

		server.setExecutor(Executors.newFixedThreadPool(20));
	
		server.start();

		System.out.println("Server Started at port 9090");

	}

	static String getResultFromDB(String roll)

	{

		try{

		Connection con = DriverManager.getConnection(url,user,password);

		String sql="SELECT * FROM results WHERE roll=?";

		PreparedStatement ps = con.prepareStatement(sql);

		ps.setString(1,roll);

		ResultSet rs = ps.executeQuery();

		if(rs.next()){

			/* String data=
			rs.getString("name")+" "+
			rs.getDouble("cgpa")+" "+
			rs.getString("status"); */
			
String data= "{\"roll\":\""+roll+"\","+
"\"name\":\""+rs.getString("name")+"\","+
"\"cgpa\":"+rs.getDouble("cgpa")+","+
"\"status\":\""+rs.getString("status")+"\"}";
			con.close();

			return data;

		}

		con.close();

		}
		catch(Exception e){

			e.printStackTrace();

		}

		return "{ \" error \" : \" Result not found \" , \"contact\" : \" Developer Phani \"}";

	}

static class ResultHandler implements HttpHandler
{

	public void handle(HttpExchange exchange) throws IOException
	{

		String query = exchange.getRequestURI().getQuery();

		String roll = query.split("=")[1];

		String result = cache.computeIfAbsent(roll,k->{

			System.out.println("Database hit for "+k);
	
			return getResultFromDB(k);

		});

		String response=result;
		
		exchange.getResponseHeaders().set("Content-Type","application/json");
		
		exchange.getResponseHeaders().add("Access-Control-Allow-Origin","*");

		exchange.sendResponseHeaders(200,response.length());

		OutputStream os = exchange.getResponseBody();

		os.write(response.getBytes());

		os.close();

	}

	}

}