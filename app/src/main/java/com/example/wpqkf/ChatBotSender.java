import android.os.AsyncTask;
import android.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;
import org.json.JSONArray;
import org.json.JSONException;
public class ChatBotSender extends AsyncTask<String, Void, String> {
    private String secretKey = "cFBTd0ZpV3ZPc2l5ZmNSWXl5eUZCdG9Gd1BOSW9BSGU=";
    private String apiUrl = "https://cvb709mkmk.apigw.ntruss.com/custom/v1/12804/a710c239aa07936117597516aa01d67770c79cdba86919046b7babe43a0bf242";

    @Override
    protected String doInBackground(String... strings) {
        String message = strings[0];
        long timestamp = System.currentTimeMillis();
        String requestBody = getRequestBody(message, timestamp);
        String signature = getSignature(secretKey, requestBody);
        Map<String, String> headers = getHeaders(signature);
        return sendRequest(apiUrl, requestBody, headers);
    }

    private String getRequestBody(String message, long timestamp) {
        try {
            JSONObject bubble = new JSONObject();
            bubble.put("type", "text");
            bubble.put("data", new JSONObject().put("description", message));

            JSONObject requestBody = new JSONObject();
            requestBody.put("version", "v2");
            requestBody.put("userId", "U47b00b58c90f8e47428af8b7bddcda3d1111111");
            requestBody.put("timestamp", timestamp);
            requestBody.put("bubbles", new JSONArray().put(bubble));
            requestBody.put("event", "send");

            return requestBody.toString();
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

    private String getSignature(String secret, String message) {
        try {
            SecretKeySpec signingKey = new SecretKeySpec(secret.getBytes("UTF-8"), "HmacSHA256");
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(signingKey);
            byte[] rawHmac = mac.doFinal(message.getBytes("UTF-8"));
            return Base64.encodeToString(rawHmac, Base64.NO_WRAP);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private Map<String, String> getHeaders(String signature) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json;UTF-8");
        headers.put("X-NCP-CHATBOT_SIGNATURE", signature);
        return headers;
    }

    private String sendRequest(String apiUrl, String requestBody, Map<String, String> headers) {
        try {
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                conn.setRequestProperty(entry.getKey(), entry.getValue());
            }
            conn.setDoOutput(true);
            OutputStream os = conn.getOutputStream();
            os.write(requestBody.getBytes());
            os.flush();
            os.close();
            int responseCode = conn.getResponseCode();
            return "Response Code : " + responseCode;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
