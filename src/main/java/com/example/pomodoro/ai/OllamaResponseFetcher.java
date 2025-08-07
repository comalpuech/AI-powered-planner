/*
This code was based on Jollama https://github.com/aholinch/jollama/tree/main
and modified by Alessandro Soro (QUT) to use in CAB302

MIT License

Copyright (c) jollama

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
 */

package com.example.pomodoro.ai;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Handles sending HTTP requests to the Ollama API and parsing the JSON responses.
 * Supports synchronous and asynchronous querying, with or without image input.
 */
public class OllamaResponseFetcher {

    /** Custom User-Agent used for HTTP requests. */
    private static final String USERAGENT = "OLLAMA FETCHER";

    /** Logger for logging request and response activity. */
    public static final Logger logger = Logger.getLogger(OllamaResponseFetcher.class.getName());

    /** The full URL endpoint for sending Ollama API requests. */
    private final String apiURL;

    /**
     * Constructs a new fetcher bound to the given Ollama API URL.
     *
     * @param apiURL The endpoint of the Ollama HTTP API.
     */
    public OllamaResponseFetcher(String apiURL) {
        this.apiURL = apiURL;
    }

    /**
     * Creates and configures a new {@link HttpURLConnection} to the API.
     *
     * @return A configured connection object, or null if an error occurs.
     */
    protected HttpURLConnection getConnection() {
        HttpURLConnection conn = null;

        try {
            URL urlObj = new URI(apiURL).toURL(); // URL constructor is deprecated since Java 20
            conn = (HttpURLConnection) urlObj.openConnection();
            conn.setRequestProperty("User-Agent", USERAGENT);
        } catch (Exception ex) {
            logger.log(Level.WARNING, "Error getting connection", ex);
        }
        return conn;
    }

    /**
     * Sends a POST request with a JSON payload and returns the parsed {@link OllamaResponse}.
     *
     * @param simpleJsonObj The JSON string to send in the request body.
     * @return A parsed OllamaResponse or null on failure.
     */
    private OllamaResponse fetchOllamaResponse(String simpleJsonObj) {
        HttpURLConnection conn = null;
        String output = null;
        OutputStream os = null;
        OllamaResponse response = null;

        try {
            logger.info("Attempting POST on " + apiURL);

            conn = getConnection();
            conn.setRequestMethod("POST");

            conn.setDoOutput(true);
            os = conn.getOutputStream();
            os.write(simpleJsonObj.getBytes());
            os.flush();
            os.close();
            os = null;

            int code = conn.getResponseCode();
            logger.info("Response: " + code);

            if (code == HttpURLConnection.HTTP_OK) {
                output = readConnInput(conn);
                response = OllamaResponse.fromJson(output);
            }
        } catch (Exception ex) {
            logger.log(Level.WARNING, "Error performing POST", ex);
        } finally {
            if (os != null) {
                try {
                    os.close();
                } catch (Exception ex) {
                    // ignore
                }
            }
        }
        return response;
    }

    /**
     * Sends a JSON request for text-only LLM queries using the given model and prompt.
     *
     * @param model  The name of the LLM model (e.g., "llama3.2").
     * @param prompt The prompt to send.
     * @return The parsed {@link OllamaResponse} from the server.
     */
    public OllamaResponse fetchOllamaResponse(String model, String prompt) {
        String simpleJsonObj = String.format("""
                {
                  "model": "%s",
                  "prompt": "%s",
                  "stream": false
                }
                """, model, prompt);
        return fetchOllamaResponse(simpleJsonObj);
    }

    /**
     * Sends a JSON request for LLM queries with an image using the given model, prompt, and image path.
     *
     * @param model  The name of the vision-capable model (e.g., "llava").
     * @param prompt The prompt to send.
     * @param image  Path to the image file to include.
     * @return The parsed {@link OllamaResponse} from the server.
     */
    public OllamaResponse fetchOllamaResponse(String model, String prompt, String image) {
        String imageContents = JollamaImageUtil.imageToBase64(image);
        String simpleJsonObj = String.format("""
                {
                  "model": "%s",
                  "prompt": "%s",
                  "stream": false,
                  "images": ["%s"]
                }
               """, model, prompt, imageContents);

        return fetchOllamaResponse(simpleJsonObj);
    }

    /**
     * Sends a prompt asynchronously and calls back with the response.
     *
     * @param model            The model name to use.
     * @param prompt           The prompt to send.
     * @param responseListener Listener to notify when the response arrives.
     * @param latch            Latch to count down once the async response is complete.
     */
    public void fetchAsynchronousOllamaResponse(String model, String prompt, ResponseListener responseListener, CountDownLatch latch) {
        Thread thread = new Thread() {
            public void run() {
                OllamaResponse response = fetchOllamaResponse(model, prompt);
                responseListener.onResponseReceived(response, latch);
            }
        };
        thread.start();
    }

    /**
     * Reads the full input stream from a {@link HttpURLConnection} and returns it as a String.
     *
     * @param conn The open HTTP connection.
     * @return The string content read from the connection.
     */
    protected String readConnInput(HttpURLConnection conn) {
        InputStream is = null;
        InputStreamReader isr = null;
        BufferedReader br = null;
        StringBuffer sb = new StringBuffer(10000);

        try {
            is = conn.getInputStream();
            isr = new InputStreamReader(is, StandardCharsets.UTF_8);
            br = new BufferedReader(isr);

            String line = br.readLine();
            while (line != null) {
                sb.append(line).append("\n");
                line = br.readLine();
            }
        } catch (Exception ex) {
            logger.log(Level.WARNING, "Error reading response", ex);
        } finally {
            try {
                if (is != null) is.close();
                if (isr != null) isr.close();
                if (br != null) br.close();
            } catch (Exception ignored) {}
        }

        return sb.toString();
    }
}
