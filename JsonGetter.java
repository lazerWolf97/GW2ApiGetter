package jsongetter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class JsonGetter {

    public static void main(String[] args) {
    	int verbose = parse(args);
    	
        String urls = "https://api.guildwars2.com/v2/" + args[verbose + 3] + "?ids=";
        
        String targetString = args[verbose + 2];

        for (int i = Integer.parseInt(args[verbose]); i <= Integer.parseInt(args[verbose + 1]); i++) {
            try {
                String json = sendGetRequest(urls + i + "&lang=en", verbose);

                if (json.contains(targetString)) {
                    System.out.println("+ Found: \"" + targetString + "\" with ID: " + i);
                }
                else {
                	if(verbose == 1)
                		System.out.println("- Not found on ID: " + i);
                }

            } catch (IOException e) {
                if(verbose == 1)
                	System.err.println("URL error for ID " + i + ": " + e.getMessage());
            }
        }
    }

    private static String sendGetRequest(String urlString, int verbose) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");

        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);

        int responseCode = connection.getResponseCode();

        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream())
            );

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            reader.close();
            return response.toString();

        } else {
            if(verbose == 1)
            	System.err.println("HTTP not OK (" + responseCode + ") for " + urlString);
            return "";
        }
    }
    
    private static int parse (String[] args) {
    	int verbose = 0;
    	
    	if(args[0].compareTo("-h") == 0 || args[0].compareTo("--help") == 0) {
    		System.out.println("Usage: [range1] [range2] [string] [traits|skills]" +
    				'\n' + "   --verbose or -v for verbose mode.");
    		System.exit(0);
    	}
    	else if (args[0].compareTo("-v") == 0 || args[0].compareTo("--verbose") == 0) {
    		verbose = 1;
    	}
    	if(args.length != 4 && verbose == 0) {
    		System.err.println("Usage: [range1] [range2] [string] [traits|skills]");
    		System.exit(1);
    	}
    	
    	try {
    		Integer.parseInt(args[verbose]);
    		Integer.parseInt(args[verbose + 1]);
    	}
    	catch(NumberFormatException e) {
    		System.out.println("Usage: [range1] [range2] [string] [traits|skills]" +
    				'\n' + "   Range format incorrect.");
    		System.exit(1);
    	}

    	return verbose;
    }
}